package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.poandinventorytracker.AsinPoTrackerModel;
import com.flywheel.catalog.api.model.poandinventorytracker.ComparisonModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoGridModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoIssuesModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationAttachmentModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationValueFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.PoAndInventoryDashboardRepository;
import com.flywheel.catalog.api.service.PoAndInventoryDashboardService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.PoAndInventoryFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.util.FlywheelUtils;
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

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

/**
 * @author akhawar
 */

@Service
public class PoAndInventoryDashboardServiceImpl extends AbstractRetailDates implements PoAndInventoryDashboardService {

    private final static Logger LOGGER = LoggerFactory.getLogger(PoAndInventoryDashboardServiceImpl.class);

    @Autowired
    @Qualifier("RedshiftTransactionHandler")
    private TransactionHandler transactionHandler;

    @Value("${lambda.export.po}")
    private String exportLambda;

    @Autowired
    private PoAndInventoryDashboardRepository repository;

    @Autowired
    private AsinSegmentationDetailRepository asinSegmentationDetailRepository;

    @Override
    public List<String> getDistinctVendorCodes(PoAndInventoryFilter filter) {
        return repository.getDistinctVendorCodes(filter);
    }

    @Override
    public Map<String, Map<String, String>> getDataDates(Long businessUnitId) {
        return repository.getMaxDates(businessUnitId);
    }

    //TODO: too much going on - needs rewrite
    @Override
    public Map<String, Object> getWidgetData(PoAndInventoryFilter filter) {

        LocalDate tempDate;
        LocalDate lastYearStartDate;
        LocalDate lastYearEndDate;

        LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
        LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());
        LocalDate previousPeriodStartDate;

        Double acceptedOrdersCurrent = 0.0;
        Double acceptedOrdersPrevious = 0.0;
        Double submittedOrdersCurrent = 0.0;
        Double submittedOrdersPrevious = 0.0;

        List<ComparisonModel> models = new ArrayList<>();

        ComparisonModel fytdResult = new ComparisonModel();
        ComparisonModel lfytdResult = new ComparisonModel();
        List<ComparisonModel> intervalBasedResults;
        List<ComparisonModel> currentIntervalBasedResults;

        ComparisonModel submittedOrders = new ComparisonModel();
        ComparisonModel acceptedOrders = new ComparisonModel();
        ComparisonModel cutRate = new ComparisonModel();
        ComparisonModel poQuantities = new ComparisonModel();
        List<ComparisonModel> wowMomResults = new ArrayList<>();

        Map<Pair<Integer, Integer>, ComparisonModel> intervalResultsMap = new HashMap<>();
        Map<Pair<Integer, Integer>, ComparisonModel> currentIntervalResultsMap = new HashMap<>();

        switch (filter.getInterval()) {

            case DAILY:

                int daySpan = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

                previousPeriodStartDate = startDate.minusDays(daySpan);

                filter.setStartDate(previousPeriodStartDate.toString());
                filter.setEndDate(endDate.toString());

                //TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
                models.addAll(transactionHandler.runInTransaction(() -> repository.getAggregateData(filter)));

                fytdResult = models.stream().
                        filter(x -> x.getRowKey().equalsIgnoreCase("FYTD_RESULTS")).findFirst().orElse(new ComparisonModel());

                lfytdResult = models.stream().
                        filter(x -> x.getRowKey().equalsIgnoreCase("LFYTD_RESULTS")).findFirst().orElse(new ComparisonModel());

                intervalBasedResults = models.stream().
                        filter(x -> x.getRowKey().equalsIgnoreCase("INTERVAL_BASED_RESULTS")).collect(Collectors.toList());

                intervalBasedResults.forEach(x -> intervalResultsMap.putIfAbsent(Pair.of(x.getWeekOrMonth(), x.getYear()), x));

                for (int day = 0; day < daySpan; day++) {

                    ComparisonModel currentDaySpanModel = intervalResultsMap.getOrDefault(
                            Pair.of(startDate.getDayOfYear(), startDate.getYear()),
                            new ComparisonModel(startDate.getDayOfMonth(), startDate.getMonthValue(), startDate.getYear()));

                    ComparisonModel previousDaySpanModel = intervalResultsMap.getOrDefault(
                            Pair.of(previousPeriodStartDate.getDayOfYear(), previousPeriodStartDate.getYear()),
                            new ComparisonModel());

                    //At daily level, this field corresponds to the day number of the year.
                    //We want it to represent the actual month to be able to formulate a date based on day/month/year.
                    //Overwriting the value retrieved from the database here.
                    currentDaySpanModel.setWeekOrMonth(startDate.getMonthValue());

                    LocalDate priorDayStartDate = startDate.minusDays(1);

                    ComparisonModel priorDayModel = intervalResultsMap.getOrDefault(
                            Pair.of(priorDayStartDate.getDayOfYear(), priorDayStartDate.getYear()),
                            new ComparisonModel());

                    currentDaySpanModel.setAcceptedOrdersPrevious(priorDayModel.getAcceptedOrdersCurrent());
                    currentDaySpanModel.setSubmittedOrdersPrevious(priorDayModel.getSubmittedOrdersCurrent());
                    currentDaySpanModel.setAcceptedOrdersPercentageChange(currentDaySpanModel.getAcceptedOrdersCurrent() != null
                            && priorDayModel.getAcceptedOrdersCurrent() != null
                            && !priorDayModel.getAcceptedOrdersCurrent().equals(0.0) ?
                            Math.round(((currentDaySpanModel.getAcceptedOrdersCurrent() / priorDayModel.getAcceptedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);
                    currentDaySpanModel.setSubmittedOrdersPercentageChange(currentDaySpanModel.getSubmittedOrdersCurrent() != null
                            && priorDayModel.getSubmittedOrdersCurrent() != null
                            && !priorDayModel.getSubmittedOrdersCurrent().equals(0.0) ?
                            Math.round(((currentDaySpanModel.getSubmittedOrdersCurrent() / priorDayModel.getSubmittedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);
                    currentDaySpanModel.setRejectedOrdersPercentage(currentDaySpanModel.getAcceptedOrdersCurrent() != null
                            && currentDaySpanModel.getSubmittedOrdersCurrent()!=null
                            && !currentDaySpanModel.getSubmittedOrdersCurrent().equals(0.0)?
                            Math.round((((currentDaySpanModel.getSubmittedOrdersCurrent() - currentDaySpanModel.getAcceptedOrdersCurrent())/currentDaySpanModel.getSubmittedOrdersCurrent()) * 100 ) * 1.0) /1.0: null);

                    wowMomResults.add(currentDaySpanModel);

                    if(currentDaySpanModel.getAcceptedOrdersCurrent() != null)
                        acceptedOrdersCurrent += currentDaySpanModel.getAcceptedOrdersCurrent();
                    if(currentDaySpanModel.getSubmittedOrdersCurrent() != null)
                        submittedOrdersCurrent += currentDaySpanModel.getSubmittedOrdersCurrent();

                    if(previousDaySpanModel.getAcceptedOrdersCurrent() != null)
                        acceptedOrdersPrevious += previousDaySpanModel.getAcceptedOrdersCurrent();
                    if(previousDaySpanModel.getSubmittedOrdersCurrent() != null)
                        submittedOrdersPrevious += previousDaySpanModel.getSubmittedOrdersCurrent();

                    startDate = startDate.plusDays(1);
                    previousPeriodStartDate = previousPeriodStartDate.plusDays(1);

                }

                currentIntervalBasedResults = models.stream().filter(x ->
                        x.getRowKey().equalsIgnoreCase("CURRENT_INTERVAL_BASED_RESULTS")).collect(Collectors.toList());

                currentIntervalBasedResults.forEach(x -> currentIntervalResultsMap.putIfAbsent(Pair.of(x.getDay(), x.getYear()), x));

                LocalDate currentDailyDate = getNormalizedStartDate(filter.getMaxPoDate(), filter.getInterval());
                ComparisonModel currentDay = intervalResultsMap.getOrDefault(
                        Pair.of(currentDailyDate.getDayOfYear(), currentDailyDate.getYear()),
                        new ComparisonModel(currentDailyDate.getDayOfMonth(), currentDailyDate.getMonthValue(), currentDailyDate.getYear()));
                currentDailyDate = currentDailyDate.minusDays(1);
                ComparisonModel previousDay = intervalResultsMap.getOrDefault(
                        Pair.of(currentDailyDate.getDayOfYear(), currentDailyDate.getYear()),
                        new ComparisonModel(currentDailyDate.getDayOfMonth(), currentDailyDate.getMonthValue(), currentDailyDate.getYear()));
                poQuantities.setDay(currentDay.getDay());
                poQuantities.setWeekOrMonth(currentDay.getWeekOrMonth());
                poQuantities.setYear(currentDay.getYear());

                poQuantities.setPoQuantityCurrent(currentDay.getAcceptedOrdersCurrent());
                poQuantities.setPoQuantityPrevious(previousDay.getAcceptedOrdersCurrent());
                poQuantities.setPoQuantityPercentageChange(currentDay.getAcceptedOrdersCurrent() != null
                        && previousDay.getAcceptedOrdersCurrent() != null
                        && !previousDay.getAcceptedOrdersCurrent().equals(0.0) ?
                        Math.round(((currentDay.getAcceptedOrdersCurrent() / previousDay.getAcceptedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);
                break;

            case WEEKLY:

                WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

                int weekSpan = (int) (ChronoUnit.DAYS.between(startDate, endDate) + 1) / 7;

                previousPeriodStartDate = startDate.with(weekFields.dayOfWeek(), 1L).minusWeeks(weekSpan);

                filter.setStartDate(previousPeriodStartDate.toString());
                filter.setEndDate(endDate.toString());

                //TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
                models.addAll(transactionHandler.runInTransaction(() -> repository.getAggregateData(filter)));

                fytdResult = models.stream().filter(x -> x.getRowKey().equalsIgnoreCase("FYTD_RESULTS")).
                        findFirst().orElse(new ComparisonModel());

                lfytdResult = models.stream().filter(x -> x.getRowKey().equalsIgnoreCase("LFYTD_RESULTS")).
                        findFirst().orElse(new ComparisonModel());

                intervalBasedResults = models.stream().filter(x -> x.getRowKey().equalsIgnoreCase("INTERVAL_BASED_RESULTS")).
                        collect(Collectors.toList());

                intervalBasedResults.forEach(x -> intervalResultsMap.putIfAbsent(Pair.of(x.getWeekOrMonth(), x.getYear()), x));

                for(int week = 0; week < weekSpan; week++) {

                    ComparisonModel currentWeekSpanModel = intervalResultsMap.getOrDefault(
                            Pair.of(startDate.get(weekFields.weekOfWeekBasedYear()), startDate.getYear()),
                            new ComparisonModel(startDate.getDayOfMonth(), startDate.getMonthValue(), startDate.getYear()));

                    ComparisonModel previousWeekSpanModel = intervalResultsMap.getOrDefault(
                            Pair.of(previousPeriodStartDate.get(weekFields.weekOfWeekBasedYear()), previousPeriodStartDate.getYear()),
                            new ComparisonModel());

                    //At weekly level, this field corresponds to the week number of the year.
                    //We want it to represent the actual month to be able to formulate a date based on day/month/year.
                    //Overwriting the value retrieved from the database here.
                    currentWeekSpanModel.setWeekOrMonth(startDate.getMonthValue());

                    LocalDate priorWeekStartDate = startDate.with(weekFields.dayOfWeek(), 1L).minusWeeks(1);

                    ComparisonModel priorWeekModel = intervalResultsMap.getOrDefault(
                            Pair.of(priorWeekStartDate.get(weekFields.weekOfWeekBasedYear()), priorWeekStartDate.getYear()),
                            new ComparisonModel());

                    currentWeekSpanModel.setAcceptedOrdersPrevious(priorWeekModel.getAcceptedOrdersCurrent());
                    currentWeekSpanModel.setSubmittedOrdersPrevious(priorWeekModel.getSubmittedOrdersCurrent());
                    currentWeekSpanModel.setAcceptedOrdersPercentageChange(currentWeekSpanModel.getAcceptedOrdersCurrent() != null
                            && priorWeekModel.getAcceptedOrdersCurrent() != null
                            && !priorWeekModel.getAcceptedOrdersCurrent().equals(0.0) ?
                            Math.round(((currentWeekSpanModel.getAcceptedOrdersCurrent() / priorWeekModel.getAcceptedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);
                    currentWeekSpanModel.setSubmittedOrdersPercentageChange(currentWeekSpanModel.getSubmittedOrdersCurrent() != null
                            && priorWeekModel.getSubmittedOrdersCurrent() != null
                            && !priorWeekModel.getSubmittedOrdersCurrent().equals(0.0) ?
                            Math.round(((currentWeekSpanModel.getSubmittedOrdersCurrent() / priorWeekModel.getSubmittedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);
                    currentWeekSpanModel.setRejectedOrdersPercentage(currentWeekSpanModel.getAcceptedOrdersCurrent() != null
                            && currentWeekSpanModel.getSubmittedOrdersCurrent()!=null
                            && !currentWeekSpanModel.getSubmittedOrdersCurrent().equals(0.0)?
                            Math.round((((currentWeekSpanModel.getSubmittedOrdersCurrent() - currentWeekSpanModel.getAcceptedOrdersCurrent())/currentWeekSpanModel.getSubmittedOrdersCurrent()) * 100 ) * 1.0) /1.0: null);

                    wowMomResults.add(currentWeekSpanModel);

                    if(currentWeekSpanModel.getAcceptedOrdersCurrent() != null)
                        acceptedOrdersCurrent += currentWeekSpanModel.getAcceptedOrdersCurrent();
                    if(currentWeekSpanModel.getSubmittedOrdersCurrent() != null)
                        submittedOrdersCurrent += currentWeekSpanModel.getSubmittedOrdersCurrent();

                    if(previousWeekSpanModel.getAcceptedOrdersCurrent() != null)
                        acceptedOrdersPrevious += previousWeekSpanModel.getAcceptedOrdersCurrent();
                    if(previousWeekSpanModel.getSubmittedOrdersCurrent() != null)
                        submittedOrdersPrevious += previousWeekSpanModel.getSubmittedOrdersCurrent();
                    
                    

                    startDate = startDate.plusWeeks(1);
                    previousPeriodStartDate = previousPeriodStartDate.plusWeeks(1);
                }
                
                currentIntervalBasedResults = models.stream().filter(x -> x.getRowKey().equalsIgnoreCase("CURRENT_INTERVAL_BASED_RESULTS")).
                        collect(Collectors.toList());

                currentIntervalBasedResults.forEach(x -> currentIntervalResultsMap.putIfAbsent(Pair.of(x.getWeekOrMonth(), x.getYear()), x));
                
                LocalDate currentDate = getNormalizedStartDate(filter.getMaxPoDate(), filter.getInterval());
                ComparisonModel currentWeek = currentIntervalResultsMap.getOrDefault(
                        Pair.of(currentDate.get(weekFields.weekOfWeekBasedYear()), currentDate.getYear()),
                        new ComparisonModel(currentDate.getDayOfMonth(), currentDate.getMonthValue(), currentDate.getYear()));
                poQuantities.setWeekOrMonth(currentDate.getMonthValue());
                currentDate = currentDate.minusWeeks(1);
                ComparisonModel previousWeek = currentIntervalResultsMap.getOrDefault(
                        Pair.of(currentDate.get(weekFields.weekOfWeekBasedYear()), currentDate.getYear()),
                        new ComparisonModel(currentDate.getDayOfMonth(), currentDate.getMonthValue(), currentDate.getYear()));
                poQuantities.setDay(currentWeek.getDay());
                poQuantities.setYear(currentWeek.getYear());
                
                poQuantities.setPoQuantityCurrent(currentWeek.getAcceptedOrdersCurrent());
                poQuantities.setPoQuantityPrevious(previousWeek.getAcceptedOrdersCurrent());
                poQuantities.setPoQuantityPercentageChange(currentWeek.getAcceptedOrdersCurrent() != null
                        && previousWeek.getAcceptedOrdersCurrent() != null
                        && !previousWeek.getAcceptedOrdersCurrent().equals(0.0) ?
                        Math.round(((currentWeek.getAcceptedOrdersCurrent() / previousWeek.getAcceptedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);

                break;

            case MONTHLY:

                int monthSpan = (int) ChronoUnit.MONTHS.between(startDate, endDate) + 1;

                previousPeriodStartDate = startDate.minusMonths(monthSpan).withDayOfMonth(1);

                filter.setStartDate(previousPeriodStartDate.toString());
                filter.setEndDate(endDate.toString());

                //TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
                models.addAll(transactionHandler.runInTransaction(() -> repository.getAggregateData(filter)));

                fytdResult = models.stream().
                        filter(x -> x.getRowKey().equalsIgnoreCase("FYTD_RESULTS")).findFirst().orElse(new ComparisonModel());

                lfytdResult = models.stream().
                        filter(x -> x.getRowKey().equalsIgnoreCase("LFYTD_RESULTS")).findFirst().orElse(new ComparisonModel());

                intervalBasedResults = models.stream().filter(x ->
                        x.getRowKey().equalsIgnoreCase("INTERVAL_BASED_RESULTS")).collect(Collectors.toList());

                intervalBasedResults.forEach(x -> intervalResultsMap.putIfAbsent(Pair.of(x.getWeekOrMonth(), x.getYear()), x));

                for (int month = 0; month < monthSpan; month++) {

                    ComparisonModel currentMonthSpanModel = intervalResultsMap.getOrDefault(
                            Pair.of(startDate.getMonthValue(), startDate.getYear()),
                            new ComparisonModel(startDate.getDayOfMonth(), startDate.getMonthValue(), startDate.getYear()));

                    ComparisonModel previousMonthSpanModel = intervalResultsMap.getOrDefault(
                            Pair.of(previousPeriodStartDate.getMonthValue(), previousPeriodStartDate.getYear()),
                            new ComparisonModel());

                    LocalDate priorMonthStartDate = startDate.minusMonths(1);

                    ComparisonModel priorMonthModel = intervalResultsMap.getOrDefault(
                            Pair.of(priorMonthStartDate.getMonthValue(), priorMonthStartDate.getYear()),
                            new ComparisonModel());

                    currentMonthSpanModel.setAcceptedOrdersPrevious(priorMonthModel.getAcceptedOrdersCurrent());
                    currentMonthSpanModel.setSubmittedOrdersPrevious(priorMonthModel.getSubmittedOrdersCurrent());
                    currentMonthSpanModel.setAcceptedOrdersPercentageChange(currentMonthSpanModel.getAcceptedOrdersCurrent() != null
                            && priorMonthModel.getAcceptedOrdersCurrent() != null
                            && !priorMonthModel.getAcceptedOrdersCurrent().equals(0.0) ?
                            Math.round(((currentMonthSpanModel.getAcceptedOrdersCurrent() / priorMonthModel.getAcceptedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);
                    currentMonthSpanModel.setSubmittedOrdersPercentageChange(currentMonthSpanModel.getSubmittedOrdersCurrent() != null
                            && priorMonthModel.getSubmittedOrdersCurrent() != null
                            && !priorMonthModel.getSubmittedOrdersCurrent().equals(0.0) ?
                            Math.round(((currentMonthSpanModel.getSubmittedOrdersCurrent() / priorMonthModel.getSubmittedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);
                    currentMonthSpanModel.setRejectedOrdersPercentage(currentMonthSpanModel.getAcceptedOrdersCurrent() != null
                            && currentMonthSpanModel.getSubmittedOrdersCurrent()!=null
                            && !currentMonthSpanModel.getSubmittedOrdersCurrent().equals(0.0)?
                            Math.round((((currentMonthSpanModel.getSubmittedOrdersCurrent() - currentMonthSpanModel.getAcceptedOrdersCurrent())/currentMonthSpanModel.getSubmittedOrdersCurrent()) * 100 ) * 1.0) /1.0: null);

                    wowMomResults.add(currentMonthSpanModel);

                    if(currentMonthSpanModel.getAcceptedOrdersCurrent() != null)
                        acceptedOrdersCurrent += currentMonthSpanModel.getAcceptedOrdersCurrent();
                    if(currentMonthSpanModel.getSubmittedOrdersCurrent() != null)
                        submittedOrdersCurrent += currentMonthSpanModel.getSubmittedOrdersCurrent();
                    
                    if(previousMonthSpanModel.getAcceptedOrdersCurrent() != null)
                        acceptedOrdersPrevious += previousMonthSpanModel.getAcceptedOrdersCurrent();
                    if(previousMonthSpanModel.getSubmittedOrdersCurrent() != null)
                        submittedOrdersPrevious += previousMonthSpanModel.getSubmittedOrdersCurrent();
                    
                    startDate = startDate.plusMonths(1);
                    previousPeriodStartDate = previousPeriodStartDate.plusMonths(1);

                }
                
                currentIntervalBasedResults = models.stream().filter(x ->
                x.getRowKey().equalsIgnoreCase("CURRENT_INTERVAL_BASED_RESULTS")).collect(Collectors.toList());

                currentIntervalBasedResults.forEach(x -> currentIntervalResultsMap.putIfAbsent(Pair.of(x.getWeekOrMonth(), x.getYear()), x));
                
                LocalDate currentMonthlyDate = getNormalizedStartDate(filter.getMaxPoDate(), filter.getInterval());
                ComparisonModel currentMonth = intervalResultsMap.getOrDefault(
                        Pair.of(currentMonthlyDate.getMonthValue(), currentMonthlyDate.getYear()),
                        new ComparisonModel(currentMonthlyDate.getDayOfMonth(), currentMonthlyDate.getMonthValue(), currentMonthlyDate.getYear()));
                currentMonthlyDate = currentMonthlyDate.minusMonths(1);
                ComparisonModel previousMonth = intervalResultsMap.getOrDefault(
                        Pair.of(currentMonthlyDate.getMonthValue(), currentMonthlyDate.getYear()),
                        new ComparisonModel(currentMonthlyDate.getDayOfMonth(), currentMonthlyDate.getMonthValue(), currentMonthlyDate.getYear()));
                poQuantities.setDay(currentMonth.getDay());
                poQuantities.setWeekOrMonth(currentMonth.getWeekOrMonth());
                poQuantities.setYear(currentMonth.getYear());
                
                poQuantities.setPoQuantityCurrent(currentMonth.getAcceptedOrdersCurrent());
                poQuantities.setPoQuantityPrevious(previousMonth.getAcceptedOrdersCurrent());
                poQuantities.setPoQuantityPercentageChange(currentMonth.getAcceptedOrdersCurrent() != null
                        && previousMonth.getAcceptedOrdersCurrent() != null
                        && !previousMonth.getAcceptedOrdersCurrent().equals(0.0) ?
                        Math.round(((currentMonth.getAcceptedOrdersCurrent() / previousMonth.getAcceptedOrdersCurrent() - 1) * 100) * 1.0) / 1.0 : null);

                break;
        }

        submittedOrders.setSubmittedOrdersFytd(fytdResult.getSubmittedOrdersCurrent());
        submittedOrders.setSubmittedOrdersLfytd(lfytdResult.getSubmittedOrdersCurrent());

        acceptedOrders.setAcceptedOrdersFytd(fytdResult.getAcceptedOrdersCurrent());
        acceptedOrders.setAcceptedOrdersLfytd(lfytdResult.getAcceptedOrdersCurrent());

        cutRate.setCutRateFytd(fytdResult.getCutRate());
        cutRate.setCutRateLfytd(lfytdResult.getCutRate());
        
        poQuantities.setPoQuantityFytd(fytdResult.getPoQuantityCurrent());
        poQuantities.setPoQuantityLfytd(lfytdResult.getPoQuantityCurrent());


        submittedOrders.setSubmittedOrdersCurrent(submittedOrdersCurrent);
        submittedOrders.setSubmittedOrdersPercentageChange(submittedOrdersPrevious.equals(0.0) ?
                null : Math.round(((submittedOrdersCurrent / submittedOrdersPrevious - 1) * 100) * 1.0) / 1.0);
        submittedOrders.setSubmittedOrdersFytdPercentageChange(submittedOrders.getSubmittedOrdersFytd() != null
                && submittedOrders.getSubmittedOrdersLfytd() != null
                && !submittedOrders.getSubmittedOrdersLfytd().equals(0.0) ?
                Math.round(((submittedOrders.getSubmittedOrdersFytd() / submittedOrders.getSubmittedOrdersLfytd() - 1) * 100) * 1.0) / 1.0 : null);

        acceptedOrders.setAcceptedOrdersCurrent(acceptedOrdersCurrent);
        acceptedOrders.setAcceptedOrdersPercentageChange(acceptedOrdersPrevious.equals(0.0) ?
                null : Math.round(((acceptedOrdersCurrent / acceptedOrdersPrevious - 1) * 100) * 1.0) / 1.0);
        acceptedOrders.setAcceptedOrdersFytdPercentageChange(acceptedOrders.getAcceptedOrdersFytd() != null
                && acceptedOrders.getAcceptedOrdersLfytd() != null
                && !acceptedOrders.getAcceptedOrdersLfytd().equals(0.0) ?
                Math.round(((acceptedOrders.getAcceptedOrdersFytd() / acceptedOrders.getAcceptedOrdersLfytd() - 1) * 100) * 1.0) / 1.0 : null);

        cutRate.setCutRate(!submittedOrdersCurrent.equals(0.0) ?
                Math.round(((1 - acceptedOrdersCurrent / submittedOrdersCurrent) * 100) * 1.0) / 1.0 : null);

        Double cutRatePrevious = !submittedOrdersPrevious.equals(0.0) ?
                Math.round(((1 - acceptedOrdersPrevious / submittedOrdersPrevious) * 100) * 1.0) / 1.0 : null;

        cutRate.setCutRatePercentageChange(cutRate.getCutRate() != null && cutRatePrevious != null && !cutRatePrevious.equals(0.0) ?
                Math.round(((cutRate.getCutRate() / cutRatePrevious - 1) * 100) * 1.0) / 1.0 : null);

        cutRate.setCutRateFytdPercentageChange(cutRate.getCutRateFytd() != null && cutRate.getCutRateLfytd() != null
                && !cutRate.getCutRateLfytd().equals(0.0) ? Math.round(((cutRate.getCutRateFytd() / cutRate.getCutRateLfytd() - 1) * 100) * 1.0) / 1.0 : null);

        
        HashMap<String, Object> results = new HashMap<>();

        results.put("acceptedOrders", acceptedOrders);
        results.put("submittedOrders", submittedOrders);
        results.put("cutRate", cutRate);
        results.put("wowMom", wowMomResults);
        results.put("poQuantities", poQuantities);

        return results;
    }

    @Override
    public PaginationList<PoGridModel> getGridDataByFilter(PoAndInventoryFilter filter) {

        //TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
        Pair<Long, List<PoGridModel>> countAndModels =
                transactionHandler.runInTransaction(() -> repository.getAsinDataByFilter(filter));

		if (filter.getGroupByField().equals("ASIN")) {
			List<Long> asinIds = new ArrayList<>();
			countAndModels.getRight().forEach(row -> {
				row.getRowValue().forEach(value -> {
					if (value.getColumnLabel().equals("asinid")) {
						asinIds.add(Long.valueOf(value.getColumnValue()));
					}
				});
			});

			if (!countAndModels.getRight().isEmpty()) {
                Map<Long, List<SegmentationAttachmentModel>> mapping = asinSegmentationDetailRepository
                        .getAsinSegmentationDetails(asinIds, filter.getBusinessUnitId());
                asinSegmentationAttachment(countAndModels.getRight(), mapping);
			}
		}

        return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
                filter.getPagingAttributes().getPageSize(), countAndModels.getLeft(),
                filter.getPagingAttributes().getOrderAttribute(),
                filter.getPagingAttributes().getOrderAscending(),
                countAndModels.getRight());
    }

    @Override
    public String generateExport(PoAndInventoryFilter filter) throws JsonProcessingException{

        filter.setStartDate(getNormalizedStartDate(filter.getStartDate(), filter.getInterval()).toString());
        filter.setEndDate(getNormalizedEndDate(filter.getEndDate(), filter.getInterval()).toString());

        String query = repository.generateExportQueryByFilter(filter);

        // System.out.println(query);

        query = StringUtils.replace(query, "\"", "\\\"")
                .replaceAll("\n", " ")
                .replaceAll("\r", " ")
                .replaceAll("\t", " ");

        Map<String, Object> inputJson = new HashMap<>();
        inputJson.put("poAndInventoryFilter",filter);
        inputJson.put("query", query);

        ObjectMapper objectMapper = new ObjectMapper();
        String requestJson = "";
        requestJson = objectMapper.writeValueAsString(inputJson);

        ByteBuffer result = invokeLambda(exportLambda, requestJson);

        CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
        String fileUrl;
        try {
            fileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
        } catch (InterruptedException | ExecutionException e) {
            LOGGER.error(e.getMessage(), e);
            throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
                    FlywheelErrorMessages.TECHNICAL_EXCEPTION);
        }
        return fileUrl.replace("\"", StringUtils.EMPTY);
    }
    
	@Override
	public PoIssuesModel findAllPoIssues(PoAndInventoryFilter filter) {
		return repository.findAllPoIssues(filter);
	}

	@Override
	public List<String> getDistinctPoNumbers(PoAndInventoryFilter filter) {
		return repository.getAllPoNumbers(filter);
	}

    @Override
    public Boolean checkPoApiDataInfo(PoAndInventoryFilter filter) {
        return repository.checkPoApiDataInfo(filter);
    }

    /**
     *
     * @param asinSegmentationList
     * @param recordsFetched
     */
    private void attachAsinSegmentationDetail(List<PoGridModel> asinSegmentationList,
                                                 Map<Long, List<AsinSegmentationDetailModel>> recordsFetched) {

        asinSegmentationList.forEach(paginatedItem -> {

            List<SegmentationDetailFragmentModel> asinSegmentDetailList = new ArrayList<>();

            paginatedItem.getRowValue().forEach(value ->{
                if(value.getColumnLabel().equals("asinid")){
                    if (recordsFetched.containsKey(Long.valueOf(value.getColumnValue()))) {

                        recordsFetched.get(Long.valueOf(value.getColumnValue())).forEach(filteredDetailItem -> {

                            AsinSegmentationValueModel segmentationValue = filteredDetailItem.getAsinSegmentationValue();
                            AsinSegmentationTypeModel segmentationType = segmentationValue.getAsinSegmentation();

                            SegmentationValueFragmentModel segmentationValueFragment = new SegmentationValueFragmentModel();
                            segmentationValueFragment.setSegmentationValueId(segmentationValue.getId());
                            segmentationValueFragment.setSegmentationValue(segmentationValue.getSegmentationValue());

                            SegmentationDetailFragmentModel segmentationDetailFragmentModel = new SegmentationDetailFragmentModel();
                            segmentationDetailFragmentModel.setId(filteredDetailItem.getId());
                            segmentationDetailFragmentModel.setSegmentationTypeId(segmentationType.getId());
                            segmentationDetailFragmentModel.setSegmentationLabel(segmentationType.getSegmentationLabel());
                            segmentationDetailFragmentModel.setSegmentationValue(segmentationValueFragment);
                            segmentationDetailFragmentModel.setActive(filteredDetailItem.getActive());

                            asinSegmentDetailList.add(segmentationDetailFragmentModel);

                        });
                    }
                }

            });
            paginatedItem.setSegmentationDetailFragments(asinSegmentDetailList);

        });
    }


    private void asinSegmentationAttachment(List<PoGridModel> asinSegmentationList,
                                              Map<Long, List<SegmentationAttachmentModel>> recordsFetched) {

        asinSegmentationList.forEach(paginatedItem -> {

            List<SegmentationDetailFragmentModel> asinSegmentDetailList = new ArrayList<>();

            paginatedItem.getRowValue().forEach(value ->{
                if(value.getColumnLabel().equals("asinid")){
                    if (recordsFetched.containsKey(Long.valueOf(value.getColumnValue()))) {

                        recordsFetched.get(Long.valueOf(value.getColumnValue())).forEach(filteredDetailItem -> {
                            asinSegmentDetailList.add( (SegmentationDetailFragmentModel) filteredDetailItem);
                        });
                    }
                }

            });
            paginatedItem.setSegmentationDetailFragments(asinSegmentDetailList);

        });
    }
}