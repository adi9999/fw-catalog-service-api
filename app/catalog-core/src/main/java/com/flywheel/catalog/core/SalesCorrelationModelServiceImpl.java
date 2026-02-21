package com.flywheel.catalog.core;


import com.flywheel.catalog.api.model.salescorrelationmodel.*;
import com.flywheel.catalog.api.repository.SalesCorrelationModelRepository;
import com.flywheel.catalog.api.service.SalesCorrelationModelService;
import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.datatype.ClientAccountType;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.datatype.PaginationListMetaData;
import com.flywheel.commons.filter.SalesCorrelationModelFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.model.dates.DateRangeModel;
import com.flywheel.commons.service.TransactionHandler;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;
import static java.util.Comparator.comparing;

/**
 * @author Connor McCarthy
 */

@Service
public class SalesCorrelationModelServiceImpl implements SalesCorrelationModelService {

    private final static Logger LOGGER = LoggerFactory.getLogger(SalesCorrelationModelServiceImpl.class);

    @Autowired
    @Qualifier("RedshiftTransactionHandler")
    private TransactionHandler transactionHandler;

    @Autowired
    private SalesCorrelationModelRepository salesCorrelationModelRepository;

    @Value("${lambda.export.sales.correlation}")
    private String exportSalesCorrelationLambda;

    @Override
    @Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
    public SalesCorrelationModelSummaryModel getSalesCorrelationModelSummary(SalesCorrelationModelFilter filter, String aggBUIds, String authToken) {

        SalesCorrelationModelSummaryModel result = new SalesCorrelationModelSummaryModel();

        List<SalesCorrelationModelValueModel> salesData = new ArrayList<>();
        List<SalesCorrelationModelValueModel> glanceViewsData = new ArrayList<>();

        String tempTable = salesCorrelationModelRepository.generateTempTable(filter, aggBUIds);

        if (!ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.BASIC)) {
            salesData.addAll(salesCorrelationModelRepository.getSalesMetrics(filter, tempTable));
        }

        if (ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.PREMIUM) &&
                ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase()).equals(ClientAccountType.VENDOR)) {
            glanceViewsData.addAll(salesCorrelationModelRepository.getGlanceViewMetrics(filter, tempTable));
        }

        salesCorrelationModelRepository.dropTempTable(tempTable);

        Map<SalesCorrelationModelMetricsEnum, CurrentPreviousValueModel> summaryMetrics = getSummaryMetrics(salesData, glanceViewsData, filter);
        Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> segmentedSales =
                getSegmentedSalesMetrics(salesData, filter.getSegmentedSales());
        Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> segmentedOrederedRevenues =
                getSegmentedOrederedRevenuesMetrics(salesData, filter.getSegmentedSales());

        result.setDateRange(new DateRangeModel(formatDate(filter.getStartDate()), formatDate(filter.getEndDate())));
        result.setMetrics(summaryMetrics);
        result.setSegmentedSales(segmentedSales);
        result.setSegmentedOrderedRevenues(segmentedOrederedRevenues);

        return result;
    }

    @Override
    @Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
    public SalesCorrelationModelDetailModel getSalesCorrelationModelDetail(SalesCorrelationModelFilter filter, String aggBUIds, String authToken) {

        SalesCorrelationModelDetailModel result = new SalesCorrelationModelDetailModel();

        List<SalesCorrelationModelValueModel> salesDataByInterval = new ArrayList<>();
        Map<SalesCorrelationModelMetricsEnum, List<DateDataValueModel>> metrics = new HashMap<>();

        String tempTable = salesCorrelationModelRepository.generateTempTable(filter, aggBUIds);

        //Get sales data and group for Sales, CVR, and ASP datasets
        if ((!ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.BASIC))) {
            salesDataByInterval.addAll(groupSalesDataByInterval(filter, tempTable));
        }

        metrics.putAll(getDetailDatasets(salesDataByInterval, filter, tempTable, authToken, aggBUIds));

        salesCorrelationModelRepository.dropTempTable(tempTable);

        result.setMetrics(metrics);

        return result;
    }

    @Override
    @Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
    public SalesCorrelationModel getSalesCorrelationModelResults(SalesCorrelationModelFilter filter, String aggBUIds) {
        SalesCorrelationModel result = new SalesCorrelationModel();

        List<ProductModel> products = new ArrayList<>();
        List<SalesImpactModel> salesImpacts = new ArrayList<>();

        String tempTable = salesCorrelationModelRepository.generateTempTable(filter, aggBUIds);

        List<SalesCorrelationModelValueModel> scmProducts = salesCorrelationModelRepository.getSalesCorrelationModelProducts(tempTable, filter.getStartDate(), filter.getEndDate(), filter.getCurrencyCode(), filter.getClientAccountIds());


        //Get sales data and group for Sales
        List<SalesCorrelationModelValueModel> salesData = new ArrayList<>();
        if ((!ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.BASIC))) {
            salesData = salesCorrelationModelRepository.getSalesMetrics(filter, tempTable);
        }

        products.addAll(combineProductSalesData(scmProducts, salesData));

        salesImpacts.addAll(getEventsImpactingSales(filter, tempTable, aggBUIds));

        salesCorrelationModelRepository.dropTempTable(tempTable);

        int totalCount = products.size();

        var paginatedProducts = paginateResults(products,
                filter.getPagingAttributes().getPage(),
                filter.getPagingAttributes().getPageSize(),
                filter.getPagingAttributes().getOrderAttribute(),
                filter.getPagingAttributes().getOrderAscending());

        PaginationListMetaData meta = createMeta(filter.getPagingAttributes().getPage(),
                filter.getPagingAttributes().getPageSize(), (long) totalCount,
                filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending());

        result.setProducts(paginatedProducts);
        result.setSalesImpacts(salesImpacts);
        result.setMeta(meta);

        return result;
    }

    private List<SalesImpactModel> getEventsImpactingSales(SalesCorrelationModelFilter filter, String tempTable, String aggBuIds) {
        List<SalesImpactModel> result = new ArrayList<>();

        List<SalesCorrelationModelValueModel> clientAccountSales =
                salesCorrelationModelRepository.getSalesByClientAccount(filter, tempTable);

        List<SalesCorrelationModelValueModel> scmEvents =
                salesCorrelationModelRepository.getSalesCorrelationModelEvents(filter, tempTable, aggBuIds);

        BigDecimal totalSales = clientAccountSales.stream()
                .filter(correlationmodel->correlationmodel.getShippedRevenue()!=null)
                .map(SalesCorrelationModelValueModel::getShippedRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<SalesCorrelationModelValueModel> weightedScmEvents = new ArrayList<>();
        scmEvents.forEach(fe -> {
            SalesCorrelationModelValueModel sales =
                    clientAccountSales.stream().filter(f -> f.getClientAccountId().equals(fe.getClientAccountId()))
                            .collect(Collectors.toList()).stream().findFirst().orElse(new SalesCorrelationModelValueModel());

            var weightedScore = 0.0;
            if (sales.getShippedRevenue() !=null && totalSales !=null) {
                BigDecimal salesPercentage = totalSales.doubleValue() != 0 ? sales.getShippedRevenue().divide(totalSales, 2, RoundingMode.HALF_EVEN) : BigDecimal.ZERO;
                if(fe.getScore() != null && salesPercentage != null) {
                    weightedScore = fe.getScore() * salesPercentage.doubleValue();
                }
            }

            weightedScmEvents.add(new SalesCorrelationModelValueModel(weightedScore, fe.getMostImpactedBy(), fe.getEventName(), fe.getEventDescription()));
        });

        Map<String, List<SalesCorrelationModelValueModel>> groupedImpactEvent =
                weightedScmEvents.stream().collect(Collectors.groupingBy(w -> w.getEventName()));

        for (Map.Entry<String, List<SalesCorrelationModelValueModel>> pair : groupedImpactEvent.entrySet()) {
            Double score = pair.getValue().stream().collect(Collectors.summingDouble(s -> s.getScore()));
            SalesCorrelationModelValueModel val= pair.getValue().get(0);
            result.add(new SalesImpactModel(score, val.getEventName(), val.getEventDescription()));
        }

        return result;
    }

    private List<ProductModel> combineProductSalesData(List<SalesCorrelationModelValueModel> scmProducts, List<SalesCorrelationModelValueModel> salesData) {
        List<ProductModel> productList = new ArrayList<>();

        Map<Pair<String, String>, List<SalesCorrelationModelValueModel>> salesDictionary =
                salesData.stream().collect(Collectors.groupingBy(gb -> Pair.of(gb.getAsin().trim(), gb.getPeriod()), Collectors.toList()));

        scmProducts.forEach(fe -> {
            BigDecimal currentSales = salesDictionary.getOrDefault(Pair.of(fe.getAsin(), "Current"), new ArrayList<>())
                    .stream().filter(SalesCorrelationModelValueModel->SalesCorrelationModelValueModel.getShippedRevenue()!=null)
                    .map(SalesCorrelationModelValueModel::getShippedRevenue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal previousSales = salesDictionary.getOrDefault(Pair.of(fe.getAsin(), "Previous"), new ArrayList<>())
                    .stream().filter(SalesCorrelationModelValueModel->SalesCorrelationModelValueModel.getShippedRevenue()!=null)
                    .map(SalesCorrelationModelValueModel::getShippedRevenue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal currentOrderedRevenues = salesDictionary.getOrDefault(Pair.of(fe.getAsin(), "Current"), new ArrayList<>())
                    .stream().filter(SalesCorrelationModelValueModel->SalesCorrelationModelValueModel.getOrderedRevenue()!=null)
                    .map(SalesCorrelationModelValueModel::getOrderedRevenue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal previousOrderedRevenues = salesDictionary.getOrDefault(Pair.of(fe.getAsin(), "Previous"), new ArrayList<>())
                    .stream().filter(SalesCorrelationModelValueModel->SalesCorrelationModelValueModel.getOrderedRevenue()!=null)
                    .map(SalesCorrelationModelValueModel::getOrderedRevenue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if(currentOrderedRevenues!=null && currentOrderedRevenues.compareTo(BigDecimal.ZERO) != 0) {
                productList.add(new ProductModel(fe.getAsin(),
                                fe.getProductImage(),
                                fe.getPriorityAsin() != null && fe.getPriorityAsin().equalsIgnoreCase("Yes"),
                                fe.getProfitability(),
                                currentSales,
                                previousSales.doubleValue() == 0 ? null : (currentSales.subtract(previousSales)).divide(previousSales, RoundingMode.HALF_EVEN).doubleValue(),
                                fe.getSpend(),
                                fe.getMostImpactedBy(),
                                fe.getProductTitle(),
                                currentOrderedRevenues,
                                previousOrderedRevenues.doubleValue() == 0 ? null : (currentOrderedRevenues.subtract(previousOrderedRevenues)).divide(previousOrderedRevenues, RoundingMode.HALF_EVEN).doubleValue()
                        )
                );
            }
        });

        return productList;
    }

    private Map<SalesCorrelationModelMetricsEnum, List<DateDataValueModel>> getDetailDatasets(List<SalesCorrelationModelValueModel> salesData, SalesCorrelationModelFilter filter, String tempTable, String authToken, String aggBUIds) {
        Map<SalesCorrelationModelMetricsEnum, List<DateDataValueModel>> metrics = new HashMap<>();

        //Get sales data -> find current data -> group by interval -> sum sales in requested interval
        if ((!ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.BASIC))) {
            List<DateDataValueModel> salesValues = new ArrayList<>();
            List<DateDataValueModel> orderedRevenuesValues = new ArrayList<>();
            salesData.forEach(data -> {
                salesValues.add(new DateDataValueModel(data.getDate(), data.getShippedRevenue(), "currency"));
                orderedRevenuesValues.add(new DateDataValueModel(data.getDate(), data.getOrderedRevenue(), "currency"));
            });
            salesValues.sort(Comparator.comparing(DateDataValueModel::getDate));
            metrics.put(SalesCorrelationModelMetricsEnum.SHIPPEDREVENUE, salesValues);
            orderedRevenuesValues.sort(Comparator.comparing(DateDataValueModel::getDate));
            metrics.put(SalesCorrelationModelMetricsEnum.ORDEREDREVENUE, orderedRevenuesValues);
        }

        //Get GV data -> find current -> add to response and save for
        List<DateDataValueModel> glanceViewValues = new ArrayList<>();
        if (ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.PREMIUM) &&
                ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase()).equals(ClientAccountType.VENDOR)) {
            List<SalesCorrelationModelValueModel> glanceViewsData =
                    salesCorrelationModelRepository.getGlanceViewMetrics(filter, tempTable);

            glanceViewsData
                    .stream().filter(f -> TimeframeType.valueOf(f.getPeriod().toUpperCase()).equals(TimeframeType.CURRENT))
                    .forEach(data -> {
                        glanceViewValues.add(new DateDataValueModel(data.getDate(), new BigDecimal(data.getGlanceViews()), "int"));
                    });
            glanceViewValues.sort(Comparator.comparing(DateDataValueModel::getDate));
            metrics.put(SalesCorrelationModelMetricsEnum.GLANCEVIEWS, glanceViewValues);
        }

        if (ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.PREMIUM) &&
                ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase()).equals(ClientAccountType.VENDOR)) {
            List<DateDataValueModel> conversionRateValues = new ArrayList<>();
            salesData.forEach(sale -> {
                glanceViewValues.forEach(glanceView -> {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                    SimpleDateFormat newFormatter = new SimpleDateFormat("yyyy-MM-dd");
                    LocalDate glanceViewParseDate = LocalDate.parse(glanceView.getDate(), formatter);
                    String glanceViewFormattedDate = glanceViewParseDate.format(DateTimeFormatter.ISO_DATE);

                    LocalDate saleParseDate = LocalDate.parse(sale.getDate(), formatter);
                    String saleFormattedDate = saleParseDate.format(DateTimeFormatter.ISO_DATE);

                    Date glanceViewDate = null;
                    Date saleDate = null;
                    try {
                        glanceViewDate = newFormatter.parse(glanceViewFormattedDate);
                        saleDate = newFormatter.parse(saleFormattedDate);
                    } catch (ParseException e) {
                        throw new RuntimeException(e);
                    }
                    if (glanceViewDate.compareTo(saleDate) == 0) {
                        BigDecimal value =
                                glanceView.getValue().doubleValue() != 0 ? BigDecimal.valueOf(sale.getOrderedUnits()).divide(glanceView.getValue(), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) : BigDecimal.ZERO;
                        conversionRateValues.add(new DateDataValueModel(sale.getDate(), value, "percent"));
                    }
                });
            });
            conversionRateValues.sort(Comparator.comparing(DateDataValueModel::getDate));
            metrics.put(SalesCorrelationModelMetricsEnum.CONVERSIONRATE, conversionRateValues);
        }

        if (ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.PREMIUM) &&
                ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase()).equals(ClientAccountType.VENDOR)) {
            List<DateDataValueModel> averageSalePriceValues = new ArrayList<>();
            salesData.forEach(sale -> {
                BigDecimal value =
                        sale.getShippedUnits().doubleValue() != 0 ? sale.getShippedRevenue().divide(BigDecimal.valueOf(sale.getShippedUnits()), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
                averageSalePriceValues.add(new DateDataValueModel(sale.getDate(), value, "currency"));
            });
            averageSalePriceValues.sort(Comparator.comparing(DateDataValueModel::getDate));
            metrics.put(SalesCorrelationModelMetricsEnum.AVERAGESALEPRICE, averageSalePriceValues);
        }


        List<SalesCorrelationModelValueModel> spendData = salesCorrelationModelRepository.getSponsoredProductSpendMetrics(filter, aggBUIds,tempTable);

        List<DateDataValueModel> spendValues = new ArrayList<>();
        spendData.forEach(data -> {
            spendValues.add(new DateDataValueModel(data.getDate(), data.getSpend(), "currency"));
        });
        spendValues.sort(Comparator.comparing(DateDataValueModel::getDate));
        metrics.put(SalesCorrelationModelMetricsEnum.SPSPEND, spendValues);

        return metrics;
    }

    private List<SalesCorrelationModelValueModel> groupSalesDataByInterval(SalesCorrelationModelFilter filter, String tempTable) {
        List<SalesCorrelationModelValueModel> salesDataByInterval = new ArrayList<>();

        List<SalesCorrelationModelValueModel> salesData =
                salesCorrelationModelRepository.getSalesMetrics(filter, tempTable);

        salesData.stream().filter(f -> TimeframeType.valueOf(f.getPeriod().toUpperCase()).equals(TimeframeType.CURRENT))
                .collect(Collectors.groupingBy(SalesCorrelationModelValueModel::getDate))
                .forEach((k, v) -> {
                    BigDecimal intervalSales = BigDecimal.ZERO;
                    BigDecimal intervalOrderedRevenues = BigDecimal.ZERO;
                    Long intervalShippedUnits = 0L;
                    Long intervalOrderedUnits = 0L;
                    for (SalesCorrelationModelValueModel sale : v) {
                        intervalSales = intervalSales.add(sale.getShippedRevenue() == null ? BigDecimal.ZERO : sale.getShippedRevenue());
                        intervalShippedUnits = Long.sum(intervalShippedUnits, sale.getShippedUnits() == null ? 0L : sale.getShippedUnits());
                        intervalOrderedUnits = Long.sum(intervalOrderedUnits, sale.getOrderedUnits() == null ? 0L : sale.getOrderedUnits());
                        intervalOrderedRevenues = intervalOrderedRevenues.add(sale.getOrderedRevenue() == null ? BigDecimal.ZERO : sale.getOrderedRevenue());
                    }
                    salesDataByInterval.add(new SalesCorrelationModelValueModel(k, k, null, intervalSales, null, intervalShippedUnits, intervalOrderedUnits, null, null, null, null, null, null, null, null,intervalOrderedRevenues));
                });

        return salesDataByInterval;
    }
    //Groups sales metrics by Category or Brand depending on parameters
    private Map<SalesSegmentType,
 ArrayList<SegmentedSalesModel>> getSegmentedSalesMetrics(List<SalesCorrelationModelValueModel> salesData, String segmentedSales) {
        Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> result = new HashMap<>();

        //Group current sales metrics by Category or brand
        Map<String, List<SalesCorrelationModelValueModel>> groupedSales = salesData.stream()
                .filter((f) -> TimeframeType.valueOf(f.getPeriod().toUpperCase()).equals(TimeframeType.CURRENT))
                .collect(Collectors.groupingBy(gb -> segmentedSales.equalsIgnoreCase("Category") ? Optional.ofNullable(gb.getCategory()).orElse("Unassigned") : Optional.ofNullable(gb.getBrand())
                        .orElse("Unassigned")));

        //Iterate through each grouping and sum for total. Ex. Brand A has $500 in sales, Brand B has $400
        ArrayList<SegmentedSalesModel> segmentedSalesModels = new ArrayList<>();
        for (Map.Entry<String, List<SalesCorrelationModelValueModel>> entry : groupedSales.entrySet()) {
            BigDecimal sales = BigDecimal.ZERO;
            for (SalesCorrelationModelValueModel value : entry.getValue()) {
                sales = sales.add(value.getShippedRevenue() == null ? BigDecimal.ZERO : value.getShippedRevenue().setScale(2, BigDecimal.ROUND_HALF_UP));
            }
            SegmentedSalesModel segmentedSalesModel = new SegmentedSalesModel(entry.getKey(), sales);
            segmentedSalesModels.add(segmentedSalesModel);
        }

        result.put(SalesSegmentType.valueOf(segmentedSales.toUpperCase()), segmentedSalesModels);

        return result;
    }

    //Groups orederedRevenues metrics by Category or Brand depending on parameters
    private Map<SalesSegmentType,
            ArrayList<SegmentedSalesModel>> getSegmentedOrederedRevenuesMetrics(List<SalesCorrelationModelValueModel> salesData, String segmentedSales) {
        Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> result = new HashMap<>();

        //Group current orederedRevenues metrics by Category or brand
        Map<String, List<SalesCorrelationModelValueModel>> groupedSales = salesData.stream()
                .filter((f) -> TimeframeType.valueOf(f.getPeriod().toUpperCase()).equals(TimeframeType.CURRENT))
                .collect(Collectors.groupingBy(gb -> segmentedSales.equalsIgnoreCase("Category") ? Optional.ofNullable(gb.getCategory()).orElse("Unassigned") : Optional.ofNullable(gb.getBrand())
                        .orElse("Unassigned")));

        //Iterate through each grouping and sum for total. Ex. Brand A has $500 in sales, Brand B has $400
        ArrayList<SegmentedSalesModel> segmentedOrederedRevenuesModels = new ArrayList<>();
        for (Map.Entry<String, List<SalesCorrelationModelValueModel>> entry : groupedSales.entrySet()) {
            BigDecimal orderedRevenues = BigDecimal.ZERO;
            for (SalesCorrelationModelValueModel value : entry.getValue()) {
                orderedRevenues = orderedRevenues.add(value.getOrderedRevenue() == null ? BigDecimal.ZERO : value.getOrderedRevenue().setScale(2, BigDecimal.ROUND_HALF_UP));
            }
            SegmentedSalesModel segmentedOrdRevenuesModel = new SegmentedSalesModel(entry.getKey(), orderedRevenues);
            segmentedOrederedRevenuesModels.add(segmentedOrdRevenuesModel);
        }

        result.put(SalesSegmentType.valueOf(segmentedSales.toUpperCase()), segmentedOrederedRevenuesModels);

        return result;
    }
    private Map<SalesCorrelationModelMetricsEnum, CurrentPreviousValueModel> getSummaryMetrics(List<SalesCorrelationModelValueModel> salesData, List<SalesCorrelationModelValueModel> glanceViewsData, SalesCorrelationModelFilter filter) {
        Map<SalesCorrelationModelMetricsEnum, CurrentPreviousValueModel> result = new HashMap<>();

        BigDecimal currentSales = BigDecimal.ZERO;
        Long currentOrderedUnits = 0L;
        BigDecimal previousSales = BigDecimal.ZERO;
        Long previousOrderedUnits = 0L;
        BigDecimal currentOrderedRevenues = BigDecimal.ZERO;
        BigDecimal previousOrderedRevenues = BigDecimal.ZERO;

        for (SalesCorrelationModelValueModel data : salesData) {
            if (TimeframeType.valueOf(data.getPeriod().toUpperCase()).equals(TimeframeType.CURRENT)) {
                currentSales = currentSales.add(data.getShippedRevenue() == null ? BigDecimal.ZERO : data.getShippedRevenue());
                currentOrderedUnits = Long.sum(currentOrderedUnits, data.getOrderedUnits() == null ? 0 : data.getOrderedUnits());
                currentOrderedRevenues = currentOrderedRevenues.add(data.getOrderedRevenue() == null ? BigDecimal.ZERO : data.getOrderedRevenue());
            } else {
                previousSales = previousSales.add(data.getShippedRevenue() == null ? BigDecimal.ZERO : data.getShippedRevenue());
                previousOrderedUnits = Long.sum(previousOrderedUnits, data.getOrderedUnits() == null ? 0 : data.getOrderedUnits());
                previousOrderedRevenues = previousOrderedRevenues.add(data.getOrderedRevenue() == null ? BigDecimal.ZERO : data.getOrderedRevenue());
            }
        }

        if (ClientAccountCategory.valueOf(filter.getClientCategory().toUpperCase()).equals(ClientAccountCategory.PREMIUM) &&
                ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase()).equals(ClientAccountType.VENDOR)){
            Map<TimeframeType, Long> glanceViews = glanceViewsData.stream()
                    .collect(Collectors.groupingBy(SalesCorrelationModelValueModel::getPeriodType,
                            Collectors.summingLong(SalesCorrelationModelValueModel::getGlanceViews)));

            BigDecimal currentConversionRate = new BigDecimal(((double) currentOrderedUnits / (double) (glanceViews.getOrDefault(TimeframeType.CURRENT, 1L) == 0 ? 1L : glanceViews.getOrDefault(TimeframeType.CURRENT, 1L)) ) * 100);
            BigDecimal previousConversionRate = new BigDecimal(((double) previousOrderedUnits / (double) (glanceViews.getOrDefault(TimeframeType.PREVIOUS, 1L) == 0 ? 1L : glanceViews.getOrDefault(TimeframeType.PREVIOUS, 1L))  ) * 100);

            result.put(SalesCorrelationModelMetricsEnum.CONVERSIONRATE, new CurrentPreviousValueModel(currentConversionRate.setScale(2, BigDecimal.ROUND_HALF_UP), previousConversionRate.setScale(2, BigDecimal.ROUND_HALF_UP)));
            result.put(SalesCorrelationModelMetricsEnum.GLANCEVIEWS, new CurrentPreviousValueModel(new BigDecimal(glanceViews.getOrDefault(TimeframeType.CURRENT, 0L)), new BigDecimal(glanceViews.getOrDefault(TimeframeType.PREVIOUS, 0L))));

        }

        result.put(SalesCorrelationModelMetricsEnum.SHIPPEDREVENUE, new CurrentPreviousValueModel(currentSales.setScale(2, BigDecimal.ROUND_HALF_UP), previousSales.setScale(2, BigDecimal.ROUND_HALF_UP)));
        result.put(SalesCorrelationModelMetricsEnum.ORDEREDREVENUE, new CurrentPreviousValueModel(currentOrderedRevenues.setScale(2, BigDecimal.ROUND_HALF_UP), previousOrderedRevenues.setScale(2, BigDecimal.ROUND_HALF_UP)));

        return result;
    }

    private Timestamp formatDate(String stringDate) {
        Timestamp timestamp = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date convertedCurrentDate = sdf.parse(stringDate);
            timestamp = new Timestamp(convertedCurrentDate.getTime());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return timestamp;
    }

    @Override
    @Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
    public String generateExportByFilter(SalesCorrelationModelFilter filter, String aggBUIds) {

        String tempTableName = String.format("#tempSalesCorrelationModel_%s", UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));

        String tempTableQuery = salesCorrelationModelRepository.getTempTableQuery(filter, tempTableName);
        tempTableQuery= tempTableQuery.replaceAll("\\n", " ");

        String query = salesCorrelationModelRepository.getSalesCorrelationModelProductsQuery(tempTableName, filter.getStartDate(), filter.getEndDate(), filter.getCurrencyCode());
        query = StringUtils.replace(query, "\"", "\\\"").replaceAll("\n", " ").replaceAll("\r", " ").replaceAll("\t",
                " ");

        String requestJson = String.format("{\"query\":\"%s\",\"key\":\"%s\"}", query,
                String.format("%s!@#$%s!@#$%s!@#$%s!@#$%s!@#$%s!@#$%s!@#$%s!@#$%s!@#$%s", tempTableQuery, tempTableName,
                        filter.getBusinessUnitId().toString(), filter.getCurrencyCode(), filter.getDistributorView(), filter.getRetailerPlatform() == null || filter.getRetailerPlatform().equals("AMAZON RETAIL") ? "AMAZON_RETAIL" : filter.getRetailerPlatform(),
                        filter.getStartDate(), filter.getEndDate(), filter.getPreviousPeriodStartDate(), filter.getPreviousPeriodEndDate()));

        ByteBuffer result = invokeLambda(exportSalesCorrelationLambda, requestJson);

        CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
        String fileUrl;
        try {
            fileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
        } catch (InterruptedException | ExecutionException e) {
            LOGGER.error(e.getMessage(), e);
            throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
                    FlywheelErrorMessages.TECHNICAL_EXCEPTION);
        }
        return fileUrl.replace("\"", "");
    }

    private List<ProductModel> paginateResults(List<ProductModel> resultsAsin, Integer page, Integer pageSize, String orderAttribute, Boolean orderAscending) {

        if(!orderAttribute.isEmpty()) {
            switch (orderAttribute) {
                case "product":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getProduct, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getProduct, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "productTitle":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getProductTitle, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getProductTitle, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "isPriority":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getPriority, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getPriority, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "profitablilty":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getProfitablilty, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getProfitablilty, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "sales":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getSales, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getSales, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "salesPercentChange":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getSalesPercentChange, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getSalesPercentChange, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "adSpend":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getAdSpend, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getAdSpend, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "mostImpactedBy":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getMostImpactedBy, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getMostImpactedBy, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "orderedRevenues":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getOrderedRevenues, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getOrderedRevenues, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "orderedRevenuesPercentChange":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProductModel::getOrderedRevenuesPercentChange, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProductModel::getOrderedRevenuesPercentChange, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

            }
        }

        int from = page == 1 ? 0 : (page - 1) * pageSize;
        int to = resultsAsin.size() < pageSize ? resultsAsin.size() : page == 1 ? pageSize : Math.min(page * pageSize, resultsAsin.size());

        return resultsAsin.subList(from , to);
    }

    private PaginationListMetaData createMeta(Integer page, Integer pageSize, Long count,
                                              String orderAttribute, Boolean orderAscending)
    {
        Long pageCount = (count / pageSize) + ((count % pageSize) > 0 ? 1 : 0);

        PaginationListMetaData meta = new PaginationListMetaData();
        meta.setTotalCount(count);
        meta.setCurrentPage(page);
        meta.setPageSize(pageSize);
        meta.setSortAscending(orderAscending);
        meta.setSortAttribute(orderAttribute);
        meta.setPageCount(pageCount.intValue());

        return meta;
    }
}
