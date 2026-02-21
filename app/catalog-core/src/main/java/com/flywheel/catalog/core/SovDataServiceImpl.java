package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.brandgrouping.BrandGroupDetailModel;
import com.flywheel.catalog.api.model.brandgrouping.BusinessUnitBrandColorModel;
import com.flywheel.catalog.api.model.brandgrouping.SearchQueryBrandGroupModel;
import com.flywheel.catalog.api.model.brandgrouping.SovBrandCountryModel;
import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.model.sov.*;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.SovDataService;
import com.flywheel.commons.aws.S3Proxy;
import com.flywheel.commons.exception.business.BrandGroupException;
import com.flywheel.commons.filter.BusinessUnitBrandColorFilter;
import com.flywheel.commons.filter.SovBrandGroupingFilter;
import com.flywheel.commons.filter.SovReportFilter;
import com.flywheel.commons.filter.UngroupedBrandsFilter;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.message.FlywheelErrorMessages;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;


//TODO: This class is too complicated and unreadable - needs complete rewrite

/**
 * @author akhawar
 */
@Service
public abstract class SovDataServiceImpl implements SovDataService {

    @Value("${aws.accessKey}")
    private String accessKey;

    @Value("${aws.secretKey}")
    private String secretKey;

    @Value("${aws.s3.endpointUrl}")
    private String endpointUrl;

    @Value("${aws.s3.bucket.csvFiles}")
    private String bucketName;

    @Autowired
    private SovDataRepository sovDataRepository;

    @Autowired
    private BrandGroupDetailRepository brandGroupDetailRepository;

    @Autowired
    private SearchQueryBrandGroupRepository searchQueryBrandGroupRepository;

    @Autowired
    private BusinessUnitRepository businessUnitRepository;

    @Autowired
    private SovBrandCountryRepository sovBrandCountryRepository;

    @Autowired
    private BusinessUnitBrandColorRepository businessUnitBrandColorRepository;

    @Autowired
    private S3Proxy s3Proxy;

    protected static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final Logger LOGGER = LoggerFactory.getLogger(SovDataServiceImpl.class);

    protected abstract BaseSovDataRepository getRepository();

    @Override
    public SovResponseModel getSovDataByFilter(SovReportFilter filter) {

        final SovReportFilter brandSovFilter = new SovReportFilter(filter);
        final SovReportFilter asinSovFilter = new SovReportFilter(filter);
        final Map<String, String> brandToColorCodeLookup = new LinkedHashMap<>();

        SovModel brandSov = null;
        SovModel asinSov = null;

        if(filter.isBrandSov()) {
            final List<SovDataModel> brandSovDataModels = sovDataRepository.getBrandSovDataModels(brandSovFilter);
            brandSov = generateBrandSovModel(brandToColorCodeLookup, brandSovFilter, brandSovDataModels);
            brandSov.getSovData().forEach(bs->{
                if(bs.getGroupedBrands()!=null){
                bs.getGroupedBrands().forEach(gb->{
                    int size = gb.getGroupSharePercentage().size();
                    List<SovBrandAsinModel> temp = new ArrayList<>();
                    List<SovBrandAsinModel> sovBrandAsinModelList = searchQueryBrandGroupRepository.getAllGroupDetails(gb.getGroupId(),size);
                    List<String> brands = new ArrayList<>();
                    gb.getBrandSovData().forEach(gbsd->{
                        brands.add(gbsd.getBrand());
                    });
                        sovBrandAsinModelList.forEach(bl->{
                            if(!brands.contains(bl.getBrand())){
                                temp.add(bl);
                            }
                        });

                    temp.forEach(t->{
                        gb.getBrandSovData().add(t);
                    });

                    if (gb.getBrandSovData() != null) {
                        gb.getBrandSovData().forEach(gbsd -> {
                            double[] sum = {0};
                            gbsd.getSharePercentages().forEach(gsp -> {
                                if (gsp != null) {
                                    sum[0] += gsp.doubleValue();
                                }
                            });
                            gbsd.setTotalShare(sum[0]);
                        });

                        List<SovBrandAsinModel> sortedList = gb.getBrandSovData().stream()
                                .sorted(Comparator.comparing(SovBrandAsinModel::getTotalShare).reversed())
                                .collect(Collectors.toList());
                        gb.setBrandSovData(sortedList);
                    }
                });

                }
            });

            if(brandSov.getSovData() !=null ) {
                brandSov.getSovData().forEach(bs -> {
                    if (bs.getBrandSovData() != null) {
                        bs.getBrandSovData().forEach(gbsd -> {
                            double[] sum = {0};
                            gbsd.getSharePercentages().forEach(gsp -> {
                                if (gsp != null) {
                                    sum[0] += gsp.doubleValue();
                                }
                            });
                            gbsd.setTotalShare(sum[0]);
                        });

                        List<SovBrandAsinModel> sortedList = bs.getBrandSovData().stream()
                                .sorted(Comparator.comparing(SovBrandAsinModel::getTotalShare).reversed())
                                .collect(Collectors.toList());
                        bs.setBrandSovData(sortedList);
                    }
                });
            }

        }

        if(filter.isAsinSov()) {
            if((filter.getBrands() == null || filter.getBrands().size() == 0) && (filter.getAsins() == null || filter.getAsins().size() == 0)) {
                throw new FlywheelTechnicalException(HttpStatus.BAD_REQUEST, ErrorCode.TECHNICAL_EXCEPTION,
                        FlywheelErrorMessages.TECHNICAL_EXCEPTION);
            } else {
                final List<SovDataModel> asinSovDataModels = sovDataRepository.getAsinSovDataModels(asinSovFilter);
                asinSov = generateAsinSovModel(asinSovDataModels, brandToColorCodeLookup, asinSovFilter);
            }
        }

        return new SovResponseModel(brandSov, asinSov, null);
    }

    @Override
    public SovAsinShareResponseModel getAsinSovDataByFilterWithAsinShare(SovReportFilter filter) {

        final SovReportFilter asinSovFilter = new SovReportFilter(filter);
        final Map<String, String> brandToColorCodeLookup = new LinkedHashMap<>();

        SovModel brandSov = null;
        SovModelAsinShare asinSov = null;

        if(filter.isAsinSov()) {
            if((filter.getBrands() == null || filter.getBrands().size() == 0) && (filter.getAsins() == null || filter.getAsins().size() == 0)) {
                throw new FlywheelTechnicalException(HttpStatus.BAD_REQUEST, ErrorCode.TECHNICAL_EXCEPTION,
                        FlywheelErrorMessages.TECHNICAL_EXCEPTION);
            } else {
                final List<SovDataModel> asinSovDataModels = sovDataRepository.getAsinSovDataModelsWithAsinShare(asinSovFilter);
                asinSov = generateAsinSovModelWithAsinShare(asinSovDataModels, brandToColorCodeLookup, asinSovFilter);
            }
        }

        return new SovAsinShareResponseModel(brandSov, asinSov, null);
    }

    @Override
    public SovResponseModel getWeightedSovDataByFilter(final SovReportFilter filter) {

        final List<SovDataModel> sovDataModels = fetchWeightedSovDataModels(filter);

        final var eligible =
                getFilteredWeightedSovModels(sovDataModels, filter);

        return new SovResponseModel
                (
                        generateWeightedSovModel(eligible.getKey(), filter),
                        null,
                        eligible.getRight()
                );
    }

    public boolean requiresDateAdjustment(final SovReportFilter filter) {

        final LocalDate today = LocalDate.now();
        final WeekFields SUNDAY_START = WeekFields.of(DayOfWeek.SUNDAY, 4);
        final LocalDate lastCompleteWeek = today.with(SUNDAY_START.dayOfWeek(), 1L).minusWeeks(1L);
        final LocalDate start = LocalDate.parse(filter.getStartDate(), DATE_TIME_FORMATTER);
        final LocalDate end = LocalDate.parse(filter.getEndDate(), DATE_TIME_FORMATTER);

        switch (filter.getFrequency()) {
            case 2: //daily
                //check if any day between the provided start and end dates is overlapping with the last complete week
                return start.equals(lastCompleteWeek) || start.isAfter(lastCompleteWeek);
            case 3: //weekly
                //check if there's only 1 week in selection and that happens to be the last complete week
                return ChronoUnit.DAYS.between(start, end) == 6L && start.equals(lastCompleteWeek);
            case 4: //monthly
                //check if the month in selection is last month and this month has yet not completed the first 7 days
                return today.getDayOfMonth() <= 7 && start.equals(today.withDayOfMonth(1).minusMonths(1));
            default:
                throw new IllegalArgumentException();
        }
    }

    public String getAdjustedStartDate(final SovReportFilter filter) {

        final LocalDate today = LocalDate.now();
        final WeekFields SUNDAY_START = WeekFields.of(DayOfWeek.SUNDAY, 4);
        final LocalDate lastCompleteWeek = today.with(SUNDAY_START.dayOfWeek(), 1L).minusWeeks(1L);

        switch (filter.getFrequency()) {
            case 2: //daily
                //pick the last day of the week before the last complete week
                return lastCompleteWeek.minusDays(1L).format(DATE_TIME_FORMATTER);
            case 3: //weekly
                //pick the week before the last complete week
                return lastCompleteWeek.minusWeeks(1L).format(DATE_TIME_FORMATTER);
            case 4: //monthly
                //pick the month before the last complete month
                return today.withDayOfMonth(1).minusMonths(2).format(DATE_TIME_FORMATTER);
            default:
                throw new IllegalArgumentException();
        }
    }

    public List<SovDataModel> getDateAdjustedModels(final List<SovDataModel> dataModels,
                                                    final LocalDate originalStart) {

        //segregate the results between what was originally requested duration and whatever has been pulled
        //outside of that duration
        final var map = dataModels.stream().collect(Collectors.groupingBy(t ->
                LocalDate.parse(t.getDate(), DATE_TIME_FORMATTER).isBefore(originalStart)));

        //figure out if there is any model in the originally requested ones where SFR is null
        if(map.containsKey(false)) {

            final var originallyRequested = map.get(false);

            if(originallyRequested.stream().anyMatch(t -> t.getSfr() == null)) {

                //check if any data outside of the originally requested duration has been pulled. This will be used
                //to get the SFR from for the terms where SFR is null
                if(map.containsKey(true)) {

                    final var pulledForSfrOnly = map.get(true);

                    final var keywordSfrSet =
                            pulledForSfrOnly.stream()
                                    .filter(t -> t.getSfr() != null)
                                    .map(t -> Pair.of(t.getKeyword(), t.getSfr()))
                                    .distinct()
                                    .collect(Collectors.toMap(
                                        Pair::getLeft,
                                        Pair::getRight,
                                        (sfr1, sfr2) -> sfr1
                                    ));

                    originallyRequested.stream().filter(t -> t.getSfr() == null).forEach(model -> {
                        final Long sfr = keywordSfrSet.getOrDefault(model.getKeyword(), null);
                        if(sfr != null) {
                            model.setSfr(sfr);
                            model.setSearchIndex(Math.pow(model.getSfr(), model.getExponent()));
                            model.setMissingSfr(true);
                        }
                    });

                    //return all models where SFR is not null
                    return originallyRequested.stream().filter(t -> t.getSfr() != null)
                            .collect(Collectors.toList());

                } else {
                    //return all models where SFR is not null. The ones for which it is null can't be
                    //included in the results and will be filtered out here.
                    return originallyRequested.stream().filter(t -> t.getSfr() != null)
                            .collect(Collectors.toList());
                }

            } else {
                //all models have SFR already so nothing more to do. Just return the originally requested list
                return originallyRequested;
            }
        } else {
            //nothing has been retrieved for the originally requested duration so return empty list
            return new ArrayList<>();
        }
    }

    public List<SovDataModel> fillSfrGapsAndReturn(final List<SovDataModel> dataModels,
                                                   final SovReportFilter filter) {

        final LocalDate today = LocalDate.now();
        final WeekFields SUNDAY_START = WeekFields.of(DayOfWeek.SUNDAY, 4);
        final LocalDate lastCompleteWeek = today.with(SUNDAY_START.dayOfWeek(), 1L).minusWeeks(1L);

        Predicate<SovDataModel> predicate;
        Function<SovDataModel, Boolean> function;

        switch (filter.getFrequency()) {
            case 2:
            case 3:
                //for daily and weekly
                predicate = t -> t.getSfr() == null &&
                        LocalDate.parse(t.getDate(), DATE_TIME_FORMATTER).isBefore(lastCompleteWeek);

                function = t -> LocalDate.parse(t.getDate(), DATE_TIME_FORMATTER).isBefore(lastCompleteWeek);
                break;
            case 4:
                //for monthly
                predicate = t -> t.getSfr() == null && LocalDate.parse(t.getDate(), DATE_TIME_FORMATTER)
                        .isBefore(today.withDayOfMonth(1).minusMonths(1));

                function = t -> LocalDate.parse(t.getDate(), DATE_TIME_FORMATTER)
                        .isBefore(today.withDayOfMonth(1).minusMonths(1));
                break;
            default:
                throw new IllegalArgumentException();
        }

        dataModels.removeIf(predicate);

        final var lookup =
                dataModels.stream().collect(Collectors.groupingBy(function));

        if(lookup.containsKey(false)) {

            final var latestModels = lookup.get(false);
            if(latestModels.stream().anyMatch(t -> t.getSfr() == null)) {
                if(lookup.containsKey(true)) {
                    final var olderModels = lookup.get(true);
                    final var map =
                            olderModels.stream().collect(Collectors.groupingBy(SovDataModel::getKeyword));

                    latestModels.stream().filter(t -> t.getSfr() == null).forEach(model -> {
                        if(map.containsKey(model.getKeyword())) {
                            final var listing = map.get(model.getKeyword());

                            final Comparator<SovDataModel> byDate =
                                    Comparator.comparing(t -> LocalDate.parse(t.getDate(), DATE_TIME_FORMATTER));

                            listing.stream().max(byDate).ifPresent(m -> {
                                model.setSfr(m.getSfr());
                                model.setSearchIndex(Math.pow(model.getSfr(), model.getExponent()));
                                model.setMissingSfr(true);
                            });
                        }
                    });

                    return dataModels.stream().filter(t -> t.getSfr() != null).collect(Collectors.toList());
                } else {
                    return latestModels.stream().filter(t -> t.getSfr() != null).collect(Collectors.toList());
                }
            } else {
                return dataModels;
            }
        } else {
            return lookup.getOrDefault(true, new ArrayList<>());
        }
    }

    private List<SovDataModel> fetchWeightedSovDataModels(final SovReportFilter filter) {

        if(requiresDateAdjustment(filter)) {
            final LocalDate originalStart = LocalDate.parse(filter.getStartDate(), DATE_TIME_FORMATTER);
            //shift the start date to the adjusted start date so we pull additional data
            //where a non null SFR is probable
            filter.setStartDate(getAdjustedStartDate(filter));
            final var dataModels = getRepository().getWeightedBrandSovDataModels(filter);
            //set the start date back to the original date now for any subsequent usages
            filter.setStartDate(originalStart.format(DATE_TIME_FORMATTER));
            return getDateAdjustedModels(dataModels, originalStart);
        } else {
            final var dataModels = getRepository().getWeightedBrandSovDataModels(filter);
            return fillSfrGapsAndReturn(dataModels, filter);
        }
    }

    public Pair<List<SovDataModel>, List<SovTabularModel>> getFilteredWeightedSovModels
            (
                    final List<SovDataModel> sovDataModels,
                    final SovReportFilter filter
            ) {

        //remove any models that are based on keyword/placement combination not spanning
        //the provided date range entirely
        final var eligibleModels = getWeightedSovEligible(sovDataModels, filter);

        assignWeightsAndAdjustShare(eligibleModels);

        final Comparator<SovTabularModel> byDate =
                Comparator.comparing(x -> LocalDate.parse(x.getDate(), DATE_TIME_FORMATTER));

        final var tabularData = sovDataModels.stream()
                .map(SovTabularModel::create)
                .filter(t -> t.getWeight() != null)
                .distinct()
                .sorted(byDate.thenComparing(SovTabularModel::getSfr))
                .collect(Collectors.toList());

        //Weighted SOV is specific to the placement only. The concept here is to compute the
        //brand share of voice for a placement based on the selected keywords. The aggregation must
        //exclude the keyword itself since we want a rollup to the placement and not keyword + placement.
        //Setting the keyword as null ensures that the keyword has no contribution in subsequent invocations
        //to the class 'equals' method when grouping.
        eligibleModels.forEach(model -> model.setKeyword(null));

        return Pair.of(eligibleModels, tabularData);
    }

    private void assignWeightsAndAdjustShare(final List<SovDataModel> sovDataModels) {

        final var searchIndexSumTotalLookup = sovDataModels.stream()
                .map(t -> Triple.of(t.getKeyword(), t.getDate(), t.getSearchIndex()))
                .distinct()
                .collect(Collectors.groupingBy(Triple::getMiddle, Collectors.summingDouble(Triple::getRight)));

        sovDataModels.forEach(model -> {
            final var sumTotal = searchIndexSumTotalLookup.get(model.getDate());
            if (!sumTotal.equals(0.0)) {
                model.setWeight(model.getSearchIndex() / sumTotal);
                model.setSharePercentage(model.getSharePercentage() * model.getWeight());
            }
        });
    }

    public SovModel generateWeightedSovModel(final List<SovDataModel> sovDataModels, final SovReportFilter filter) {

        final SovModel brandSovModel = new SovModel();

        final Map<SovGroupingModel, List<Pair<String, Double>>> brandSovSharesMap =
                generateBrandShareLookup(sovDataModels, brandSovModel, filter.getFrequency());

        //A large chunk of the brands carry very little significance when subjected to weighted SOV calculation
        //and are filtered out as noise since they don't account for even 1% of the total share.
        //This leads to a situation where due to the removal these smaller brands, the total share percentage
        //doesn't add up to a 100.
        //We will just be attributing the missing share to a single node 'Other Brands' so it adds up to a 100.
        brandSovSharesMap.forEach((key, values) -> {
            final Double shareSum = values.stream().map(Pair::getRight).reduce(0.0, Double::sum);
            if (shareSum < 100.00) {
                final var toUpsert = values.stream()
                        .filter(t -> t.getLeft().equalsIgnoreCase("OTHER BRANDS"))
                        .findFirst()
                        .orElse(null);
                if (toUpsert != null) {
                    final int index = values.indexOf(toUpsert);
                    final var updatedPair =
                            Pair.of(toUpsert.getLeft(), toUpsert.getRight() + (100.00 - shareSum));
                    values.set(index, updatedPair);
                } else {
                    values.add(Pair.of("Other Brands", 100.00 - shareSum));
                }
            }
        });


        //a map with brand as key and groupName and color in object as value
        Map<String, BrandGroupingModel> brandGroupingModelMap = new HashMap<>();

        if(filter.isGrouped()) {
            brandGroupingModelMap = generateBrandGroupLookup(brandSovSharesMap, sovDataModels, filter.getBusinessUnitId());
        }

        int groupSize = 0;

        if(filter.isGrouped() && brandGroupingModelMap !=null && brandGroupingModelMap.size()>0) {
            for (Map.Entry<String, BrandGroupingModel> entry : brandGroupingModelMap.entrySet()) {
                if (entry!= null && entry.getValue()!=null && entry.getValue().getGroupName() != null)
                    groupSize++;
            }
        }

        //brandId map for getting color for brands, we need to provide brand id.

        Map<String, Long> brandIds  = getBrandIds(brandSovSharesMap, filter.getBusinessUnitId());

        final Map<String, String> brandToColorCodeLookup = new LinkedHashMap<>();
        //This is to make sure that we have a sorted list of Brands with their total weight descending.
        //We can the use this list to first assign the priority colors to top brands.
        //This ensures that the graph will have max space occupied with the colors we want.
        updateBrandSovBrandToColorLookup(brandSovSharesMap, brandToColorCodeLookup,brandGroupingModelMap,brandIds,groupSize, filter.getBusinessUnitId());

        populateBrandSovModel(brandSovSharesMap, filter.getFrequency(), brandToColorCodeLookup, brandSovModel, filter.isGrouped(), brandGroupingModelMap, brandIds);

        brandSovModel.sortByOrderOfQueriesAndPlacements(filter.getKeywords(), filter.getPlacement());

        setSfrAvailabilityFlags(brandSovModel, sovDataModels);

        if(filter.isGrouped() && brandGroupingModelMap != null && brandGroupingModelMap.size() > 0){
            groupingBrands(brandSovModel);
        }

        return brandSovModel;
    }

    private void setSfrAvailabilityFlags(final SovModel sovModel, final List<SovDataModel> sovDataModels) {
        //set the SFR availability array with flags corresponding to non null SFR for each date
        sovModel.setSfrAvailability(new ArrayList<>());

        final var lookup =
                sovDataModels.stream().collect(Collectors.groupingBy(SovDataModel::getDate));

        sovModel.getDateTime().forEach(date -> {
            final var dataModels = lookup.get(date);
            sovModel.getSfrAvailability().add(dataModels.stream().noneMatch(SovDataModel::getMissingSfr));
        });
    }

    private List<SovDataModel> getWeightedSovEligible(final List<SovDataModel> models,
                                                      final SovReportFilter filter) {

        final var frequencyLookup = models.stream()
                .map(t -> Triple.of(t.getKeyword(), t.getPlacement(), t.getDate()))
                .distinct()
                .collect(Collectors.groupingBy
                        (
                                t -> Pair.of(t.getLeft(), t.getMiddle()),
                                Collectors.counting()
                        ));

        final long intervalSpan = getIntervalSpan(filter);

        final List<SovDataModel> eligibleModels = new ArrayList<>();

        models.forEach(model -> {
            final var key = Pair.of(model.getKeyword(), model.getPlacement());
            if (frequencyLookup.get(key).equals(intervalSpan)) eligibleModels.add(model);
        });

        return eligibleModels;
    }

    private long getIntervalSpan(final SovReportFilter filter) {

        final LocalDate startDate = LocalDate.parse(filter.getStartDate(), DATE_TIME_FORMATTER);
        final LocalDate endDate = LocalDate.parse(filter.getEndDate(), DATE_TIME_FORMATTER);

        switch (filter.getFrequency()) {
            case 2:
                return ChronoUnit.DAYS.between(startDate, endDate) + 1;

            case 3:
                final WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);
                final var start = startDate.with(weekFields.dayOfWeek(), 1L);
                final var end = endDate.with(weekFields.dayOfWeek(), 7L);
                return ChronoUnit.WEEKS.between(start, end) + 1;

            case 4:
                return ChronoUnit.MONTHS.between(startDate.withDayOfMonth(1), endDate.withDayOfMonth(1)) + 1;

            default:
                //not applicable on hourly
                throw new IllegalArgumentException();
        }
    }

    public SovModel generateAsinSovModel(final List<SovDataModel> asinSovDataModels,
                                         final Map<String, String> brandToColorCodeLookup,
                                         final SovReportFilter asinSovFilter) {

        final SovModel asinSovModel = new SovModel();

        //Since the data-set can have multiple titles for an ASIN, we are just going to be cleaning the data
        //and apply the most commonly occurring title for the ASIN to make the titles distinct per ASIN.
        assignAsinTitles(asinSovDataModels);

        final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinSovRanksMap =
                getRanksLookup(asinSovDataModels, asinSovFilter.getFrequency());

        final Map<String, Set<Pair<String, String>>> brandToAsinsSet = asinSovDataModels.stream()
                .collect(Collectors.groupingBy(SovDataModel::getBrandName,
                        Collectors.mapping(x -> Pair.of(x.getAsin(), x.getAsinTitle()), Collectors.toSet())));

        //This is to make sure that we have a sorted list of Brands with their total weight descending.
        //We can the use this list to first assign the priority colors to top brands.
        //This ensures that the graph will have max space occupied with the colors we want.
        updateAsinSovBrandToColorLookup(asinSovDataModels, brandToColorCodeLookup);

        populateAsinSovModel(asinSovRanksMap, brandToAsinsSet, asinSovFilter.getFrequency(),
                brandToColorCodeLookup, asinSovModel);

        asinSovModel.setTimeZone(asinSovDataModels.stream().findFirst()
                .map(SovDataModel::getTimeZone).orElse(null));

        asinSovModel.sortByOrderOfQueriesAndPlacements(asinSovFilter.getKeywords(), asinSovFilter.getPlacement());

        return asinSovModel;
    }

    public SovModelAsinShare generateAsinSovModelWithAsinShare(final List<SovDataModel> asinSovDataModels,
                                         final Map<String, String> brandToColorCodeLookup,
                                         final SovReportFilter asinSovFilter) {

        final SovModelAsinShare asinSovModel = new SovModelAsinShare();

        //Since the data-set can have multiple titles for an ASIN, we are just going to be cleaning the data
        //and apply the most commonly occurring title for the ASIN to make the titles distinct per ASIN.
        assignAsinTitles(asinSovDataModels);

        final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Double>>>> asinSovShareMap =
                getAsinShareLookup(asinSovDataModels, asinSovFilter.getFrequency());

        final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinCountMap =
                getAsinCountLookup(asinSovDataModels, asinSovFilter.getFrequency());

        final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> keywordCountMap =
                getKeywordCountLookup(asinSovDataModels, asinSovFilter.getFrequency());

        final Map<String, Set<Pair<String, String>>> brandToAsinsSet = asinSovDataModels.stream()
                .collect(Collectors.groupingBy(SovDataModel::getAsin,
                        Collectors.mapping(x -> Pair.of(x.getAsin(), x.getAsinTitle()), Collectors.toSet())));

        //This is to make sure that we have a sorted list of Brands with their total weight descending.
        //We can the use this list to first assign the priority colors to top brands.
        //This ensures that the graph will have max space occupied with the colors we want.
 //       updateAsinSovShareToColorLookup(asinSovDataModels, brandToColorCodeLookup);

        populateAsinSovModelWithAsinShare(asinSovShareMap, asinCountMap, keywordCountMap, brandToAsinsSet, asinSovFilter.getFrequency(),
                asinSovModel);

        asinSovModel.setTimeZone(asinSovDataModels.stream().findFirst()
                .map(SovDataModel::getTimeZone).orElse(null));

        asinSovModel.sortByOrderOfQueriesAndPlacements(asinSovFilter.getKeywords(), asinSovFilter.getPlacement());

        return asinSovModel;
    }

    private Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> getRanksLookup
            (
                    final List<SovDataModel> asinSovDataModels,
                    final int frequency
            ) {

        return asinSovDataModels.stream()
                .collect(Collectors.groupingBy(x -> {
                            //if the frequency is not hourly, the grouping key doesn't need to account for the hour
                            if (frequency != 1) {
                                return new SovGroupingModel(x.getDate(), null, x.getKeyword(), x.getPlacement());
                            } else {
                                return new SovGroupingModel(x.getDate(), x.getHour(), x.getKeyword(), x.getPlacement());
                            }
                        },
                        Collectors.groupingBy(SovDataModel::getBrandName, LinkedHashMap::new,
                                Collectors.mapping(x ->
                                        Triple.of(x.getAsin(), x.getAsinTitle(), x.getRank()), Collectors.toSet()))));
    }

    private Map<SovGroupingModel, Map<String, Set<Triple<String, String, Double>>>> getAsinShareLookup
            (
                    final List<SovDataModel> asinSovDataModels,
                    final int frequency
            ) {

        return asinSovDataModels.stream()
                .collect(Collectors.groupingBy(x -> {
                            //if the frequency is not hourly, the grouping key doesn't need to account for the hour
                            if (frequency != 1) {
                                return new SovGroupingModel(x.getDate(), null, x.getKeyword(), x.getPlacement());
                            } else {
                                return new SovGroupingModel(x.getDate(), x.getHour(), x.getKeyword(), x.getPlacement());
                            }
                        },
                        Collectors.groupingBy(SovDataModel::getAsin, LinkedHashMap::new,
                                Collectors.mapping(x ->
                                        Triple.of(x.getAsin(), x.getAsinTitle(), x.getAsinShare()), Collectors.toSet()))));
    }

    private Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> getKeywordCountLookup
            (
                    final List<SovDataModel> asinSovDataModels,
                    final int frequency
            ) {

        return asinSovDataModels.stream()
                .collect(Collectors.groupingBy(x -> {
                            //if the frequency is not hourly, the grouping key doesn't need to account for the hour
                            if (frequency != 1) {
                                return new SovGroupingModel(x.getDate(), null, x.getKeyword(), x.getPlacement());
                            } else {
                                return new SovGroupingModel(x.getDate(), x.getHour(), x.getKeyword(), x.getPlacement());
                            }
                        },
                        Collectors.groupingBy(SovDataModel::getAsin, LinkedHashMap::new,
                                Collectors.mapping(x ->
                                        Triple.of(x.getAsin(), x.getAsinTitle(), x.getKeywordCount()), Collectors.toSet()))));
    }

    private Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> getAsinCountLookup
            (
                    final List<SovDataModel> asinSovDataModels,
                    final int frequency
            ) {

        return asinSovDataModels.stream()
                .collect(Collectors.groupingBy(x -> {
                            //if the frequency is not hourly, the grouping key doesn't need to account for the hour
                            if (frequency != 1) {
                                return new SovGroupingModel(x.getDate(), null, x.getKeyword(), x.getPlacement());
                            } else {
                                return new SovGroupingModel(x.getDate(), x.getHour(), x.getKeyword(), x.getPlacement());
                            }
                        },
                        Collectors.groupingBy(SovDataModel::getAsin
                                , LinkedHashMap::new,
                                Collectors.mapping(x ->
                                        Triple.of(x.getAsin(), x.getAsinTitle(), x.getAsinCount()), Collectors.toSet()))));
    }


    private void assignAsinTitles(final List<SovDataModel> asinSovDataModels) {

        final Map<String, String> asinTitleMap = new HashMap<>();

        asinSovDataModels.stream()
                .collect(Collectors.groupingBy
                        (
                                SovDataModel::getAsin,
                                Collectors.groupingBy(SovDataModel::getAsinTitle, Collectors.counting())
                        ))
                .forEach((key, values) ->
                        values.entrySet().stream()
                                .max(Map.Entry.comparingByValue())
                                .ifPresent(x -> asinTitleMap.put(key, x.getKey())));

        asinSovDataModels.forEach(sovDataModel -> sovDataModel.
                setAsinTitle(asinTitleMap.getOrDefault(sovDataModel.getAsin(), null)));
    }

    private void populateAsinSovModel(
            final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinSovRanksMap,
            final Map<String, Set<Pair<String, String>>> brandToAsinsSet,
            final int frequency,
            final Map<String, String> brandToColorCodeLookup,
            final SovModel sovModel) {

        asinSovRanksMap.forEach((key, value) ->
                sovModel.getSovData().add(SovQueryPlacementModel.buildForAsinSov(key.getKeyword(), key.getPlacement())));

        if (frequency != 1) {
            processAsinSovNonHourly(asinSovRanksMap, brandToAsinsSet, brandToColorCodeLookup, sovModel);
        } else {
            processAsinSovHourly(asinSovRanksMap, brandToAsinsSet, brandToColorCodeLookup, sovModel);
        }

        sovModel.removeDuplicateNodes();
    }

    private void populateAsinSovModelWithAsinShare(
            final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Double>>>> asinSovShareMap,
            final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinCountMap,
            final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> keywordCountMap,
            final Map<String, Set<Pair<String, String>>> brandToAsinsSet,
            final int frequency,
            final SovModelAsinShare sovModel) {

        asinSovShareMap.forEach((key, value) ->
                sovModel.getSovData().add(AsinSovQueryPlacementModel.buildForAsinSov(key.getKeyword(), key.getPlacement())));

        if (frequency != 1) {
            processAsinSovNonHourlyForAsinShare(asinSovShareMap, asinCountMap, keywordCountMap,brandToAsinsSet, sovModel);
        } else {
            processAsinSovHourlyForAsinShare(asinSovShareMap, asinCountMap, keywordCountMap,brandToAsinsSet, sovModel);
        }

        sovModel.removeDuplicateNodes();
    }

    private void processAsinSovNonHourly
            (
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinSovRanksMap,
                    final Map<String, Set<Pair<String, String>>> brandToAsinsSet,
                    final Map<String, String> brandToColorCodeLookup,
                    final SovModel sovModel
            ) {

        final List<String> sortedDates = asinSovRanksMap.keySet().stream()
                .map(SovGroupingModel::getDate)
                .distinct()
                .sorted(Comparator.comparing(x -> LocalDate.parse(x, DATE_TIME_FORMATTER)))
                .collect(Collectors.toList());

        sortedDates.forEach(date -> sovModel.getSovData().forEach(sovQueryPlacementModel -> {

            final Map<String, Set<Triple<String, String, Long>>> brandAsinDataMap =
                    asinSovRanksMap.getOrDefault(
                            new SovGroupingModel
                                    (
                                            date,
                                            null,
                                            sovQueryPlacementModel.getSearchQuery(),
                                            sovQueryPlacementModel.getPlacement()
                                    ), new HashMap<>());

            //For each brand, if that brand is present for this key, add nodes for its ASINS.
            brandToAsinsSet.forEach((brand, asins) -> {

                final Map<Pair<String, String>, Long> hashedAsinRank =
                        brandAsinDataMap.getOrDefault(brand, new HashSet<>()).stream()
                                .collect(Collectors.toMap(x -> Pair.of(x.getLeft(), x.getMiddle()), Triple::getRight));

                asins.forEach(pair ->
                        sovQueryPlacementModel.addNodeForAsinSov(
                                brand,
                                brandToColorCodeLookup.get(brand),
                                pair.getLeft(),
                                pair.getRight(),
                                hashedAsinRank.getOrDefault(pair, null)));
            });
        }));

        sovModel.getDateTime().addAll(sortedDates);
    }

    private void processAsinSovNonHourlyForAsinShare
            (
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Double>>>> asinSovShareMap,
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinCountMap,
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> keywordCountMap,
                    final Map<String, Set<Pair<String, String>>> brandToAsinsSet,
                    final SovModelAsinShare sovModel
            ) {

        final List<String> sortedDates = asinSovShareMap.keySet().stream()
                .map(SovGroupingModel::getDate)
                .distinct()
                .sorted(Comparator.comparing(x -> LocalDate.parse(x, DATE_TIME_FORMATTER)))
                .collect(Collectors.toList());

        sortedDates.forEach(date -> sovModel.getSovData().forEach(asinSovQueryPlacementModel -> {

            final Map<String, Set<Triple<String, String, Double>>> brandAsinDataMap =
                    asinSovShareMap.getOrDefault(
                            new SovGroupingModel
                                    (
                                            date,
                                            null,
                                            asinSovQueryPlacementModel.getSearchQuery(),
                                            asinSovQueryPlacementModel.getPlacement()
                                    ), new HashMap<>());


            final Map<String, Set<Triple<String, String, Long>>> brandAsinCountDataMap =
                    asinCountMap.getOrDefault(new SovGroupingModel(
                            date,
                            null,
                            asinSovQueryPlacementModel.getSearchQuery(),
                            asinSovQueryPlacementModel.getPlacement()), new HashMap<>());

            final Map<String, Set<Triple<String, String, Long>>> brandKeywordCountDataMap =
                    keywordCountMap.getOrDefault(new SovGroupingModel(
                            date,
                            null,
                            asinSovQueryPlacementModel.getSearchQuery(),
                            asinSovQueryPlacementModel.getPlacement()), new HashMap<>());

            //For each brand, if that brand is present for this key, add nodes for its ASINS.
            brandToAsinsSet.forEach((brand, asins) -> {

                final Map<Pair<String, String>, Double> hashedAsinRank =
                        brandAsinDataMap.getOrDefault(brand, new HashSet<>()).stream()
                                .collect(Collectors.toMap(x -> Pair.of(x.getLeft(), x.getMiddle()), Triple::getRight));

                final Map<Pair<String, String>, Long> hashedAsinCount =
                        brandAsinCountDataMap.getOrDefault(brand, new HashSet<>()).stream()
                                .collect(Collectors.toMap(x -> Pair.of(x.getLeft(), x.getMiddle()), Triple::getRight));

                final Map<Pair<String, String>, Long> hashedKeywordCount =
                        brandKeywordCountDataMap.getOrDefault(brand, new HashSet<>()).stream()
                                .collect(Collectors.toMap(x -> Pair.of(x.getLeft(), x.getMiddle()), Triple::getRight));

                asins.forEach(pair ->
                        asinSovQueryPlacementModel.addNodeForAsinSov(
                                pair.getLeft(),
                                hashedAsinRank.getOrDefault(pair, null),
                                hashedAsinCount.getOrDefault(pair, null),
                                hashedKeywordCount.getOrDefault(pair, null)
                        ));
            });
        }));

        sovModel.getDateTime().addAll(sortedDates);
    }

    private void processAsinSovHourly
            (
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinSovRanksMap,
                    final Map<String, Set<Pair<String, String>>> brandToAsinsSet,
                    final Map<String, String> brandToColorCodeLookup,
                    final SovModel sovModel
            ) {

        final Map<String, List<Integer>> dateHours = getAsinSovDateHoursLookup(asinSovRanksMap);

        dateHours.forEach((date, hours) -> sovModel.getSovData().forEach(sovQueryPlacementModel ->
                hours.forEach(hour -> {

                    final Map<String, Set<Triple<String, String, Long>>> brandAsinDataMap =
                            asinSovRanksMap.getOrDefault(new SovGroupingModel(
                                    date,
                                    hour,
                                    sovQueryPlacementModel.getSearchQuery(),
                                    sovQueryPlacementModel.getPlacement()), new HashMap<>());

                    //For each brand, if that brand is present for this key, add nodes for its ASINS.
                    brandToAsinsSet.forEach((brand, asins) -> {

                        final Map<Pair<String, String>, Long> hashedAsinRank =
                                brandAsinDataMap.getOrDefault(brand, new HashSet<>()).stream()
                                        .collect(Collectors.toMap(x -> Pair.of(x.getLeft(), x.getMiddle()), Triple::getRight));

                        asins.forEach(pair ->
                                sovQueryPlacementModel.addNodeForAsinSov(
                                        brand,
                                        brandToColorCodeLookup.get(brand),
                                        pair.getLeft(),
                                        pair.getRight(),
                                        hashedAsinRank.getOrDefault(pair, null)));

                    });
                })));

        //Generate the date and hour in a formatted state and insert in the sovModel
        dateHours.forEach((date, hours) -> hours.forEach(hour ->
                sovModel.getDateTime().add(String.format("%s %d:00", date, hour))));
    }

    private void processAsinSovHourlyForAsinShare
            (
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Double>>>> asinSovShareMap,
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinCountMap,
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> keywordCountMap,
                    final Map<String, Set<Pair<String, String>>> brandToAsinsSet,
                    final SovModelAsinShare sovModel
            ) {

        final Map<String, List<Integer>> dateHours = getAsinSovShareDateHoursLookup(asinSovShareMap);

        dateHours.forEach((date, hours) -> sovModel.getSovData().forEach(asinSovQueryPlacementModel ->
                hours.forEach(hour -> {

                    final Map<String, Set<Triple<String, String, Double>>> brandAsinDataMap =
                            asinSovShareMap.getOrDefault(new SovGroupingModel(
                                    date,
                                    hour,
                                    asinSovQueryPlacementModel.getSearchQuery(),
                                    asinSovQueryPlacementModel.getPlacement()), new HashMap<>());

                    final Map<String, Set<Triple<String, String, Long>>> brandAsinCountDataMap =
                            asinCountMap.getOrDefault(new SovGroupingModel(
                                    date,
                                    hour,
                                    asinSovQueryPlacementModel.getSearchQuery(),
                                    asinSovQueryPlacementModel.getPlacement()), new HashMap<>());

                    final Map<String, Set<Triple<String, String, Long>>> brandKeywordCountMapDataMap =
                            keywordCountMap.getOrDefault(new SovGroupingModel(
                                    date,
                                    hour,
                                    asinSovQueryPlacementModel.getSearchQuery(),
                                    asinSovQueryPlacementModel.getPlacement()), new HashMap<>());

                    //For each brand, if that brand is present for this key, add nodes for its ASINS.
                    brandToAsinsSet.forEach((brand, asins) -> {

                        final Map<Pair<String, String>, Double> hashedAsinShare =
                                brandAsinDataMap.getOrDefault(brand, new HashSet<>()).stream()
                                        .collect(Collectors.toMap(x -> Pair.of(x.getLeft(), x.getMiddle()), Triple::getRight));

                        final Map<Pair<String, String>, Long> hashedAsinCount =
                                brandAsinCountDataMap.getOrDefault(brand, new HashSet<>()).stream()
                                        .collect(Collectors.toMap(x -> Pair.of(x.getLeft(), x.getMiddle()), Triple::getRight));

                        final Map<Pair<String, String>, Long> hashedKeywordCount =
                                brandKeywordCountMapDataMap.getOrDefault(brand, new HashSet<>()).stream()
                                        .collect(Collectors.toMap(x -> Pair.of(x.getLeft(), x.getMiddle()), Triple::getRight));

                        asins.forEach(pair ->
                                asinSovQueryPlacementModel.addNodeForAsinSov(
                                        pair.getLeft(),
                                        hashedAsinShare.getOrDefault(pair, null),
                                        hashedAsinCount.getOrDefault(pair, null),
                                        hashedKeywordCount.getOrDefault(pair, null)
                                ));

                    });
                })));

        //Generate the date and hour in a formatted state and insert in the sovModel
        dateHours.forEach((date, hours) -> hours.forEach(hour ->
                sovModel.getDateTime().add(String.format("%s %d:00", date, hour))));
    }

    /**
     * Returns a map comprising for a date String formatted as per the pattern defined for {@code DATE_TIME_FORMATTER}.
     * The resultant lookup map will be based on the date and hours for every entry key provided within the
     * {@code asinSovRanksMap} param.
     * <p>
     * Older date values to be inserted first where each entry value for the corresponding date String is essentially
     * a sorted distinct list of Integers where each list item represents an hour value.
     *
     * @param asinSovRanksMap the lookup where each key holds date and hour information
     */
    private Map<String, List<Integer>> getAsinSovDateHoursLookup
    (
            final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Long>>>> asinSovRanksMap
    ) {

        final Map<String, List<Integer>> dateHours = new LinkedHashMap<>();

        //Put all the dates and subsequent hours against those dates in sorted order in the map
        asinSovRanksMap.keySet().stream()
                .map(x -> Pair.of(x.getDate(), x.getHour()))
                .distinct()
                .sorted(Comparator.comparing(x -> LocalDate.parse(x.getLeft(), DATE_TIME_FORMATTER)))
                .collect(Collectors.groupingBy(
                        Pair::getKey,
                        LinkedHashMap::new,
                        Collectors.mapping(Pair::getValue, Collectors.toList())))
                .forEach((date, hours) ->
                        dateHours.put(date, hours.stream().sorted().collect(Collectors.toList())));

        return dateHours;
    }

    private Map<String, List<Integer>> getAsinSovShareDateHoursLookup
            (
                    final Map<SovGroupingModel, Map<String, Set<Triple<String, String, Double>>>> asinSovShareMap
            ) {

        final Map<String, List<Integer>> dateHours = new LinkedHashMap<>();

        //Put all the dates and subsequent hours against those dates in sorted order in the map
        asinSovShareMap.keySet().stream()
                .map(x -> Pair.of(x.getDate(), x.getHour()))
                .distinct()
                .sorted(Comparator.comparing(x -> LocalDate.parse(x.getLeft(), DATE_TIME_FORMATTER)))
                .collect(Collectors.groupingBy(
                        Pair::getKey,
                        LinkedHashMap::new,
                        Collectors.mapping(Pair::getValue, Collectors.toList())))
                .forEach((date, hours) ->
                        dateHours.put(date, hours.stream().sorted().collect(Collectors.toList())));

        return dateHours;
    }

    /**
     * Returns processed {@code SovModel} for Brand SOV based on provided {@code SovReportFilter}.
     * Uses the provided brand to color code lookup map to assign colors to brand.
     *
     * @param brandToColorCodeLookup lookup comprising of the brand name and corresponding color code
     * @param brandSovFilter         the {@code SovReportFilter} to pull the data against
     */
    public SovModel generateBrandSovModel(final Map<String, String> brandToColorCodeLookup,
                                          final SovReportFilter brandSovFilter,
                                          final List<SovDataModel> brandSovDataModels) {

        final SovModel brandSovModel = new SovModel();


        final Map<SovGroupingModel, List<Pair<String, Double>>> brandSovSharesMap =
                generateBrandShareLookup(brandSovDataModels, brandSovModel, brandSovFilter.getFrequency());

        Map<String, BrandGroupingModel> brandGroupingModelMap = new HashMap<>();
        //a map with brand as key and groupName and color in object as value
        if(brandSovFilter.isGrouped()) {
            brandGroupingModelMap = generateBrandGroupLookup(brandSovSharesMap, brandSovDataModels, brandSovFilter.getBusinessUnitId());
        }
        int groupSize = 0;

        if(brandSovFilter.isGrouped() && brandGroupingModelMap !=null && brandGroupingModelMap.size()>0) {

            for (Map.Entry<String, BrandGroupingModel> entry : brandGroupingModelMap.entrySet()) {
                if (entry!= null && entry.getValue()!=null && entry.getValue().getGroupName() != null)
                    groupSize++;
            }
        }

        //brandId map for getting color for brands, we need to provide brand id.

        Map<String, Long> brandIds  = getBrandIds(brandSovSharesMap, brandSovFilter.getBusinessUnitId());

        //This is to make sure that we have a sorted list of Brands with their total weight descending.
        //We can the use this list to first assign the priority colors to top brands.
        //This ensures that the graph will have max space occupied with the colors we want.
        updateBrandSovBrandToColorLookup(brandSovSharesMap, brandToColorCodeLookup, brandGroupingModelMap,brandIds,groupSize,brandSovFilter.getBusinessUnitId());

        populateBrandSovModel(brandSovSharesMap, brandSovFilter.getFrequency(), brandToColorCodeLookup,brandSovModel,brandSovFilter.isGrouped(),brandGroupingModelMap, brandIds);

        brandSovModel.setTimeZone(brandSovDataModels.stream().findFirst().map(SovDataModel::getTimeZone).
                orElse(null));

        brandSovModel.sortByOrderOfQueriesAndPlacements(brandSovFilter.getKeywords(), brandSovFilter.getPlacement());

        if(brandSovFilter.isGrouped() && brandGroupingModelMap != null && brandGroupingModelMap.size() > 0){
            groupingBrands(brandSovModel);
        }

        return brandSovModel;
    }


    /**
     * groups brands.
     *
     *
     */
    private void groupingBrands(SovModel brandSovModel){
        Map<String, List<SovBrandAsinModel>> groupBrandLookup;
        Map<String, List<Double>> groupShareLookup;
        for(SovQueryPlacementModel placementModel : brandSovModel.getSovData()){
            groupBrandLookup = new HashMap<>();
            groupShareLookup = new HashMap<>();
            for(int i=0; i<placementModel.getBrandSovData().size();i++){
                if(groupBrandLookup.containsKey(placementModel.getBrandSovData().get(i).getGroupName()) || (placementModel.getBrandSovData().get(i).getGroupName() == null && groupBrandLookup.containsKey(""))) {
                    List<SovBrandAsinModel> presentBrandsList = new ArrayList<>();
                    if (placementModel.getBrandSovData().get(i).getGroupName() != null)
                        presentBrandsList = groupBrandLookup.get(placementModel.getBrandSovData().get(i).getGroupName());
                    else
                        presentBrandsList = groupBrandLookup.get("");
                    presentBrandsList.add(placementModel.getBrandSovData().get(i));
                    if (placementModel.getBrandSovData().get(i).getGroupName() != null){
                        groupBrandLookup.put(
                                placementModel.getBrandSovData().get(i).getGroupName(),
                                presentBrandsList
                        );
                    }
                    else{
                        groupBrandLookup.put(
                                "",
                                presentBrandsList
                        );
                    }
                    List<Double> brandShares = new ArrayList<>();
                    brandShares = groupShareLookup.get(placementModel.getBrandSovData().get(i).getGroupName());
                    for(int j =0;j<brandShares.size();j++){
                        if(brandShares.get(j)==null && placementModel.getBrandSovData().get(i).getSharePercentages().get(j)!=null){
                            Double sumShare = placementModel.getBrandSovData().get(i).getSharePercentages().get(j);
                            brandShares.set(j, sumShare);
                        }
                        else if(brandShares.get(j)!=null && placementModel.getBrandSovData().get(i).getSharePercentages().get(j)!=null){
                            Double sumShare = brandShares.get(j)+ placementModel.getBrandSovData().get(i).getSharePercentages().get(j);
                            brandShares.set(j, sumShare);
                        }
                    }
                    groupShareLookup.put(
                            placementModel.getBrandSovData().get(i).getGroupName(),
                            brandShares
                    );
                }
                else{
                    List<SovBrandAsinModel> brandsList = new ArrayList<>();

                    brandsList.add(placementModel.getBrandSovData().get(i));
                    if(placementModel.getBrandSovData().get(i).getGroupName() == null) {
                        groupBrandLookup.put(
                                "",
                                brandsList
                        );
                    }
                    else{
                        groupBrandLookup.put(
                                placementModel.getBrandSovData().get(i).getGroupName(),
                                brandsList
                        );
                    }
                    List<Double> shares = new ArrayList<>();
                    for(int s =0;s<placementModel.getBrandSovData().get(i).getSharePercentages().size();s++){
                        shares.add(placementModel.getBrandSovData().get(i).getSharePercentages().get(s));

                    }
                    groupShareLookup.put(
                            placementModel.getBrandSovData().get(i).getGroupName(),
                            shares
                    );
                }
            }
            List <GroupedBrandModel> groups = new ArrayList<>();
            for (Map.Entry<String, List<SovBrandAsinModel>> entry : groupBrandLookup.entrySet()) {
                GroupedBrandModel groupedBrand = new GroupedBrandModel();
                groupedBrand.setName(entry.getKey());
                groupedBrand.setColor(entry.getValue().get(0).getGroupColor());
                groupedBrand.setGroupId(entry.getValue().get(0).getGroupId());
                groupedBrand.setBrandId(entry.getValue().get(0).getBrandId());
                groupedBrand.setBrandSovData(entry.getValue());
                groups.add(groupedBrand);
            }
            int b =0;
            for (Map.Entry<String, List<Double>> entry : groupShareLookup.entrySet()) {
                groups.get(b).setGroupSharePercentage(entry.getValue());
                b++;
            }
            Comparator<GroupedBrandModel> comparator = new Comparator<GroupedBrandModel>() {
                @Override
                public int compare(GroupedBrandModel left, GroupedBrandModel right) {
                    return right.getName().compareTo(left.getName());
                }
            };
            Collections.sort(groups, comparator);
            placementModel.setGroupedBrands(groups);
            placementModel.setBrandSovData(null);
        }
    }

    /**
     *
     */
    private Map<String, BrandGroupingModel>  generateBrandGroupLookup(final Map<SovGroupingModel, List<Pair<String, Double>>> brandsShareMap, final List<SovDataModel> brandSovDataModels, int bu){
        Map<String, BrandGroupingModel> brandGroupMap = new HashMap<>();

        List<String> brands = new ArrayList<>();

        brandsShareMap.values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(Pair::getKey, Collectors.summingDouble(Pair::getValue)))
                .entrySet()
                .stream()
                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                .forEach(entry -> brands.add(entry.getKey()));

        brandGroupMap = searchQueryBrandGroupRepository.getGroupedBrands(bu, brands);

        return brandGroupMap;
    }

    public Map<String, Long> getBrandIds(final Map<SovGroupingModel, List<Pair<String, Double>>> brandsShareMap, int bu){
        Map<String, Long> brandIdMap = new HashMap<>();
        List<String> brands = new ArrayList<>();

        brandsShareMap.values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(Pair::getKey, Collectors.summingDouble(Pair::getValue)))
                .entrySet()
                .stream()
                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                .forEach(entry -> brands.add(entry.getKey()));

        brandIdMap = sovBrandCountryRepository.getBrandIds(bu,brands);

        return brandIdMap;
    }

    /**
     * Returns a lookup with {@code SovGroupingModel} as the key and {@code List<Pair<String, Double>>} as the
     * value where each list item corresponds to the brand and the share value against it.
     * <p>
     * Any brand that does not constitute at least 1 percent of the total share will be discarded.
     * <p>
     * Also populates the provided {@code SovModel} param based on the contents of {@code List<SovDataModel>} param.
     *
     * @param brandSovDataModels list of {@code SovDataModel} to generate the lookup for
     * @param brandSovModel      the {@code SovModel} to populate
     * @param frequency          integer value representing the HOURLY (1) / DAILY (2) / WEEKLY (3) / MONTHLY (4) frequency
     */
    private Map<SovGroupingModel, List<Pair<String, Double>>> generateBrandShareLookup
    (
            final List<SovDataModel> brandSovDataModels,
            final SovModel brandSovModel,
            final int frequency
    ) {
        final Map<SovGroupingModel, List<Pair<String, Double>>> brandSovSharesMap = new HashMap<>();

        brandSovDataModels.stream()
                .collect(Collectors.groupingBy(x -> {
                    //if the frequency is not hourly, the grouping key doesn't need to account for the hour
                    if (frequency != 1) {
                        return new SovGroupingModel(x.getDate(), null, x.getKeyword(), x.getPlacement());
                    } else {
                        return new SovGroupingModel(x.getDate(), x.getHour(), x.getKeyword(), x.getPlacement());
                    }
                }, LinkedHashMap::new, Collectors.toList())).forEach((key, values) -> {

            final Double sumTotal = values.stream().map(SovDataModel::getSharePercentage)
                    .reduce(0.0, Double::sum);

            if (!sumTotal.equals(0.0)) {
                //We will only be entertaining the brands that are at least 1% of the total share percentage sum
                final List<Pair<String, Double>> brandShares = values.stream()
                        .collect(Collectors.groupingBy
                                (
                                        SovDataModel::getBrandName,
                                        Collectors.summingDouble(SovDataModel::getSharePercentage)
                                ))
                        .entrySet()
                        .stream()
                        .filter(x -> (Math.round((x.getValue() / sumTotal * 100) * 1.0) / 1.0) >= 1.0).
                                map(x -> {
                                    var percentage = Math.round((x.getValue() / sumTotal * 100) * 1.0) / 1.0;
                                    return Pair.of(x.getKey(), percentage);
                                }).collect(Collectors.toList());

                brandSovSharesMap.put(key, brandShares);

                brandSovModel.getSovData()
                        .add(SovQueryPlacementModel.buildForBrandSov(key.getKeyword(), key.getPlacement()));
            }
        });

        return brandSovSharesMap;
    }

    /**
     * Populates the provided {@code SovModel} with calculated results after processing.
     *
     * @param groupBrandSharesMap    lookup comprising of {@code SovGroupingModel} as the key and
     *                               {@code List<Pair<String, Double>>} as the value where each list item consists of
     *                               the brand name and corresponding share percentage for that group
     * @param frequency              integer value representing the HOURLY (1) / DAILY (2) / WEEKLY (3) / MONTHLY (4) frequency
     * @param brandToColorCodeLookup lookup comprising of the brand name and corresponding color code
     * @param sovModel               the model to attach computed results to
     */
    private void populateBrandSovModel(final Map<SovGroupingModel, List<Pair<String, Double>>> groupBrandSharesMap,
                                       final int frequency,
                                       final Map<String, String> brandToColorCodeLookup,
                                       final SovModel sovModel, final boolean isGrouped,
                                       final Map<String, BrandGroupingModel> brandGroupingMap,
                                       final Map<String, Long> brandIdMap
    ) {

        final List<String> eligibleBrands = groupBrandSharesMap.values().stream().flatMap(x ->
                x.stream().map(Pair::getKey)).distinct().collect(Collectors.toList());

        //Case when Interval is NOT HOURLY
        if(frequency != 1) {
            processBrandSovNonHourly(groupBrandSharesMap, eligibleBrands, brandToColorCodeLookup, sovModel, isGrouped, brandGroupingMap, brandIdMap);
        } else {
            processBrandSovHourly(groupBrandSharesMap, eligibleBrands, brandToColorCodeLookup, sovModel, isGrouped, brandGroupingMap, brandIdMap);
        }

        sovModel.removeDuplicateNodes();
    }

    /**
     * Assigns share percentages to every brand for date and hour and updates provided {@code sovModel} param with
     * these details. This method does not take hour of day into account.
     *
     * @param groupBrandSharesMap    lookup comprising of {@code SovGroupingModel} as the key and
     *                               {@code List<Pair<String, Double>>} as the value where each list item consists of
     *                               the brand name and corresponding share percentage for that group
     * @param eligibleBrands         list of all the brands
     * @param brandToColorCodeLookup lookup comprising of the brand name and corresponding color code
     * @param sovModel               the model to attach computed results to
     */
    private void processBrandSovNonHourly(final Map<SovGroupingModel, List<Pair<String, Double>>> groupBrandSharesMap,
                                          final List<String> eligibleBrands,
                                          final Map<String, String> brandToColorCodeLookup,
                                          final SovModel sovModel, final boolean isGrouped,
                                          final Map<String, BrandGroupingModel> brandGroupingMap,
                                          final Map<String, Long> brandIdMap
    ) {

        final List<String> dateSeries = groupBrandSharesMap.keySet().stream()
                .map(SovGroupingModel::getDate)
                .distinct()
                .sorted(Comparator.comparing(x -> LocalDate.parse(x, DATE_TIME_FORMATTER)))
                .collect(Collectors.toList());

        dateSeries.forEach(date -> sovModel.getSovData().forEach(sovQueryPlacementModel -> {

            final List<Pair<String, Double>> brandSharePercentages =
                    groupBrandSharesMap.getOrDefault(new SovGroupingModel
                            (
                                    date,
                                    null,
                                    sovQueryPlacementModel.getSearchQuery(),
                                    sovQueryPlacementModel.getPlacement()
                            ), new ArrayList<>());

            final Map<String, Double> hashedBrandShares = new HashMap<>();

            brandSharePercentages.forEach(brandShare ->
                    hashedBrandShares.put(brandShare.getKey(), brandShare.getValue()));
            if(isGrouped && brandGroupingMap!=null && brandGroupingMap.size()>0){
                eligibleBrands.forEach(brand ->
                        {
                            if(brandGroupingMap.get(brand)!=null) {
                                sovQueryPlacementModel.addNodeForBrandSov
                                        (
                                                brand,
                                                brandToColorCodeLookup.get(brand),
                                                hashedBrandShares.getOrDefault(brand, null),
                                                brandGroupingMap.get(brand).getGroupName(),
                                                brandGroupingMap.get(brand).getGroupColor(),
                                                brandGroupingMap.get(brand).getGroupId(),
                                                brandIdMap.get(brand)
                                        );
                            }
                            else{
                                sovQueryPlacementModel.addNodeForBrandSov
                                        (
                                                brand,
                                                brandToColorCodeLookup.get(brand),
                                                hashedBrandShares.getOrDefault(brand, null),
                                                null,null,null,
                                                brandIdMap.get(brand) != null ? brandIdMap.get(brand): null
                                        );
                            }
                        }
                );

            }
            else{
                eligibleBrands.forEach(brand -> sovQueryPlacementModel.addNodeForBrandSov
                        (
                                brand,
                                brandToColorCodeLookup.get(brand),
                                hashedBrandShares.getOrDefault(brand, null),
                                brandIdMap.get(brand) != null ? brandIdMap.get(brand): null
                        ));
            }
        }));

        sovModel.getDateTime().addAll(dateSeries);
    }

    /**
     * Assigns share percentages to every brand for date and hour and updates provided {@code sovModel} param with
     * these details. This method takes hour of day into account.
     *
     * @param groupBrandSharesMap    lookup comprising of {@code SovGroupingModel} as the key and
     *                               {@code List<Pair<String, Double>>} as the value where each list item consists of
     *                               the brand name and corresponding share percentage for that group
     * @param eligibleBrands         list of all the brands
     * @param brandToColorCodeLookup lookup comprising of the brand name and corresponding color code
     * @param sovModel               the model to attach computed results to
     */
    private void processBrandSovHourly(final Map<SovGroupingModel, List<Pair<String, Double>>> groupBrandSharesMap,
                                       final List<String> eligibleBrands,
                                       final Map<String, String> brandToColorCodeLookup,
                                       final SovModel sovModel, final boolean isGrouped,
                                       final Map<String, BrandGroupingModel> brandGroupingMap,
                                       final Map<String, Long> brandIdMap
    ) {

        //collect all possible dates across the dataset and the corresponding hours against them.
        final Map<String, List<Integer>> dateHours = getBrandSovDateHours(groupBrandSharesMap);

        dateHours.forEach((date, hours) -> sovModel.getSovData().forEach(sovQueryPlacementModel ->

                hours.forEach(hour -> {

                    final List<Pair<String, Double>> brandSharePercentages =
                            groupBrandSharesMap.getOrDefault(new SovGroupingModel(
                                    date,
                                    hour,
                                    sovQueryPlacementModel.getSearchQuery(),
                                    sovQueryPlacementModel.getPlacement()), new ArrayList<>());

                    final Map<String, Double> hashedBrandShares = new HashMap<>();

                    brandSharePercentages.forEach(brandShare ->
                            hashedBrandShares.put(brandShare.getKey(), brandShare.getValue()));

                    if(isGrouped && brandGroupingMap!=null && brandGroupingMap.size()>0){
                        eligibleBrands.forEach(brand ->{
                            if(brandGroupingMap.get(brand)!=null) {

                                sovQueryPlacementModel.addNodeForBrandSov
                                        (
                                                brand,
                                                brandToColorCodeLookup.get(brand),
                                                hashedBrandShares.getOrDefault(brand, null),
                                                brandGroupingMap.get(brand).getGroupName(),
                                                brandGroupingMap.get(brand).getGroupColor(),
                                                brandGroupingMap.get(brand).getGroupId(),
                                                brandIdMap.get(brand)
                                        );

                            }
                            else{
                                sovQueryPlacementModel.addNodeForBrandSov
                                        (
                                                brand,
                                                brandToColorCodeLookup.get(brand),
                                                hashedBrandShares.getOrDefault(brand, null),
                                                null,
                                                null,
                                                null,
                                                brandIdMap.get(brand) != null ? brandIdMap.get(brand): null
                                        );
                            }
                        });
                    }
                    else {
                        eligibleBrands.forEach(brand -> sovQueryPlacementModel.addNodeForBrandSov
                                (
                                        brand,
                                        brandToColorCodeLookup.get(brand),
                                        hashedBrandShares.getOrDefault(brand, null),
                                        brandIdMap.get(brand) != null ? brandIdMap.get(brand): null
                                ));
                    }
                })));

        //Generate the date and hour in a formatted state and insert in the sovModel
        dateHours.forEach((date, hours) -> hours.forEach(hour ->
                sovModel.getDateTime().add(String.format("%s %d:00", date, hour))));
    }

    /**
     * Returns a map comprising for a date String formatted as per the pattern defined for {@code DATE_TIME_FORMATTER}.
     * The resultant lookup map will be based on the date and hours for every entry key provided within the
     * {@code groupBrandSharesMap} param.
     * <p>
     * Older date values to be inserted first where each entry value for the corresponding date String is essentially
     * a sorted distinct list of Integers where each list item represents an hour value.
     *
     * @param groupBrandSharesMap the lookup where each key holds date and hour information
     */
    private Map<String, List<Integer>> getBrandSovDateHours
    (
            final Map<SovGroupingModel, List<Pair<String, Double>>> groupBrandSharesMap
    ) {

        Map<String, List<Integer>> dateHours = new HashMap<>();

        //Put all the dates and subsequent hours against those dates in sorted order in the map
        dateHours = groupBrandSharesMap.keySet().stream()
                .map(x -> Pair.of(x.getDate(), x.getHour()))
                .distinct()
                .sorted(Comparator.comparing(x -> LocalDate.parse(x.getKey(), DATE_TIME_FORMATTER)))
                .collect(Collectors.groupingBy(
                        Pair::getKey,
                        LinkedHashMap::new,
                        Collectors.mapping(Pair::getValue, Collectors.toList())));

        dateHours.forEach((date, hours) -> Collections.sort(hours));

        return dateHours;
    }

    /**
     * Inserts an entry for every brand within the provided {@code sovDataModels}. The order of insertion
     * is based upon the sum of all the rank values for a brand. Larger sum values to be inserted first.
     * <p>
     * This ensures that the provided {@code brandToColorCodeLookup} is populated while ensuring that the dominant
     * brands (the ones expected to occupy more graph space) are inserted first.
     *
     * @param sovDataModels          map comprising of {@code SovGroupingModel} as the key and {@code List<Pair<String, Double>>}
     *                               as the value where every list element represents a brand and its corresponding share value
     *                               for that key.
     * @param brandToColorCodeLookup the lookup to be filled with the provided brands in {@code brandSovSharesMap}.
     *                               The order of insertion is based upon the sum of share value per brand where
     *                               larger sum values take precedence.
     */
    private void updateAsinSovBrandToColorLookup(final List<SovDataModel> sovDataModels,
                                                 final Map<String, String> brandToColorCodeLookup) {

        sovDataModels.stream()
                .collect(Collectors.groupingBy(SovDataModel::getBrandName, Collectors.summingLong(SovDataModel::getRank)))
                .entrySet()
                .stream()
                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                .forEach(entry -> brandToColorCodeLookup.putIfAbsent(entry.getKey(), null));

        populateBrandToColorMap(brandToColorCodeLookup, null,null,0);
    }

    private void updateAsinSovShareToColorLookup(final List<SovDataModel> sovDataModels,
                                                 final Map<String, String> brandToColorCodeLookup) {

        sovDataModels.stream()
                .collect(Collectors.groupingBy(SovDataModel::getBrandName, Collectors.summingDouble(SovDataModel::getAsinShare)))
                .entrySet()
                .stream()
                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                .forEach(entry -> brandToColorCodeLookup.putIfAbsent(entry.getKey(), null));

        populateBrandToColorMap(brandToColorCodeLookup, null,null,0);
    }

    /**
     * Inserts an entry for every brand within the provided {@code brandSovSharesMap}. The order of insertion
     * is based upon the sum of all the share values for a brand. Larger sum values to be inserted first.
     * <p>
     * This ensures that the provided {@code brandToColorCodeLookup} is populated while ensuring that the dominant
     * brands (the ones expected to occupy more graph space) are inserted first.
     *
     * @param brandSovSharesMap      map comprising of {@code SovGroupingModel} as the key
     *                               and {@code List<Pair<String, Double>>} as the value where every list element represents
     *                               a brand and its corresponding share value for that key.
     * @param brandToColorCodeLookup the lookup to be filled with the provided brands in {@code brandSovSharesMap}.
     *                               The order of insertion is based upon the sum of share value per brand where
     *                               larger sum values take precedence.
     */
    private void updateBrandSovBrandToColorLookup
    (
            final Map<SovGroupingModel, List<Pair<String, Double>>> brandSovSharesMap,
            final Map<String, String> brandToColorCodeLookup,
            final Map<String, BrandGroupingModel> brandGroupingModelMap,
            final Map<String, Long> brandIdList,
            final int groupSize, int bu
    ) {

        brandSovSharesMap.values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(Pair::getKey, Collectors.summingDouble(Pair::getValue)))
                .entrySet()
                .stream()
                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                .forEach(entry -> brandToColorCodeLookup.putIfAbsent(entry.getKey(), null));

        List<Long> brandsList = new ArrayList<>(brandIdList.values());

        Map <String,String> storedColorBrandMap = businessUnitBrandColorRepository.getStoreBrandColor(brandsList,bu);

        populateBrandToColorMap(brandToColorCodeLookup,brandGroupingModelMap, storedColorBrandMap,groupSize);
    }

    private SovDataModel createSovDataModel(final SovQueryPlacementModel sovQueryPlacementModel,
                                            final SovBrandAsinModel sovBrandAsinModel,
                                            final Double sharePercentage,
                                            final String date) {
        final SovDataModel model = new SovDataModel();
        model.setKeyword(sovQueryPlacementModel.getSearchQuery());
        model.setPlacement(sovQueryPlacementModel.getPlacement());
        model.setBrandName(sovBrandAsinModel.getBrand());
        model.setSharePercentage(sharePercentage);
        model.setDate(date);
        return model;
    }

    private SovDataModel createGroupedSovDataModel(final SovQueryPlacementModel sovQueryPlacementModel,
                                                   final SovBrandAsinModel sovBrandAsinModel,
                                                   final Double sharePercentage,
                                                   final String date,
                                                   final String groupName,
                                                   final String groupColor,
                                                   final Double groupSharePercentage
    ) {
        final SovDataModel model = new SovDataModel();
        model.setKeyword(sovQueryPlacementModel.getSearchQuery());
        model.setPlacement(sovQueryPlacementModel.getPlacement());
        model.setBrandName(sovBrandAsinModel.getBrand());
        model.setSharePercentage(sharePercentage);
        model.setDate(date);
        model.setGroupName(groupName);
        model.setColor(groupColor);
        model.setGroupSharePercentage(groupSharePercentage);
        return model;
    }


    List<SovDataModel> flattenToDataModels(final SovModel sovData, SovReportFilter filter) {

        final AtomicInteger atomicInteger = new AtomicInteger();
        final List<SovDataModel> dataModels = new ArrayList<>();

        final boolean brandsNullOrEmpty = filter.getBrands() == null || filter.getBrands().isEmpty();

        sovData.getSovData().forEach(sovQueryPlacementModel ->
        {
            if(!filter.isGrouped() || sovQueryPlacementModel.getGroupedBrands()==null  ||sovQueryPlacementModel.getGroupedBrands().size()==0 && (sovQueryPlacementModel.getBrandSovData()!=null && sovQueryPlacementModel.getBrandSovData().size()>0)){
                filter.setGrouped(false);
                sovQueryPlacementModel.getBrandSovData().forEach(sovBrandAsinModel -> {
                    if (!brandsNullOrEmpty) {
                        final var containsBrand = filter.getBrands().stream()
                                .anyMatch(x -> x.equalsIgnoreCase(sovBrandAsinModel.getBrand()));
                        if (containsBrand) {
                            atomicInteger.set(0);
                            sovBrandAsinModel.getSharePercentages().forEach(sharePercentage -> {
                                final var date = sovData.getDateTime().get(atomicInteger.getAndIncrement());
                                final var model =
                                        createSovDataModel(sovQueryPlacementModel, sovBrandAsinModel, sharePercentage, date);
                                dataModels.add(model);
                            });
                        }
                    } else {
                        atomicInteger.set(0);
                        sovBrandAsinModel.getSharePercentages().forEach(sharePercentage -> {
                            final var date = sovData.getDateTime().get(atomicInteger.getAndIncrement());
                            final var model =
                                    createSovDataModel(sovQueryPlacementModel, sovBrandAsinModel, sharePercentage, date);
                            dataModels.add(model);
                        });
                    }
                });
            }
            else if(filter.isGrouped() && sovQueryPlacementModel.getGroupedBrands()!=null && sovQueryPlacementModel.getGroupedBrands().size()>0){
                filter.setGrouped(true);
                sovQueryPlacementModel.getGroupedBrands().forEach(groupedBrands ->
                        groupedBrands.getBrandSovData().forEach(sovBrandAsinModel -> {
                                    if (!brandsNullOrEmpty) {
                                        final var containsBrand = filter.getBrands().stream()
                                                .anyMatch(x -> x.equalsIgnoreCase(sovBrandAsinModel.getBrand()));
                                        if (containsBrand) {
                                            atomicInteger.set(0);
                                            sovBrandAsinModel.getSharePercentages().forEach(sharePercentage -> {
                                                final var date = sovData.getDateTime().get(atomicInteger.get());
                                                final var model =
                                                        createGroupedSovDataModel(sovQueryPlacementModel, sovBrandAsinModel, sharePercentage, date, groupedBrands.getName(), groupedBrands.getColor(), groupedBrands.getGroupSharePercentage().get(atomicInteger.getAndIncrement()));
                                                dataModels.add(model);
                                            });
                                        }
                                    } else {
                                        atomicInteger.set(0);
                                        sovBrandAsinModel.getSharePercentages().forEach(sharePercentage -> {
                                            final var date = sovData.getDateTime().get(atomicInteger.get());
                                            final var model =
                                                    createGroupedSovDataModel(sovQueryPlacementModel, sovBrandAsinModel, sharePercentage, date, groupedBrands.getName(), groupedBrands.getColor(), groupedBrands.getGroupSharePercentage().get(atomicInteger.getAndIncrement()));
                                            dataModels.add(model);
                                        });
                                    }
                                }
                        ));
            }
        });

        return dataModels;
    }

    private static final CSVFormat BRAND_SOV_EXPORT_FORMAT =
            CSVFormat.DEFAULT
                    .withNullString(StringUtils.EMPTY)
                    .withHeader("Date", "Search Query", "Placement", "Brand Name", "Share Percentage");

    private static final CSVFormat BRAND_SOV_WALMART_OPD_EXPORT_FORMAT =
            CSVFormat.DEFAULT
                    .withNullString(StringUtils.EMPTY)
                    .withHeader("Date", "Search Query", "Placement", "Fulfillment Type", "Zip Code", "Brand Name", "Share Percentage");

    private static final CSVFormat BRAND_SOV_GROUPED_EXPORT_FORMAT =
            CSVFormat.DEFAULT
                    .withNullString(StringUtils.EMPTY)
                    .withHeader("Date", "Search Query", "Placement", "Brand Grouping","Brand Grouping Share Percentage","Brand Name", "Individual Brand Share Percentage");

    private static final CSVFormat BRAND_SOV_GROUPED_WALMART_OPD_EXPORT_FORMAT =
            CSVFormat.DEFAULT
                    .withNullString(StringUtils.EMPTY)
                    .withHeader("Date", "Search Query", "Placement", "Fulfillment Type", "Zip Code", "Brand Grouping","Brand Grouping Share Percentage","Brand Name", "Individual Brand Share Percentage");

    @Override
    public String getBrandSovDataFileUrl(final SovReportFilter filter) {

        final String csvFileName = filter.getReportType().name() + "_BRAND_SOV" + "_" + new Date().getTime() + ".csv";
        final String folderName = "/sov_report/export";
        final SovReportFilter brandSovFilter = new SovReportFilter(filter);

        final List<SovDataModel> sovDataModels = new ArrayList<>();

        SovModel sovData;

        if (filter.getReportType().equals(SovReportFilter.ReportType.NON_WEIGHTED)) {
            sovDataModels.addAll(sovDataRepository.getBrandSovDataModels(brandSovFilter));
            sovData = generateBrandSovModel(new LinkedHashMap<>(), brandSovFilter, sovDataModels);
        } else {
            sovDataModels.addAll(fetchWeightedSovDataModels(brandSovFilter));
            final var eligible =
                    getFilteredWeightedSovModels(sovDataModels, brandSovFilter);
            sovData = generateWeightedSovModel(eligible.getKey(), brandSovFilter);
        }

        final var dataModels = flattenToDataModels(sovData, filter);

        File csvFile = null;
        String fileUrl = null;

        final String keywords = "[ " + String.join(",", filter.getKeywords()) + " ]";
        if(!filter.isGrouped()) {
            try (final BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName))) {
                if (!filter.getRetailerPlatform().equals("Walmart.com")){
                    try (final CSVPrinter csvPrinter = new CSVPrinter(writer, BRAND_SOV_EXPORT_FORMAT)) {
                        for (final SovDataModel model : dataModels) {
                            if (filter.getReportType().equals(SovReportFilter.ReportType.NON_WEIGHTED)) {
                                csvPrinter.printRecord(model.getDate(), model.getKeyword(), model.getPlacement(),
                                        model.getBrandName(), model.getSharePercentage());
                            } else {
                                csvPrinter.printRecord(model.getDate(), keywords, model.getPlacement(), model.getBrandName(),
                                        model.getSharePercentage());
                            }
                        }
                        csvPrinter.flush();
                        csvFile = new File(csvFileName);
                        fileUrl = uploadFile(csvFile, csvFileName, endpointUrl, bucketName, folderName);
                    }
                }
                else{
                    try (final CSVPrinter csvPrinter = new CSVPrinter(writer, BRAND_SOV_WALMART_OPD_EXPORT_FORMAT)) {
                        for (final SovDataModel model : dataModels) {
                            if (filter.getReportType().equals(SovReportFilter.ReportType.NON_WEIGHTED)) {
                                csvPrinter.printRecord(model.getDate(), model.getKeyword(), model.getPlacement(),filter.getFulFillmentType(), filter.getZipCode(),
                                        model.getBrandName(), model.getSharePercentage());
                            } else {
                                csvPrinter.printRecord(model.getDate(), keywords, model.getPlacement(),filter.getFulFillmentType(), filter.getZipCode(),
                                        model.getBrandName(), model.getSharePercentage());
                            }
                        }
                        csvPrinter.flush();
                        csvFile = new File(csvFileName);
                        fileUrl = uploadFile(csvFile, csvFileName, endpointUrl, bucketName, folderName);
                    }
                }
            } catch (IOException e) {
                LOGGER.error(e.getLocalizedMessage());
            } finally {
                if (csvFile != null) LOGGER.debug("File deletion successful: {}", csvFile.delete());
            }
        }
        else{
            try (final BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName))) {
                if(!filter.getRetailerPlatform().equals("Walmart.com")) {
                    try (final CSVPrinter csvPrinter = new CSVPrinter(writer, BRAND_SOV_GROUPED_EXPORT_FORMAT)) {
                        for (final SovDataModel model : dataModels) {
                            if (filter.getReportType().equals(SovReportFilter.ReportType.NON_WEIGHTED)) {
                                Double groupShare = (model.getGroupName() != "" && model.getColor() != null) ? model.getGroupSharePercentage() : model.getSharePercentage();
                                csvPrinter.printRecord(model.getDate(), model.getKeyword(), model.getPlacement(),
                                        model.getGroupName(), groupShare,
                                        model.getBrandName(), model.getSharePercentage());
                            } else {
                                Double groupShare = (model.getGroupName() != "" && model.getColor() != null) ? model.getGroupSharePercentage() : model.getSharePercentage();
                                csvPrinter.printRecord(model.getDate(), keywords, model.getPlacement(), model.getGroupName(), groupShare,
                                        model.getBrandName(), model.getSharePercentage());
                            }
                        }
                        csvPrinter.flush();
                        csvFile = new File(csvFileName);
                        fileUrl = uploadFile(csvFile, csvFileName, endpointUrl, bucketName, folderName);
                    }
                }
                else{
                    try (final CSVPrinter csvPrinter = new CSVPrinter(writer, BRAND_SOV_GROUPED_WALMART_OPD_EXPORT_FORMAT)) {
                        for (final SovDataModel model : dataModels) {
                            if (filter.getReportType().equals(SovReportFilter.ReportType.NON_WEIGHTED)) {
                                Double groupShare = (model.getGroupName() != "" && model.getColor() != null) ? model.getGroupSharePercentage() : model.getSharePercentage();
                                csvPrinter.printRecord(model.getDate(), model.getKeyword(), model.getPlacement(),
                                        filter.getFulFillmentType(), filter.getZipCode(), model.getGroupName(), groupShare,
                                        model.getBrandName(), model.getSharePercentage());
                            } else {
                                Double groupShare = (model.getGroupName() != "" && model.getColor() != null) ? model.getGroupSharePercentage() : model.getSharePercentage();
                                csvPrinter.printRecord(model.getDate(), keywords, model.getPlacement(),
                                        filter.getFulFillmentType(), filter.getZipCode(), model.getGroupName(), groupShare,
                                        model.getBrandName(), model.getSharePercentage());
                            }
                        }
                        csvPrinter.flush();
                        csvFile = new File(csvFileName);
                        fileUrl = uploadFile(csvFile, csvFileName, endpointUrl, bucketName, folderName);
                    }
                }
            } catch (IOException e) {
                LOGGER.error(e.getLocalizedMessage());
            } finally {
                if (csvFile != null) LOGGER.debug("File deletion successful: {}", csvFile.delete());
            }
        }
        return fileUrl;
    }

    private List<SovDataModel> getAsinSovDataModelsForExport(final SovReportFilter filter) {

        final List<SovDataModel> sovData = sovDataRepository.getAsinSovDataModels(filter);

        final Map<String, String> asinTitleMap = new HashMap<>();

        //Since the data-set can have multiple titles for an ASIN, we are just going to be cleaning the data
        //and apply the most commonly occurring title for the ASIN to make the titles distinct per ASIN.
        sovData.stream().collect(Collectors.groupingBy
                (
                        SovDataModel::getAsin,
                        Collectors.groupingBy(SovDataModel::getAsinTitle, Collectors.counting())
                ))
                .forEach((key, values) -> values.entrySet().stream()
                        .max(Map.Entry.comparingByValue()).ifPresent(x -> asinTitleMap.put(key, x.getKey())));

        sovData.forEach(sovDataModel ->
                sovDataModel.setAsinTitle(asinTitleMap.getOrDefault(sovDataModel.getAsin(), null)));

        final Comparator<SovDataModel> bySearchQuery =
                Comparator.comparing(x -> filter.getKeywords().indexOf(x.getKeyword()));

        if (filter.getFrequency() != 1) {
            sovData.sort(bySearchQuery.thenComparing(SovDataModel::getBrandName)
                    .thenComparing(SovDataModel::getAsin)
                    .thenComparing(SovDataModel::getParsedLocalDate));
        } else {
            sovData.sort(bySearchQuery.thenComparing(SovDataModel::getBrandName)
                    .thenComparing(SovDataModel::getAsin)
                    .thenComparing(SovDataModel::getParsedLocalDate)
                    .thenComparing(SovDataModel::getHour));
        }

        return sovData;
    }

    private static final List<String> INTERVALS = Arrays.asList(StringUtils.EMPTY,
            "Hourly", "Daily", "Weekly", "Monthly");

    private static final CSVFormat ASIN_SOV_EXPORT_FORMAT =
            CSVFormat.DEFAULT
                    .withNullString(StringUtils.EMPTY)
                    .withHeader("Date", "Interval", "Keyword", "Brand", "ASIN", "Title", "Average Rank");

    private static final CSVFormat SKU_SOV_EXPORT_FORMAT =
            CSVFormat.DEFAULT
                    .withNullString(StringUtils.EMPTY)
                    .withHeader("Date", "Interval", "Keyword", "Brand", "SKU", "Title", "Average Rank");
    @Override
    public String getAsinSovDataFileUrl(final SovReportFilter filter) {

        File csvFile = null;
        String fileUrl = null;
        String fileName = "%s_PLACEMENT_SOV" + "_" + new Date().getTime() + ".csv";

        if (filter.getRetailerName() == null || filter.getRetailerName().isEmpty())
            filter.setRetailerName("");
        final String csvFileName = String.format(fileName, filter.getRetailerName().equals("Walmart") ? "SKU" : "ASIN");

        final String folderName = "/sov_report/export";

        final List<SovDataModel> sovData = getAsinSovDataModelsForExport(filter);

        try (final BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName))) {
            try (final CSVPrinter csvPrinter = new CSVPrinter(
                    writer,
                    filter.getRetailerName().equals("Walmart") ? SKU_SOV_EXPORT_FORMAT : ASIN_SOV_EXPORT_FORMAT
            )) {
                for (final SovDataModel sovModel : sovData) {
                    csvPrinter.printRecord(sovModel.getDate(), INTERVALS.get(Math.max(filter.getFrequency(), 0)),
                            sovModel.getKeyword(), sovModel.getBrandName(), sovModel.getAsin(),
                            sovModel.getAsinTitle(), sovModel.getRank());
                }
                csvPrinter.flush();
                csvFile = new File(csvFileName);
                fileUrl = uploadFile(csvFile, csvFileName, endpointUrl, bucketName, folderName);
            }
        } catch (IOException e) {
            LOGGER.error(e.getLocalizedMessage());
        } finally {
            if (csvFile != null) {
                LOGGER.debug("file deleted: {}", csvFile.delete());
            }
        }

        return fileUrl;
    }

    private static final CSVFormat BRAND_SOV_TABULAR_EXPORT_FORMAT =
            CSVFormat.DEFAULT
                    .withNullString(StringUtils.EMPTY)
                    .withHeader("Search Query", "Date", "SFR", "Weight");

    @Override
    public String getBrandSovTabularDataFileUrl(SovReportFilter filter) {
        final String csvFileName = "WEIGHTED_TABULAR_BRAND_SOV" + "_" + new Date().getTime() + ".csv";
        final String folderName = "/sov_report/export";
        final SovReportFilter brandSovFilter = new SovReportFilter(filter);

        final List<SovDataModel> sovDataModels = fetchWeightedSovDataModels(brandSovFilter);
        final List<SovTabularModel> tabularData = getFilteredWeightedSovModels(sovDataModels, filter).getRight();

        File csvFile = null;
        String fileUrl = null;

        try (final BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName))) {
            try (final CSVPrinter csvPrinter = new CSVPrinter(writer, BRAND_SOV_TABULAR_EXPORT_FORMAT)) {
                for (final SovTabularModel model : tabularData) {
                    csvPrinter.printRecord(model.getSearchTerm(), model.getDate(), model.getSfr(), model.getWeight());
                }
                csvPrinter.flush();
                csvFile = new File(csvFileName);
                fileUrl = uploadFile(csvFile, csvFileName, endpointUrl, bucketName, folderName);
            }
        } catch (IOException e) {
            LOGGER.error(e.getLocalizedMessage());
        } finally {
            if (csvFile != null) LOGGER.debug("File deletion successful: {}", csvFile.delete());
        }

        return fileUrl;
    }

    @Override
    public List<SovPlacementModel> getPlacements() {

        List<PlacementModel> rows = sovDataRepository.getPlacements();

        Map<Long, Map<String, List<FlaggedPlacement>>> map = rows.stream()
                .collect(Collectors.groupingBy(PlacementModel::getRetailerPlatformId,
                        Collectors.groupingBy(PlacementModel::getCountry,
                                Collectors.mapping(PlacementModel::getFlaggedPlacement, Collectors.toList()))));

        List<SovPlacementModel> model = new ArrayList<>();

        for (Map.Entry<Long, Map<String, List<FlaggedPlacement>>> entry : map.entrySet()) {
            for (Map.Entry<String, List<FlaggedPlacement>> entry1 : entry.getValue().entrySet()) {
                model.add(new SovPlacementModel(entry.getKey(), entry1.getKey(), entry1.getValue()));
            }
        }

        return model;
    }

    @Override
    public List<UngroupedBrandsModel> getUnGroupedBrands(UngroupedBrandsFilter filter)
    {
        List<UngroupedBrandsModel> rows =  sovDataRepository.getUngroupedBrands(filter);
        return rows;
    }

    @Override
    //TODO: likely to cause locking - flawed implementation
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public SearchQueryBrandGroupModel createBrandGroup(SovBrandGroupingFilter filter, Long userId) throws Exception {
        boolean checkIfGroupExists = searchQueryBrandGroupRepository.findGroupByNameAndBusinessUnit(filter.getBusinessUnitId(),filter.getGroupName());
        if(!checkIfGroupExists) {
            boolean checkIfGroupColorExists = searchQueryBrandGroupRepository.findGroupByColorAndBusinessUnit(filter.getBusinessUnitId(), filter.getColor());
            boolean isColorPresentForBrand = businessUnitBrandColorRepository.findByColorAndBU(filter.getColor(), filter.getBusinessUnitId());
            if (!checkIfGroupColorExists && !isColorPresentForBrand) {

                //TODO: the code below is subpar - fetching one ID at a time and running CRUD on it is going to slow
                //      things down - needs to be refactored for bulk CRUDs

                ArrayList<BrandGroupDetailModel> brandGroupDetailModels = new ArrayList<>();
                SovBrandCountryModel sovBrandCountryModel;
                boolean checkIfGrouped = false, isGrouped = false;

                SearchQueryBrandGroupModel searchQueryBrandGroupModel = new SearchQueryBrandGroupModel();
                searchQueryBrandGroupModel.setColor(filter.getColor());
                searchQueryBrandGroupModel.setGroupName(filter.getGroupName());
                BusinessUnitModel businessUnitModel = businessUnitRepository.findById(filter.getBusinessUnitId());
                searchQueryBrandGroupModel.setBusinessUnit(businessUnitModel);
                searchQueryBrandGroupModel.setActive(true);
                searchQueryBrandGroupModel.setCreatedOn(new Timestamp(System.currentTimeMillis()));
                searchQueryBrandGroupModel.setCreatedBy(userId);

                for (int i = 0; i < filter.getBrandIds().size(); i++) {
                    checkIfGrouped = brandGroupDetailRepository.brandsAlreadyGrouped(filter.getBrandIds().get(i), filter.getBusinessUnitId());
                    if (!checkIfGrouped) {
                        if(!isGrouped) {
                            searchQueryBrandGroupModel = searchQueryBrandGroupRepository.create(searchQueryBrandGroupModel);
                        }
                        BrandGroupDetailModel model = new BrandGroupDetailModel();
                        model.setActive(true);
                        sovBrandCountryModel = sovBrandCountryRepository.findById(filter.getBrandIds().get(i));
                        model.setSearchQueryBrandGroup(searchQueryBrandGroupModel);
                        model.setSovBrandCountry(sovBrandCountryModel);
                        model.setCreatedOn(new Timestamp(System.currentTimeMillis()));
                        model.setCreatedBy(userId);
                        brandGroupDetailModels.add(model);
                        isGrouped = true;
                    } else {
                        throw new BrandGroupException("Each brand may exist in only one group. Delete a brand from a group before adding it to another group.");
                    }
                }
                brandGroupDetailRepository.bulkCreate(brandGroupDetailModels, brandGroupDetailModels.size());
                return searchQueryBrandGroupModel;
            }
            else{
                if(checkIfGroupColorExists)
                    throw new BrandGroupException("A Group with provided color already exists!");
                else
                    throw new BrandGroupException("This color is already assigned to a brand");
            }
        }
        else{
            throw new BrandGroupException("Group with provided name already exists!");
        }
    }

    @Override
    //TODO: likely to cause locking - flawed implementation
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public SearchQueryBrandGroupModel updateBrandGroup(SovBrandGroupingFilter filter, Long userId) throws Exception {
        ArrayList<BrandGroupDetailModel> brandGroupDetailModelsToCreate = new ArrayList<>();
        ArrayList<Long> brandGroupDetailModelsIdToDelete = new ArrayList<>();
        SovBrandCountryModel sovBrandCountryModel;
        final AtomicBoolean brandGroupModelUpdateRequired = new AtomicBoolean(false);
        SearchQueryBrandGroupModel searchQueryBrandGroupModel = searchQueryBrandGroupRepository.findById(filter.getGroupId());
        if(searchQueryBrandGroupModel != null) {
            boolean checkIfGroupColorExists = searchQueryBrandGroupRepository.findGroupByColor(filter.getGroupId(), filter.getColor());
            boolean checkIfGroupNameExists = searchQueryBrandGroupRepository.findGroupByName(filter.getBusinessUnitId(), filter.getGroupId(), filter.getGroupName());
            boolean isColorPresentForBrand = businessUnitBrandColorRepository.findByColorAndBU(filter.getColor(), filter.getBusinessUnitId());
            if (!checkIfGroupColorExists && !isColorPresentForBrand && !checkIfGroupNameExists) {
                if (!filter.getColor().equals(searchQueryBrandGroupModel.getColor()) || !filter.getGroupName().equals(searchQueryBrandGroupModel.getGroupName())) {
                    searchQueryBrandGroupModel.setColor(filter.getColor());
                    searchQueryBrandGroupModel.setGroupName(filter.getGroupName());
                    searchQueryBrandGroupModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
                    searchQueryBrandGroupModel.setModifiedBy(userId);
                    brandGroupModelUpdateRequired.set(true);
                }
                if (filter.getBrandIds() != null && filter.getBrandIds().size() > 0) {

                    List<BrandGroupDetailModel> brandsList = brandGroupDetailRepository.BrandGroupDetailsByGroupId(filter.getGroupId());
                    if (brandsList != null && brandsList.size() > 0) {

                        for (Long brandId : filter.getBrandIds()) {

                            BrandGroupDetailModel brandGroupDetailModel = brandGroupDetailRepository.BrandGroupDetailsByCountryId(filter.getBusinessUnitId(), brandId);
                            if (brandGroupDetailModel != null && !brandGroupDetailModel.getSearchQueryBrandGroup().getId().equals(filter.getGroupId()))
                                throw new BrandGroupException("Each brand may exist in only one group. Delete a brand from a group before adding it to another group!");

                            if (brandsList.stream().noneMatch(brandsListItem -> brandId.equals(brandsListItem.getSovBrandCountry().getId()))) {
                                BrandGroupDetailModel model = new BrandGroupDetailModel();
                                model.setActive(true);
                                sovBrandCountryModel = sovBrandCountryRepository.findById(brandId);
                                model.setSearchQueryBrandGroup(searchQueryBrandGroupModel);
                                model.setSovBrandCountry(sovBrandCountryModel);
                                model.setCreatedOn(new Timestamp(System.currentTimeMillis()));
                                model.setCreatedBy(userId);

                                brandGroupDetailModelsToCreate.add(model);

                            }
                        }
                        for (BrandGroupDetailModel brand : brandsList) {
                            if (filter.getBrandIds().stream().noneMatch(filterListItem -> brand.getSovBrandCountry().getId().equals(filterListItem))) {

                                brandGroupDetailModelsIdToDelete.add(brand.getId());
                            }
                        }
                    }
                }
                if (brandGroupDetailModelsToCreate.size() > 0)
                    brandGroupDetailRepository.bulkCreate(brandGroupDetailModelsToCreate, brandGroupDetailModelsToCreate.size());
                if (brandGroupDetailModelsIdToDelete.size() > 0)
                    brandGroupDetailRepository.bulkDeleteBrandGroupDetailsById(brandGroupDetailModelsIdToDelete);
                if (brandGroupModelUpdateRequired.get())
                    searchQueryBrandGroupRepository.update(searchQueryBrandGroupModel);

                return searchQueryBrandGroupModel;
            }
            else{
                if(checkIfGroupColorExists)
                    throw new BrandGroupException("A Group with provided color already exists!");
                else if(checkIfGroupNameExists)
                    throw new BrandGroupException("A Group with provided name already exists!");
                else
                    throw new BrandGroupException("This color is already assigned to a brand");
            }
        }
        else{
            throw new BrandGroupException("Group with provided ID does not exists!");
        }
    }

    @Override
    //TODO: likely to cause locking - flawed implementation
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public Boolean deleteBrandGroup(Long id) throws Exception {
        if (searchQueryBrandGroupRepository.findById(id) != null) {
            boolean isGroupDeleted = searchQueryBrandGroupRepository.deleteByNativeId(id);
            if (isGroupDeleted)
                brandGroupDetailRepository.deleteBrandGroupDetailsByGroupId(id);
            return isGroupDeleted;
        } else {
            return false;
        }
    }

    @Override
    //TODO: likely to cause locking - flawed implementation
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public BusinessUnitBrandColorModel createBUBrandColor(BusinessUnitBrandColorFilter filter, Long userId) throws Exception {
        //boolean isAvailable = businessUnitBrandColorRepository.findByBrandAndBU(filter.getSovBrandCountry(), filter.getBusinessUnit());
        boolean checkIfGroupColorExists = searchQueryBrandGroupRepository.findGroupByColorAndBusinessUnit(filter.getBusinessUnit(),filter.getColor());
        boolean isColorPresentForBrand = businessUnitBrandColorRepository.findByColorAndBU(filter.getColor(), filter.getBusinessUnit());

        if(!checkIfGroupColorExists && !isColorPresentForBrand)
        {
            List<BusinessUnitBrandColorModel> modelsToBeUpdated = businessUnitBrandColorRepository.findByBrandAndBU(filter.getSovBrandCountry(), filter.getBusinessUnit());
            if(modelsToBeUpdated !=null && modelsToBeUpdated.size()>0)
            {
                if(modelsToBeUpdated.size()>1)
                {
                    throw new Exception("The Database contains multiple rows for same BU and Brand, please fix Data");
                }
                else {
                    BusinessUnitBrandColorModel modelToBeUpdated = modelsToBeUpdated.get(0);
                    modelToBeUpdated.setColor(filter.getColor());
                    return businessUnitBrandColorRepository.update(modelToBeUpdated);
                }
            }
            else {
                BusinessUnitBrandColorModel model = new BusinessUnitBrandColorModel();
                BusinessUnitModel businessUnitModel = businessUnitRepository.findById(filter.getBusinessUnit());
                SovBrandCountryModel sovBrandCountryModel = sovBrandCountryRepository.findById(filter.getSovBrandCountry());
                model.setBusinessUnit(businessUnitModel);
                model.setSovBrandCountry(sovBrandCountryModel);
                model.setColor(filter.getColor());
                model.setCreatedOn(new Timestamp(System.currentTimeMillis()));
                model.setCreatedBy(userId);
                return businessUnitBrandColorRepository.create(model);
            }
        }
        else
        {
            if(checkIfGroupColorExists)
                throw new BrandGroupException("A Group with provided color already exists!");
            else
                throw new BrandGroupException("This color is already assigned to a brand");
        }
    }

    /**
     * Assigns color codes sequentially to all the keys against the provided map.
     * The assignment will make use of predefined {@code PRIORITY_COLORS} first and will
     * go on to generate new visually distinct colors after exhausting the predefined ones.
     *
     * @param brandsMap a map comprising of the brand name as the key for each entry
     * */
    private void populateBrandToColorMap(final Map<String, String> brandsMap, final Map<String, BrandGroupingModel> brandGroupingModelMap, final Map<String, String> storedColorBrandMap,int groupedSize) {

        final List<String> PRIORITY_COLORS = new ArrayList<>(Arrays.asList("#1f77b4","#2ca02c","#7f7f7f","#8c564b",
                "#9edae5","#17becf","#98df8a","#9467bd","#aec7e8","#bcbd22","#c5b0d5","#efa487","#c49c94","#d62728",
                "#dbdb8d","#e377c2","#f7b6d2","#ff7f0e","#ff9896","#ffbb78","#b2bb16","#a6d16d","#85bd52","#93f6d0",
                "#c199f8","#2ca392","#b0555f","#dc8d65","#7f6d16","#729a91","#456fc7","#9a4778","#d8cf34","#81a522",
                "#0acb75","#9c93a3","#b94e9b","#317e5d","#19c2bf","#f1b220","#d279e0","#ae7b26","#be837d","#ef401c",
                "#2c5b36","#955422","#e55669","#c740a3","#b10819","#615b34","#a4c681","#436bcc"));
        if(groupedSize>0) {
            if (brandsMap.size() - groupedSize - storedColorBrandMap.size() > PRIORITY_COLORS.size() && storedColorBrandMap!=null) {
                int colorsToGenerate = brandsMap.size() - groupedSize - PRIORITY_COLORS.size() - storedColorBrandMap.size()+ 1;
                PRIORITY_COLORS.addAll(generateDistinctColors(colorsToGenerate));
            }
            else if (brandsMap.size() - groupedSize - storedColorBrandMap.size() > PRIORITY_COLORS.size()) {
                int colorsToGenerate = brandsMap.size() - groupedSize - PRIORITY_COLORS.size() + 1;
                PRIORITY_COLORS.addAll(generateDistinctColors(colorsToGenerate));
            }
        }
        else {
            if (brandsMap.size() > PRIORITY_COLORS.size() && storedColorBrandMap!=null) {
                int colorsToGenerate = brandsMap.size() - storedColorBrandMap.size() - PRIORITY_COLORS.size() + 1;
                PRIORITY_COLORS.addAll(generateDistinctColors(colorsToGenerate));
            }
            else if (brandsMap.size() > PRIORITY_COLORS.size()) {
                int colorsToGenerate = brandsMap.size() - PRIORITY_COLORS.size() + 1;
                PRIORITY_COLORS.addAll(generateDistinctColors(colorsToGenerate));
            }
        }
        final AtomicInteger counter = new AtomicInteger(0);
        if(groupedSize>0){
            brandsMap.entrySet().forEach(entry -> {
                if(!brandGroupingModelMap.containsKey(entry.getKey()) && !storedColorBrandMap.containsKey(entry.getKey())) {
                    if(PRIORITY_COLORS.size()<=counter.get()){
                        PRIORITY_COLORS.addAll(generateDistinctColors(1));
                    }
                    entry.setValue(PRIORITY_COLORS.get(counter.getAndIncrement()));
                }else if(!brandGroupingModelMap.containsKey(entry.getKey()) && storedColorBrandMap.containsKey(entry.getKey()))
                    entry.setValue(storedColorBrandMap.get(entry.getKey()));
            });
        }
        else{
            brandsMap.entrySet().forEach(entry -> {
                if(storedColorBrandMap!=null && storedColorBrandMap.containsKey(entry.getKey()))
                    entry.setValue(storedColorBrandMap.get(entry.getKey()));
                else {
                    if(PRIORITY_COLORS.size()<=counter.get()){
                        PRIORITY_COLORS.addAll(generateDistinctColors(1));
                    }
                    entry.setValue(PRIORITY_COLORS.get(counter.getAndIncrement()));
                }
            });
        }
    }

    private static final double GOLDEN_RATIO_CONJUGATE = 0.618033988749895;
    private static final float SATURATION = 0.95f;
    private static final float VALUE = 0.99f;

    /**
     * Generates visually distinct colors based on the provided count.
     * <p>
     * Note: as the count param increases to larger values, the generated colors do tend to
     * get more similar and harder to distinguish visually. This method however serves
     * decently enough for the bulk of our use cases.
     *
     * @param count the number of colors to be generated.
     */
    private List<String> generateDistinctColors(int count) {
        List<String> colors = new ArrayList<>();
        float rand = (float) Math.random();
        for (int i = 0; i < count; i++) {
            rand += GOLDEN_RATIO_CONJUGATE;
            rand %= 1;
            colors.add(fromHSV(rand));
        }
        return colors;
    }

    private String fromHSV(final float hue) {

        final float normalizedHue = (hue - (float) Math.floor(hue));
        final int h = (int) (normalizedHue * 6);
        final float f = normalizedHue * 6 - h;
        final float p = SovDataServiceImpl.VALUE * (1 - SovDataServiceImpl.SATURATION);
        final float q = SovDataServiceImpl.VALUE * (1 - f * SovDataServiceImpl.SATURATION);
        final float t = SovDataServiceImpl.VALUE * (1 - (1 - f) * SovDataServiceImpl.SATURATION);

        switch (h) {
            case 0:
                return rgbToString(SovDataServiceImpl.VALUE, t, p);
            case 1:
                return rgbToString(q, SovDataServiceImpl.VALUE, p);
            case 2:
                return rgbToString(p, SovDataServiceImpl.VALUE, t);
            case 3:
                return rgbToString(p, q, SovDataServiceImpl.VALUE);
            case 4:
                return rgbToString(t, p, SovDataServiceImpl.VALUE);
            case 5:
                return rgbToString(SovDataServiceImpl.VALUE, p, q);
            default:
                throw new RuntimeException(String.format(
                        "Could not convert from HSV (%f, %f, %f) to RGB",
                        normalizedHue,
                        SovDataServiceImpl.SATURATION,
                        SovDataServiceImpl.VALUE));
        }
    }

    private String rgbToString(float r, float g, float b) {
        int ri = (int) (r * 255 + 0.5);
        int gi = (int) (g * 255 + 0.5);
        int bi = (int) (b * 255 + 0.5);
        return String.format("#%02x%02x%02x", ri, gi, bi);
    }

    public String uploadFile(File csvFile,
                             String csvFileName,
                             String endpointUrl,
                             String bucketName,
                             String folderName) {

        return s3Proxy.uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderName);
    }
}