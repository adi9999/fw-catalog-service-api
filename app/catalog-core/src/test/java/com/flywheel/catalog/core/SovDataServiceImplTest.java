package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.sov.*;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.SovDataService;
import com.flywheel.commons.aws.S3Proxy;
import com.flywheel.commons.datatype.Retailer;
import com.flywheel.commons.filter.SovReportFilter;
import com.flywheel.commons.filter.UngroupedBrandsFilter;
import com.flywheel.commons.parser.csv.CsvImportParser;
import com.flywheel.commons.parser.csv.FileProperty;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.MySqlTransactionHandlerImpl;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.codehaus.jackson.map.ObjectMapper;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


/**
 * @author akhawar
 */

@ContextConfiguration(classes={SovDataServiceImplTest.Context.class})
public class SovDataServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private SovDataRepository sovDataRepository;

    @Autowired
    private S3Proxy s3Proxy;

    @Autowired
    @Qualifier(Retailer.RETAILER_STRING.AMAZON)
    private SovDataService sovDataService;

    @Autowired
    private SovDataServiceImpl sovDataServiceImpl;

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

    static class Context {

        @Bean
        public SovDataService sovDataService() {
            SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();
            SovDataServiceImpl sovDataServiceImpl = Mockito.spy(sovDataService);

            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/SOV/sov_report/export/flywheel.csv").when(sovDataServiceImpl).uploadFile(any(File.class), any(String.class), any(String.class), any(String.class), any(String.class));
            return sovDataServiceImpl;
        }
        @MockBean
        public SovDataRepository sovDataRepository;

        @MockBean
        @Qualifier(Retailer.RETAILER_STRING.AMAZON)
        public AmazonSovDataRepository amazonSovDataRepository;

        @MockBean
        S3Proxy s3Proxy;

        @MockBean
        public SovBrandCountryRepository sovBrandCountryRepository;

        @MockBean
        public BrandGroupDetailRepository brandGroupDetailRepository;

        @MockBean
        public SearchQueryBrandGroupRepository searchQueryBrandGroupRepository;

        @MockBean
        public BusinessUnitRepository businessUnitRepository;

        @MockBean
        public BusinessUnitBrandColorRepository businessUnitBrandColorRepository;

        @Bean
        @Qualifier("MySqlTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new MySqlTransactionHandlerImpl();
        }

    }

    @DataProvider
    public Object[] testDataProviderForBrandSovFile() {
        return new Object[] {
                new SovReportFilter(){{
                    setAsinSov(false);
                    setBrandSov(true);
                    setFrequency(2);
                    setStartDate("2020-12-24");
                    setEndDate("2021-01-06");
                    setPlatform("amazon.com");
                    setBusinessUnitId(26);
                    setCountryCode("US");
                    setRetailerPlatform("Amazon.com");
                    setBrands(new ArrayList<String>(Arrays.asList("CATCHUPWITHSPORTS","LUSHGENIE","CATCH UP","HAOKAISEN","DR. ARTHRITIS","FEATOL","COMFYBRACE","GULF W","SPARTHOS","MUELLER","ACE","SKYWEE PROFESSIONAL PRODUCTS","FENGJIDA","ARTYUNT","CHILION","BRACOO","BRACEUP","Other Brands","PROCARE","DONJOY","HIRUI","FUTURO","VIVE","ARMSTRONG AMERIKA","ZOUYUE","JJCALL","COPPER COMPRESSION","THX4COPPER","WYLLIELAB","DRWELLAND","NEO-G","MCDAVID","WRISTWIDGET","ABYON","IMENTHA","WELLGATE","OBERLONG","CLEVISS BRACE","XCNIEE","MUELLER SPORTS MEDICINE","APPOLIS","ATX","AURALTO","CADIFET","MUMIAN","WELISTEN","BEOOTCR","ABOODAH","COPPERJOINT","NEOTECH CARE","DROPSKY","DUERER","RIP TONED","COPPER COMPRESSION GEAR","SPOTBRACE","DR. WILSON™","SOLIMO","VITAL SALVEO","FUTURE WAY","MOUNTAINAIR","CTR BAND","ATLAS SPORT")));
                    setRetailer("Amazon");
                    setPlacement(new ArrayList<String>(Arrays.asList("SP ATF","Organic")));
                    setKeywords(new ArrayList<String>(Arrays.asList("wrist support")));
                    setReportType(ReportType.NON_WEIGHTED);
                }}

        };
    }

    @DataProvider
    public Object[] testDataProviderForAsinSovFile() {
        return new Object[] {
                new SovReportFilter(){{
                    setAsinSov(true);
                    setBrandSov(false);
                    setFrequency(2);
                    setStartDate("2020-12-24");
                    setEndDate("2021-01-06");
                    setPlatform("amazon.com");
                    setBusinessUnitId(26);
                    setCountryCode("US");
                    setBrands(new ArrayList<String>(Arrays.asList("CATCHUPWITHSPORTS","LUSHGENIE","CATCH UP","HAOKAISEN","DR. ARTHRITIS","FEATOL","COMFYBRACE","GULF W","SPARTHOS","MUELLER","ACE","SKYWEE PROFESSIONAL PRODUCTS","FENGJIDA","ARTYUNT","CHILION","BRACOO","BRACEUP","Other Brands","PROCARE","DONJOY","HIRUI","FUTURO","VIVE","ARMSTRONG AMERIKA","ZOUYUE","JJCALL","COPPER COMPRESSION","THX4COPPER","WYLLIELAB","DRWELLAND","NEO-G","MCDAVID","WRISTWIDGET","ABYON","IMENTHA","WELLGATE","OBERLONG","CLEVISS BRACE","XCNIEE","MUELLER SPORTS MEDICINE","APPOLIS","ATX","AURALTO","CADIFET","MUMIAN","WELISTEN","BEOOTCR","ABOODAH","COPPERJOINT","NEOTECH CARE","DROPSKY","DUERER","RIP TONED","COPPER COMPRESSION GEAR","SPOTBRACE","DR. WILSON™","SOLIMO","VITAL SALVEO","FUTURE WAY","MOUNTAINAIR","CTR BAND","ATLAS SPORT")));
                    setRetailer("Amazon");
                    setPlacement(new ArrayList<String>(Arrays.asList("Organic")));
                    setKeywords(new ArrayList<String>(Arrays.asList("wrist support")));

                }}
        };
    }

    private List<PlacementModel> getPlacements()
    {
        List<PlacementModel> placementList = new ArrayList<>();

        PlacementModel isBrandSovModel = new PlacementModel();
        isBrandSovModel.setCountry("US");
        isBrandSovModel.setFlaggedPlacement(new FlaggedPlacement());
        isBrandSovModel.getFlaggedPlacement().setAsinSov(false);
        isBrandSovModel.getFlaggedPlacement().setPlacementLabel("Organic");
        isBrandSovModel.setRetailerPlatformId(2L);
        placementList.add(isBrandSovModel);

        PlacementModel isAsinSovModel = new PlacementModel();
        isAsinSovModel.setCountry("FR");
        isAsinSovModel.setFlaggedPlacement(new FlaggedPlacement());
        isAsinSovModel.getFlaggedPlacement().setAsinSov(true);
        isAsinSovModel.getFlaggedPlacement().setPlacementLabel("Organic Rank");
        isAsinSovModel.setRetailerPlatformId(1L);
        placementList.add(isAsinSovModel);

        return placementList;

    }

    private List<UngroupedBrandsModel> getUngroupedBrands()
    {
        List<UngroupedBrandsModel> brandList = new ArrayList<>();

        UngroupedBrandsModel model = new UngroupedBrandsModel();
        model.setBrand("FAMILY NUTRITION CENTER");
        model.setId(3118167L);

        brandList.add(model);

        return brandList;

    }

    private List<SovDataModel> getSovDataModels() {
        List<SovDataModel> brandSovModelList = new ArrayList<>();

        SovDataModel model = new SovDataModel();
        model.setDate("2020-12-27");
        model.setHour(null);
        model.setTimeZone(null);
        model.setKeyword("wrist support");
        model.setBrandName("SPARTHOS");
        model.setAsin(null);
        model.setAsinTitle(null);
        model.setPlacement("Organic");
        model.setSharePercentage(0.020833);
        model.setRank(null);

        brandSovModelList.add(model);
        return brandSovModelList;
    }
    private List<SovDataModel> getSovAsinDataModels() {
        List<SovDataModel> brandSovModelList = new ArrayList<>();

        SovDataModel model = new SovDataModel();
        model.setDate("2021-01-05");
        model.setHour(null);
        model.setTimeZone(null);
        model.setKeyword("wrist support");
        model.setBrandName("MUELLER");
        model.setAsin("B0027VGB4Y");
        model.setAsinTitle("Mueller Green Fitted Wrist Brace, Black, Left Hand, Small/Medium (5-8)");
        model.setPlacement("Organic Rank");
        model.setSharePercentage(0.020833);
        model.setRank(18L);

        brandSovModelList.add(model);
        return brandSovModelList;
    }


    @BeforeClass
    public void setUp() {
        Mockito.when(sovDataRepository.getPlacements()).thenReturn(getPlacements());

        Mockito.when(sovDataRepository.getUngroupedBrands(any(UngroupedBrandsFilter.class))).thenReturn(getUngroupedBrands());

        List<SovDataModel> sovModelList = getSovDataModels();

        List<SovDataModel> sovAsinModelList = getSovAsinDataModels();

        List<SovDataModel>  sovWeightedModelList = getSovDataModels();

        Mockito.when(sovDataRepository.getBrandSovDataModels(any(SovReportFilter.class))).thenReturn(sovModelList);

        Mockito.when(sovDataRepository.getAsinSovDataModels(any(SovReportFilter.class))).thenReturn(sovAsinModelList);

    }


    @Test(dataProvider = "unweightedBrandSovDataProvider")
    public void testUnweightedBrandSov(final InputStream inputStream,
                                       final Class<UnweightedBrandInputDataModel> clazz,
                                       final SovReportFilter filter) {

        final var parser = new CsvImportParser<>(clazz);
        final var result = parser.parse(inputStream);
        final var sovDataModels =
                result.getParsed().stream().map(t -> t.getRow().toSovDataModel()).collect(Collectors.toList());

//        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();

        final SovModel sovModel = sovDataServiceImpl.generateBrandSovModel(new LinkedHashMap<>(), filter, sovDataModels);

        //verify that a total of 3 (keywords) x 2 (placements) = 6 models are there
        Assert.assertEquals(sovModel.getSovData().size(), filter.getKeywords().size() * filter.getPlacement().size());

        //get the top most model
        final var queryPlacementModel = sovModel.getSovData().get(0);

        //verify that keyword at index 0 is also the top most model as per the required sorting criteria
        Assert.assertEquals(queryPlacementModel.getSearchQuery(), filter.getKeywords().get(0));

        //verify that placement at index 0 is also the top most model as per the required sorting criteria
        Assert.assertEquals(queryPlacementModel.getPlacement(), filter.getPlacement().get(0));

        //verify that the dates are spanning a total of 2 months correctly
        Assert.assertEquals(sovModel.getDateTime().size(), 2);

        //verify that each node accounts for every qualifying brand (45 in the provided dataset)
        sovModel.getSovData().forEach(model -> Assert.assertEquals(model.getBrandSovData().size(), 45));

        //verify that each node has 45 x 2 = 90 share percentages
        final var totalSharePercentages =
                queryPlacementModel.getBrandSovData().stream().mapToLong(t -> t.getSharePercentages().size()).sum();

        sovModel.getSovData().forEach(model ->
                Assert.assertEquals(model.getBrandSovData().stream()
                        .mapToLong(t -> t.getSharePercentages().size()).sum(), totalSharePercentages));

        //verify that the largest share value is 39 (provided in the dataset) for first month
        queryPlacementModel.getBrandSovData().stream()
                .map(t -> t.getSharePercentages().get(0))
                .filter(Objects::nonNull)
                .max(Double::compareTo).ifPresent(max -> Assert.assertEquals(max, 39.0));

        //verify that the largest share value is 60 (provided in the dataset) for second month
        queryPlacementModel.getBrandSovData().stream()
                .map(t -> t.getSharePercentages().get(1))
                .filter(Objects::nonNull)
                .max(Double::compareTo).ifPresent(max -> Assert.assertEquals(max, 60.0));

        //verify that the smallest share value is 1 (provided in the dataset) for first month
        queryPlacementModel.getBrandSovData().stream()
                .map(t -> t.getSharePercentages().get(0))
                .filter(Objects::nonNull)
                .min(Double::compareTo)
                .ifPresent(min -> Assert.assertEquals(min, 1.0));

        //verify that the smallest share value is 1 (provided in the dataset) for second month
        queryPlacementModel.getBrandSovData().stream()
                .map(t -> t.getSharePercentages().get(1))
                .filter(Objects::nonNull)
                .min(Double::compareTo)
                .ifPresent(min -> Assert.assertEquals(min, 1.0));
    }

    @Test(dataProvider = "asinRankSovDataProvider")
    public void testAsinRankSov(final InputStream inputStream,
                                final Class<ASINInputDataModel> clazz,
                                final SovReportFilter filter) {

        final var parser = new CsvImportParser<>(clazz);
        final var result = parser.parse(inputStream);
        final var sovDataModels =
                result.getParsed().stream().map(t -> t.getRow().toSovDataModel()).collect(Collectors.toList());

        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();

        final SovModel sovModel = sovDataService.generateAsinSovModel(sovDataModels, new LinkedHashMap<>(), filter);

        //verify that the dates are spanning 2 weeks
        Assert.assertEquals(sovModel.getDateTime().size(), 14);

        //verify that there are 3
        Assert.assertEquals(sovModel.getSovData().size(), 3);

        //verify that keyword at index 0 is also the top most model as per the required sorting criteria
        Assert.assertEquals(sovModel.getSovData().get(0).getSearchQuery(), filter.getKeywords().get(0));

        final long distinctBrandCount = sovDataModels.stream().map(SovDataModel::getBrandName).distinct().count();

        //verify that each node accounts for all the distinct brands
        sovModel.getSovData()
                .forEach(sovDataModel -> Assert.assertEquals(sovDataModel.getAsinSovData().stream()
                        .map(SovBrandAsinModel::getBrand).count(), distinctBrandCount));

        //verify that each ASIN node accounts for all the dates
        sovModel.getSovData().stream()
                .map(SovQueryPlacementModel::getAsinSovData)
                .flatMap(Collection::stream)
                .flatMap(t -> t.getAsinData().stream())
                .forEach(t -> Assert.assertEquals(t.getAsinRanks().size(), 14));

        //verify that each brand has the same color code across nodes
        sovModel.getSovData().stream()
                .flatMap(t -> t.getAsinSovData().stream())
                .collect(Collectors.groupingBy(SovBrandAsinModel::getColorCode, Collectors.counting()))
                .forEach((brand, count) -> Assert.assertEquals(count.longValue(), 3L));
    }

    @Test(dataProvider = "weightedBrandSovDataProvider")
    public void testWeightedBrandSov(final InputStream inputStream,
                                     final Class<WeightedBrandInputDataModel> clazz,
                                     final SovReportFilter filter) {

        final var parser = new CsvImportParser<>(clazz);
        final var result = parser.parse(inputStream);
        final var sovDataModels =
                result.getParsed().stream().map(t -> t.getRow().toSovDataModel()).collect(Collectors.toList());

//        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();

        final var dataPair =
                sovDataServiceImpl.getFilteredWeightedSovModels(sovDataModels, filter);

        final SovModel sovModel = sovDataServiceImpl.generateWeightedSovModel(dataPair.getLeft(), filter);

        //verify that the total share sum adds up to a 100
        sovModel.getSovData().forEach(sovQueryPlacementModel -> {
            double shareSum = sovQueryPlacementModel.getBrandSovData().stream()
                    .flatMap(t -> t.getSharePercentages().stream().filter(Objects::nonNull))
                    .reduce(0.0, Double::sum);

            //multiplying by 2 since we have 2 months
            Assert.assertEquals(2 * 100.00, shareSum);
        });

        //verify that the dates are spanning over 2 months
        Assert.assertEquals(sovModel.getDateTime().size(), 2);

        //verify that the sum of weights for a placement for a date is 1
        dataPair.getRight().stream()
                .collect(Collectors.groupingBy
                        (
                                SovTabularModel::getDate,
                                Collectors.summingDouble(SovTabularModel::getWeight)
                        )).forEach((key, val) -> Assert.assertEquals(val, 1.00));
    }

    @Test(dataProvider = "weightedBrandSovDataSingleWeekPlacementDataProvider")
    public void testWeightedBrandSovSingleWeekPlacement(final InputStream inputStream,
                                                        final Class<WeightedBrandInputDataModel> clazz,
                                                        final SovReportFilter filter) {

        final var parser = new CsvImportParser<>(clazz);
        final var result = parser.parse(inputStream);
        final var sovDataModels =
                result.getParsed().stream().map(t -> t.getRow().toSovDataModel()).collect(Collectors.toList());

//        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();

        final var dataPair =
                sovDataServiceImpl.getFilteredWeightedSovModels(sovDataModels, filter);

        final SovModel sovModel = sovDataServiceImpl.generateWeightedSovModel(dataPair.getLeft(), filter);

        //verify that the dates are spanning over 1 week
        Assert.assertEquals(sovModel.getDateTime().size(), 1);

        //verify that the total share sum adds up to a 100
        sovModel.getSovData().forEach(sovQueryPlacementModel -> {
            double shareSum = sovQueryPlacementModel.getBrandSovData().stream()
                    .flatMap(t -> t.getSharePercentages().stream().filter(Objects::nonNull))
                    .reduce(0.0, Double::sum);

            Assert.assertEquals(100.00, shareSum);
        });

        //verify that the sum of weights for a placement for a date is 1
        dataPair.getRight().stream()
                .collect(Collectors.groupingBy
                        (
                                SovTabularModel::getDate,
                                Collectors.summingDouble(SovTabularModel::getWeight)
                        )).forEach((key, val) -> Assert.assertEquals(val, 1.00));
    }

    @Test(dataProvider = "weightedBrandSovWeeklyDataProvider")
    public void testWeightedBrandSovWeekly(final InputStream inputStream,
                                           final Class<WeightedBrandInputDataModel> clazz,
                                           final SovReportFilter filter) {

        final var parser = new CsvImportParser<>(clazz);
        final var result = parser.parse(inputStream);
        final var sovDataModels =
                result.getParsed().stream().map(t -> t.getRow().toSovDataModel()).collect(Collectors.toList());

        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();

        final var dataPair =
                sovDataService.getFilteredWeightedSovModels(sovDataModels, filter);

        final SovModel sovModel = sovDataServiceImpl.generateWeightedSovModel(dataPair.getLeft(), filter);

        //verify that the total share sum adds up to a 100
        sovModel.getSovData().forEach(sovQueryPlacementModel -> {
            double shareSum = sovQueryPlacementModel.getBrandSovData().stream()
                    .flatMap(t -> t.getSharePercentages().stream().filter(Objects::nonNull))
                    .reduce(0.0, Double::sum);

            //multiplying by 2 since we have 2 weeks
            Assert.assertEquals(2 * 100.00, shareSum);
        });

        //verify that the dates are spanning over 2 weeks
        Assert.assertEquals(sovModel.getDateTime().size(), 2);

        //verify that the sum of weights for a placement for a date is 1
        dataPair.getRight().stream()
                .collect(Collectors.groupingBy
                        (
                                SovTabularModel::getDate,
                                Collectors.summingDouble(SovTabularModel::getWeight)
                        )).forEach((key, val) -> Assert.assertEquals(val, 1.00));
    }

    @Test(dataProvider = "weightedBrandSovDataset")
    public void testWeightedBrandSovWithExponent(final InputStream inputStream,
                                                final Class<WeightedBrandInputDataModelWithExponent> clazz,
                                                final SovReportFilter filter) {

        final var parser = new CsvImportParser<>(clazz);

        final var result =
                parser.parse(inputStream);

        final var sovDataModels =
                result.getParsed().stream().map(t -> t.getRow().toSovDataModel()).collect(Collectors.toList());

        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();

        final var sfrGapFilled = sovDataService.fillSfrGapsAndReturn(sovDataModels, filter);

        final var eligible =
                sovDataService.getFilteredWeightedSovModels(sfrGapFilled, filter);

        SovModel sovData = sovDataServiceImpl.generateWeightedSovModel(eligible.getKey(), filter);

        final var dataModels =
                sovDataService.flattenToDataModels(sovData, filter);

        Assert.assertTrue(dataModels.isEmpty());
    }

    @Test(dataProvider = "dateAdjustmentDataProvider")
    public void testDateAdjustment(SovReportFilter filterDaily,
                                   SovReportFilter filterWeekly,
                                   SovReportFilter filterMonthly,
                                   String expectedAdjustedDateDaily,
                                   String expectedAdjustedDateWeekly,
                                   String expectedAdjustedDateMonthly,
                                   SovReportFilter filterDailyNoAdjustment,
                                   SovReportFilter filterWeeklyNoAdjustment,
                                   SovReportFilter filterMonthlyNoAdjustment) {

        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();

        Assert.assertTrue(sovDataService.requiresDateAdjustment(filterDaily));
        Assert.assertEquals(sovDataService.getAdjustedStartDate(filterDaily), expectedAdjustedDateDaily);

        Assert.assertTrue(sovDataService.requiresDateAdjustment(filterWeekly));
        Assert.assertEquals(sovDataService.getAdjustedStartDate(filterWeekly), expectedAdjustedDateWeekly);

        if(LocalDate.now().getDayOfMonth() <= 7) {
            Assert.assertTrue(sovDataService.requiresDateAdjustment(filterMonthly));
            Assert.assertEquals(sovDataService.getAdjustedStartDate(filterMonthly), expectedAdjustedDateMonthly);
        } else {
            Assert.assertFalse(sovDataService.requiresDateAdjustment(filterMonthly));
        }

        Assert.assertFalse(sovDataService.requiresDateAdjustment(filterDailyNoAdjustment));
        Assert.assertFalse(sovDataService.requiresDateAdjustment(filterWeeklyNoAdjustment));
        Assert.assertFalse(sovDataService.requiresDateAdjustment(filterMonthlyNoAdjustment));
    }

    @Test(dataProvider = "sfrGapFillMonthlyWithDateAdjustmentMockDataProvider")
    public void monthlySfrGapFillTestWithDateAdjustment(final LocalDate originalStart,
                                                        final List<SovDataModel> sovDataModels) {
        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();
        final var hold = sovDataService.getDateAdjustedModels(sovDataModels, originalStart);
        Assert.assertTrue(hold.stream().noneMatch(t -> t.getSfr() == null));
        Assert.assertEquals(hold.size(), 2);
        Assert.assertEquals(hold.stream().filter(SovDataModel::getMissingSfr).count(), 1);
    }

    @Test(dataProvider = "sfrGapFillWeeklyWithoutDateAdjustmentMockDataProvider")
    public void weeklySfrGapFillTestWithoutDateAdjustment(final SovReportFilter filter,
                                                          final List<SovDataModel> sovDataModels) {

        final SovDataServiceImpl sovDataService = new AmazonSovDataServiceImpl();
        var hold = sovDataService.fillSfrGapsAndReturn(sovDataModels, filter);
        Assert.assertTrue(hold.stream().noneMatch(t -> t.getSfr() == null));
        Assert.assertEquals(2, hold.stream().filter(SovDataModel::getMissingSfr).count());
    }

    @Test
    public void getPlacementsTest() {

        List<SovPlacementModel> rows  = sovDataService.getPlacements();
        Assert.assertNotNull(rows);


        verify(sovDataRepository,times(1)).getPlacements();

        Assert.assertEquals(rows.get(0).getPlacement().get(0).getPlacementLabel(),"Organic Rank","Incorrect Placement");
        Assert.assertEquals(rows.get(1).getPlacement().get(0).getPlacementLabel(),"Organic","Incorrect Placement");
    }

    @DataProvider
    public Object[] testDataUngroupedBrands() {
        return new Object[] {
                new UngroupedBrandsFilter() {{
                    setBusinessUnitId(39L);
                    setPlatform("Amazon");
                    setBrand("Nutri");
                }}
        };
    }


    @Test(dataProvider="testDataUngroupedBrands")
    public void getUngroupedBrandsTest(UngroupedBrandsFilter filter) {

        List<UngroupedBrandsModel> rows  = sovDataService.getUnGroupedBrands(filter);
        Assert.assertNotNull(rows);

        verify(sovDataRepository,times(1)).getUngroupedBrands(any(UngroupedBrandsFilter.class));

        Assert.assertEquals(rows.get(0).getBrand(),"FAMILY NUTRITION CENTER","Incorrect Brand");
        Assert.assertEquals(rows.get(0).getId(),3118167L,"Incorrect Id");
    }


    @Test(dataProvider = "testDataProviderForBrandSovFile")
    public void getBrandSovDataFileUrl(final SovReportFilter filter) {


        String fileUrl = sovDataService.getBrandSovDataFileUrl(filter);
        Assert.assertNotNull(fileUrl);

        verify(sovDataRepository,times(1)).getBrandSovDataModels(any());

        Assert.assertTrue(fileUrl.contains("SOV"),"file not made");
        Assert.assertTrue(fileUrl.contains(".csv"),"file not made");
        Assert.assertTrue(fileUrl.contains("/sov_report/export"),"file not made");
        Assert.assertTrue(fileUrl.contains("flywheel-csv-files"),"file not made");
        Assert.assertTrue(fileUrl.contains("https://s3.amazonaws.com"),"file not made");

    }

    @Test(dataProvider = "testDataProviderForBrandSovFile")
    public void getSovDataByFilterBrandSov(SovReportFilter filter) {

        SovResponseModel fileUrl = sovDataService.getSovDataByFilter(filter);
        Assert.assertNotNull(fileUrl);

        verify(sovDataRepository,times(2)).getBrandSovDataModels(any());
    }

    @Test(dataProvider = "testDataProviderForAsinSovFile")
    public void getSovDataByFilterAsinSov(SovReportFilter filter) {

        SovResponseModel fileUrl = sovDataService.getSovDataByFilter(filter);
        Assert.assertNotNull(fileUrl);

        verify(sovDataRepository,times(2)).getAsinSovDataModels(any());
    }


    @Test(dataProvider = "testDataProviderForAsinSovFile")
    public void getAsinSovDataFileUrl(final SovReportFilter filter) {


        String fileUrl = sovDataService.getAsinSovDataFileUrl(filter);
        Assert.assertNotNull(fileUrl);

        verify(sovDataRepository,times(1)).getAsinSovDataModels(any());

        Assert.assertTrue(fileUrl.contains("SOV"),"file not made");
        Assert.assertTrue(fileUrl.contains(".csv"),"file not made");
        Assert.assertTrue(fileUrl.contains("/sov_report/export"),"file not made");
        Assert.assertTrue(fileUrl.contains("flywheel-csv-files"),"file not made");
        Assert.assertTrue(fileUrl.contains("https://s3.amazonaws.com"),"file not made");

    }


    @DataProvider
    public Object[][] unweightedBrandSovDataProvider() throws IOException {
        return new Object[][] {{
                (new ClassPathResource("unweighted_brand_sov_test_data.csv")).getInputStream(),
                UnweightedBrandInputDataModel.class,
                new ObjectMapper().readValue("{\n" +
                        "    \"frequency\": \"4\",\n" +
                        "    \"startDate\": \"2020-09-01\",\n" +
                        "    \"endDate\": \"2020-10-31\",\n" +
                        "    \"platform\": \"amazon.com\",\n" +
                        "    \"businessUnitId\": 16,\n" +
                        "    \"countryCode\": \"US\",\n" +
                        "    \"retailer\": \"Amazon\",\n" +
                        "    \"placement\": [\n" +
                        "        \"SP ATF\",\n" +
                        "        \"Organic\"\n" +
                        "    ],\n" +
                        "    \"keywords\": [\n" +
                        "        \"hp ink cartridge 63\",\n" +
                        "        \"hp 63 black ink cartridge\",\n" +
                        "        \"ink cartridges hp 63\"\n" +
                        "    ],\n" +
                        "    \"reportType\": \"NON_WEIGHTED\"\n" +
                        "}", SovReportFilter.class)
        }};
    }

    @DataProvider
    public Object[][] asinRankSovDataProvider() throws IOException {
        return new Object[][] {{
                (new ClassPathResource("asin_organic_rank_sov_test_data.csv")).getInputStream(),
                ASINInputDataModel.class,
                new ObjectMapper().readValue("{\n" +
                        "    \"frequency\": \"2\",\n" +
                        "    \"startDate\": \"2020-12-22\",\n" +
                        "    \"endDate\": \"2021-01-04\",\n" +
                        "    \"platform\": \"amazon.com\",\n" +
                        "    \"businessUnitId\": 16,\n" +
                        "    \"countryCode\": \"US\",\n" +
                        "    \"retailer\": \"Amazon\",\n" +
                        "    \"placement\": [\n" +
                        "        \"Organic Rank\"\n" +
                        "    ],\n" +
                        "    \"keywords\": [\n" +
                        "        \"hp ink cartridge 63\",\n" +
                        "        \"hp 63 black ink cartridge\",\n" +
                        "        \"ink cartridges hp 63\"\n" +
                        "    ],\n" +
                        "    \"reportType\": \"NON_WEIGHTED\"\n" +
                        "}", SovReportFilter.class)
        }};
    }

    @DataProvider
    public Object[][] weightedBrandSovDataProvider() throws IOException {
        return new Object[][] {{
                (new ClassPathResource("weighted_brand_sov_test_data.csv")).getInputStream(),
                WeightedBrandInputDataModel.class,
                new ObjectMapper().readValue("{\n" +
                        "    \"frequency\": \"4\",\n" +
                        "    \"startDate\": \"2020-09-01\",\n" +
                        "    \"endDate\": \"2020-10-01\",\n" +
                        "    \"platform\": \"amazon.com\",\n" +
                        "    \"businessUnitId\": 16,\n" +
                        "    \"countryCode\": \"US\",\n" +
                        "    \"retailer\": \"Amazon\",\n" +
                        "    \"placement\": [\n" +
                        "        \"SP ATF\", \"Organic\"\n" +
                        "    ],\n" +
                        "    \"keywords\": [\n" +
                        "        \"hp ink cartridge 63\",\n" +
                        "        \"hp 63 black ink cartridge\",\n" +
                        "        \"ink cartridges hp 63\"\n" +
                        "    ],\n" +
                        "    \"reportType\": \"WEIGHTED\"\n" +
                        "}", SovReportFilter.class)
        }};
    }

    @DataProvider
    public Object[][] weightedBrandSovWeeklyDataProvider() throws IOException {
        return new Object[][] {{
                (new ClassPathResource("weighted_sov_test_sample_dataset.csv")).getInputStream(),
                WeightedBrandInputDataModel.class,
                new ObjectMapper().readValue("{\n" +
                        "  \"frequency\": \"3\",\n" +
                        "  \"reportType\": \"WEIGHTED\",\n" +
                        "  \"asinSov\": false,\n" +
                        "  \"brandSov\": true,\n" +
                        "  \"startDate\": \"2020-12-20\",\n" +
                        "  \"endDate\": \"2021-01-02\",\n" +
                        "  \"platform\": \"amazon.com\",\n" +
                        "  \"businessUnitId\": 78,\n" +
                        "  \"countryCode\": \"US\",\n" +
                        "  \"retailer\": \"Amazon\",\n" +
                        "  \"placement\": [\n" +
                        "    \"SP ATF\",\n" +
                        "    \"Organic\"\n" +
                        "  ],\n" +
                        "  \"keywords\": [\n" +
                        "    \"toothbrush\",\n" +
                        "    \"toothpaste\"\n" +
                        "  ]\n" +
                        "}", SovReportFilter.class)
        }};
    }

    @DataProvider
    public Object[][] weightedBrandSovDataSingleWeekPlacementDataProvider() throws IOException {
        return new Object[][] {{
                (new ClassPathResource("weighted_sov_single_placement_single_week_test_data.csv")).getInputStream(),
                WeightedBrandInputDataModel.class,
                new ObjectMapper().readValue("{\n" +
                        "    \"frequency\": \"3\",\n" +
                        "    \"startDate\": \"2020-10-04\",\n" +
                        "    \"endDate\": \"2020-10-10\",\n" +
                        "    \"platform\": \"amazon.com\",\n" +
                        "    \"businessUnitId\": 16,\n" +
                        "    \"countryCode\": \"US\",\n" +
                        "    \"retailer\": \"Amazon\",\n" +
                        "    \"placement\": [\n" +
                        "        \"SP ATF\"\n" +
                        "    ],\n" +
                        "    \"keywords\": [\n" +
                        "        \"laundry\",\n" +
                        "        \"laundry detergent\"\n" +
                        "    ],\n" +
                        "    \"reportType\": \"WEIGHTED\"\n" +
                        "}", SovReportFilter.class)
        }};
    }

    @DataProvider
    public Object[][] weightedBrandSovDataset() throws IOException {
        return new Object[][] {{
                (new ClassPathResource("weighted_brand_sov_test_dataset.csv")).getInputStream(),
                WeightedBrandInputDataModelWithExponent.class,
                new ObjectMapper().readValue(
                        "{\n" +
                                "  \"frequency\": \"2\",\n" +
                                "  \"asinSov\": false,\n" +
                                "  \"brandSov\": true,\n" +
                                "  \"startDate\": \"2021-04-18\",\n" +
                                "  \"endDate\": \"2021-05-01\",\n" +
                                "  \"platform\": \"amazon.com\",\n" +
                                "  \"businessUnitId\": 319,\n" +
                                "  \"countryCode\": \"US\",\n" +
                                "  \"reportType\": \"WEIGHTED\",\n" +
                                "  \"brands\": [\n" +
                                "    \"REESE'S\",\n" +
                                "    \"KIT KAT\",\n" +
                                "    \"HERSHEY'S\",\n" +
                                "    \"BABY RUTH\",\n" +
                                "    \"DOVE\",\n" +
                                "    \"HEATH\",\n" +
                                "    \"BUTTERFINGER\",\n" +
                                "    \"M&M'S\",\n" +
                                "    \"NEOH\",\n" +
                                "    \"BLUNON\",\n" +
                                "    \"TOBLERONE\",\n" +
                                "    \"Other Brands\",\n" +
                                "    \"PAYDAY\",\n" +
                                "    \"SNICKERS\",\n" +
                                "    \"HONEY MAMA'S\",\n" +
                                "    \"100 GRAND\",\n" +
                                "    \"CRUNCH\",\n" +
                                "    \"TONY'S CHOCOLONELY\",\n" +
                                "    \"MARS\"\n" +
                                "  ],\n" +
                                "  \"retailer\": \"Amazon\",\n" +
                                "  \"placement\": [\n" +
                                "    \"SP ATF\"\n" +
                                "  ],\n" +
                                "  \"keywords\": [\n" +
                                "    \"candy bar\"\n" +
                                "  ]\n" +
                                "}", SovReportFilter.class)
        }};
    }

    @DataProvider
    public Object[][] dateAdjustmentDataProvider() {

        final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        final LocalDate today = LocalDate.now();
        final WeekFields SUNDAY_START = WeekFields.of(DayOfWeek.SUNDAY, 4);
        final LocalDate lastCompleteWeek = today.with(SUNDAY_START.dayOfWeek(), 1L).minusWeeks(1L);

        SovReportFilter filterDaily = new SovReportFilter();
        filterDaily.setFrequency(2);
        filterDaily.setStartDate(lastCompleteWeek.plusDays(1L).format(DATE_TIME_FORMATTER));
        filterDaily.setEndDate(today.format(DATE_TIME_FORMATTER));

        final String expectedAdjustedDateDaily = lastCompleteWeek.minusDays(1L).format(DATE_TIME_FORMATTER);

        SovReportFilter filterWeekly = new SovReportFilter();
        filterWeekly.setFrequency(3);
        filterWeekly.setStartDate(lastCompleteWeek.format(DATE_TIME_FORMATTER));
        filterWeekly.setEndDate(lastCompleteWeek.plusDays(6L).format(DATE_TIME_FORMATTER));

        final String expectedAdjustedDateWeekly = lastCompleteWeek.minusWeeks(1L).format(DATE_TIME_FORMATTER);

        SovReportFilter filterMonthly = new SovReportFilter();
        filterMonthly.setFrequency(4);
        filterMonthly.setStartDate(today.withDayOfMonth(1).minusMonths(1L).format(DATE_TIME_FORMATTER));
        filterMonthly.setEndDate(today.withDayOfMonth(1).minusDays(1L).format(DATE_TIME_FORMATTER));

        final String expectedAdjustedDateMonthly = today.withDayOfMonth(1).minusMonths(2L).format(DATE_TIME_FORMATTER);

        SovReportFilter filterDailyNoAdjustment = new SovReportFilter();
        filterDailyNoAdjustment.setFrequency(2);
        filterDailyNoAdjustment.setStartDate(lastCompleteWeek.minusDays(3L).format(DATE_TIME_FORMATTER));
        filterDailyNoAdjustment.setEndDate(lastCompleteWeek.minusDays(1L).format(DATE_TIME_FORMATTER));

        SovReportFilter filterWeeklyNoAdjustment = new SovReportFilter();
        filterWeeklyNoAdjustment.setFrequency(3);
        filterWeeklyNoAdjustment.setStartDate(lastCompleteWeek.minusWeeks(1L).format(DATE_TIME_FORMATTER));
        filterWeeklyNoAdjustment.setEndDate(lastCompleteWeek.minusWeeks(1L).plusDays(6L).format(DATE_TIME_FORMATTER));

        SovReportFilter filterMonthlyNoAdjustment = new SovReportFilter();
        filterMonthlyNoAdjustment.setFrequency(4);
        filterMonthlyNoAdjustment.setStartDate(today.withDayOfMonth(1).minusMonths(2L).format(DATE_TIME_FORMATTER));
        filterMonthlyNoAdjustment.setEndDate(today.withDayOfMonth(1).minusMonths(1L).minusDays(1L).format(DATE_TIME_FORMATTER));

        return new Object[][] {{
                filterDaily,
                filterWeekly,
                filterMonthly,
                expectedAdjustedDateDaily,
                expectedAdjustedDateWeekly,
                expectedAdjustedDateMonthly,
                filterDailyNoAdjustment,
                filterWeeklyNoAdjustment,
                filterMonthlyNoAdjustment
        }};
    }

    @DataProvider
    public Object[][] sfrGapFillMonthlyWithDateAdjustmentMockDataProvider() {

        final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        final LocalDate today = LocalDate.now();
        final LocalDate lastCompleteMonth = today.withDayOfMonth(1).minusMonths(1L);

        final List<SovDataModel> sovDataModels = new ArrayList<>();

        SovDataModel modelOne = new SovDataModel();
        modelOne.setKeyword("keyword A");
        modelOne.setDate(lastCompleteMonth.format(DATE_TIME_FORMATTER));
        modelOne.setExponent(0.5);
        modelOne.setSfr(null);
        modelOne.setSearchIndex(null);

        SovDataModel modelTwo = new SovDataModel();
        modelTwo.setKeyword("keyword B");
        modelTwo.setDate(lastCompleteMonth.format(DATE_TIME_FORMATTER));
        modelTwo.setExponent(0.5);
        modelTwo.setSfr(5L);
        modelTwo.setSearchIndex(1.23);

        SovDataModel modelThree = new SovDataModel();
        modelThree.setKeyword("keyword A");
        modelThree.setDate(lastCompleteMonth.minusMonths(1L).format(DATE_TIME_FORMATTER));
        modelThree.setExponent(0.5);
        modelThree.setSfr(10L);
        modelThree.setSearchIndex(0.2);

        SovDataModel modelFour = new SovDataModel();
        modelFour.setKeyword("keyword B");
        modelFour.setDate(lastCompleteMonth.minusMonths(1L).format(DATE_TIME_FORMATTER));
        modelFour.setExponent(0.5);
        modelFour.setSfr(15L);
        modelFour.setSearchIndex(0.2);

        sovDataModels.add(modelOne);
        sovDataModels.add(modelTwo);
        sovDataModels.add(modelThree);
        sovDataModels.add(modelFour);

        return new Object[][] {{ lastCompleteMonth, sovDataModels }};
    }

    @DataProvider
    public Object[][] sfrGapFillWeeklyWithoutDateAdjustmentMockDataProvider() {

        final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        final LocalDate today = LocalDate.now();
        final WeekFields SUNDAY_START = WeekFields.of(DayOfWeek.SUNDAY, 4);
        final LocalDate lastCompleteWeek = today.with(SUNDAY_START.dayOfWeek(), 1L).minusWeeks(1L);

        final List<SovDataModel> sovDataModels = new ArrayList<>();

        SovDataModel modelOne = new SovDataModel();
        modelOne.setKeyword("keyword A");
        modelOne.setDate(lastCompleteWeek.format(DATE_TIME_FORMATTER));
        modelOne.setExponent(0.5);
        modelOne.setSfr(null);
        modelOne.setSearchIndex(null);

        SovDataModel modelTwo = new SovDataModel();
        modelTwo.setKeyword("keyword B");
        modelTwo.setDate(lastCompleteWeek.format(DATE_TIME_FORMATTER));
        modelTwo.setExponent(0.5);
        modelTwo.setSfr(null);
        modelTwo.setSearchIndex(null);

        SovDataModel modelThree = new SovDataModel();
        modelThree.setKeyword("keyword A");
        modelThree.setDate(lastCompleteWeek.minusWeeks(1L).format(DATE_TIME_FORMATTER));
        modelThree.setExponent(0.5);
        modelThree.setSfr(10L);
        modelThree.setSearchIndex(0.2);

        SovDataModel modelFour = new SovDataModel();
        modelFour.setKeyword("keyword B");
        modelFour.setDate(lastCompleteWeek.minusWeeks(1L).format(DATE_TIME_FORMATTER));
        modelFour.setExponent(0.5);
        modelFour.setSfr(15L);
        modelFour.setSearchIndex(0.2);

        SovDataModel modelFive = new SovDataModel();
        modelFive.setKeyword("keyword A");
        modelFive.setDate(lastCompleteWeek.minusWeeks(2L).format(DATE_TIME_FORMATTER));
        modelFive.setExponent(0.5);
        modelFive.setSfr(20L);
        modelFive.setSearchIndex(0.2);

        SovDataModel modelSix = new SovDataModel();
        modelSix.setKeyword("keyword B");
        modelSix.setDate(lastCompleteWeek.minusWeeks(2L).format(DATE_TIME_FORMATTER));
        modelSix.setExponent(0.5);
        modelSix.setSfr(25L);
        modelSix.setSearchIndex(0.2);

        sovDataModels.add(modelOne);
        sovDataModels.add(modelTwo);
        sovDataModels.add(modelThree);
        sovDataModels.add(modelFour);
        sovDataModels.add(modelFive);
        sovDataModels.add(modelSix);

        SovReportFilter filterWeekly = new SovReportFilter();
        filterWeekly.setFrequency(3);
        filterWeekly.setStartDate(lastCompleteWeek.minusWeeks(2L).format(DATE_TIME_FORMATTER));
        filterWeekly.setEndDate(lastCompleteWeek.plusDays(6L).format(DATE_TIME_FORMATTER));

        return new Object[][] {{ filterWeekly, sovDataModels }};
    }

    public static class WeightedBrandInputDataModel {

        @FileProperty(name = "datekey")
        private String date;

        @FileProperty(name = "keyword")
        private String keyword;

        @FileProperty(name = "placement")
        private String placement;

        @FileProperty(name = "brand")
        private String brandName;

        @FileProperty(name = "share")
        private Double sharePercentage;

        @FileProperty(name = "sfr")
        private Long sfr;

        @FileProperty(name = "search_index")
        private Double searchIndex;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getPlacement() {
            return placement;
        }

        public void setPlacement(String placement) {
            this.placement = placement;
        }

        public String getBrandName() {
            return brandName;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }

        public Double getSharePercentage() {
            return sharePercentage;
        }

        public void setSharePercentage(Double sharePercentage) {
            this.sharePercentage = sharePercentage;
        }

        public Long getSfr() {
            return sfr;
        }

        public void setSfr(Long sfr) {
            this.sfr = sfr;
        }

        public Double getSearchIndex() {
            return searchIndex;
        }

        public void setSearchIndex(Double searchIndex) {
            this.searchIndex = searchIndex;
        }

        public SovDataModel toSovDataModel() {
            final SovDataModel model = new SovDataModel();
            model.setDate(date);
            model.setKeyword(keyword);
            model.setSharePercentage(sharePercentage);
            model.setBrandName(brandName);
            model.setPlacement(placement);
            model.setSearchIndex(searchIndex);
            model.setSfr(sfr);
            return model;
        }
    }

    public static class WeightedBrandInputDataModelWithExponent {

        @FileProperty(name = "datekey")
        private String date;

        @FileProperty(name = "keyword")
        private String keyword;

        @FileProperty(name = "placement")
        private String placement;

        @FileProperty(name = "brand")
        private String brandName;

        @FileProperty(name = "share")
        private Double sharePercentage;

        @FileProperty(name = "sfr")
        private Long sfr;

        @FileProperty(name = "search_index")
        private Double searchIndex;

        @FileProperty(name = "exponent")
        private Double exponent;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getPlacement() {
            return placement;
        }

        public void setPlacement(String placement) {
            this.placement = placement;
        }

        public String getBrandName() {
            return brandName;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }

        public Double getSharePercentage() {
            return sharePercentage;
        }

        public void setSharePercentage(Double sharePercentage) {
            this.sharePercentage = sharePercentage;
        }

        public Long getSfr() {
            return sfr;
        }

        public void setSfr(Long sfr) {
            this.sfr = sfr;
        }

        public Double getSearchIndex() {
            return searchIndex;
        }

        public void setSearchIndex(Double searchIndex) {
            this.searchIndex = searchIndex;
        }

        public Double getExponent() {
            return exponent;
        }

        public void setExponent(Double exponent) {
            this.exponent = exponent;
        }

        public SovDataModel toSovDataModel() {
            final SovDataModel model = new SovDataModel();
            model.setDate(date);
            model.setKeyword(keyword);
            model.setSharePercentage(sharePercentage);
            model.setBrandName(brandName);
            model.setPlacement(placement);
            model.setSearchIndex(searchIndex);
            model.setSfr(sfr);
            model.setExponent(exponent);
            return model;
        }
    }

    public static class UnweightedBrandInputDataModel {

        @FileProperty(name = "datekey")
        private String date;

        @FileProperty(name = "keyword")
        private String keyword;

        @FileProperty(name = "placement")
        private String placement;

        @FileProperty(name = "brandname")
        private String brandName;

        @FileProperty(name = "sharepercentage")
        private Double sharePercentage;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getPlacement() {
            return placement;
        }

        public void setPlacement(String placement) {
            this.placement = placement;
        }

        public String getBrandName() {
            return brandName;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }

        public Double getSharePercentage() {
            return sharePercentage;
        }

        public void setSharePercentage(Double sharePercentage) {
            this.sharePercentage = sharePercentage;
        }

        public SovDataModel toSovDataModel() {
            final SovDataModel model = new SovDataModel();
            model.setDate(date);
            model.setKeyword(keyword);
            model.setSharePercentage(sharePercentage);
            model.setBrandName(brandName);
            model.setPlacement(placement);
            return model;
        }
    }

    public static class ASINInputDataModel {

        @FileProperty(name = "datekey")
        private String date;

        @FileProperty(name = "keyword")
        private String keyword;

        @FileProperty(name = "placement")
        private String placement;

        @FileProperty(name = "brandname")
        private String brandName;

        @FileProperty(name = "asin")
        private String asin;

        @FileProperty(name = "title")
        private String asinTitle;

        @FileProperty(name = "rank")
        private Long rank;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getKeyword() {
            return keyword;
        }

        public void setKeyword(String keyword) {
            this.keyword = keyword;
        }

        public String getPlacement() {
            return placement;
        }

        public void setPlacement(String placement) {
            this.placement = placement;
        }

        public String getBrandName() {
            return brandName;
        }

        public void setBrandName(String brandName) {
            this.brandName = brandName;
        }

        public String getAsin() {
            return asin;
        }

        public void setAsin(String asin) {
            this.asin = asin;
        }

        public String getAsinTitle() {
            return asinTitle;
        }

        public void setAsinTitle(String asinTitle) {
            this.asinTitle = asinTitle;
        }

        public Long getRank() {
            return rank;
        }

        public void setRank(Long rank) {
            this.rank = rank;
        }

        public SovDataModel toSovDataModel() {
            final SovDataModel model = new SovDataModel();
            model.setDate(date);
            model.setKeyword(keyword);
            model.setAsin(asin);
            model.setAsinTitle(asinTitle);
            model.setBrandName(brandName);
            model.setRank(rank);
            model.setPlacement(placement);
            return model;
        }
    }
}