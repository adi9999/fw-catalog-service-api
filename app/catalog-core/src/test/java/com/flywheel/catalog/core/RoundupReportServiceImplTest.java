package com.flywheel.catalog.core;

import com.flywheel.commons.country.CountryClient;
import com.flywheel.commons.currency.CurrencyExchangeClient;
import com.flywheel.commons.model.country.Country;
import com.flywheel.commons.model.country.CountryList;
import com.flywheel.commons.model.currency.CurrencyExchangeRate;

import com.flywheel.commons.currency.CurrencyConverter;
import com.flywheel.catalog.api.model.region.CountryModel;
import com.flywheel.catalog.api.model.roundup.CurrentVsPreviousModel;
import com.flywheel.catalog.api.model.roundup.DistributorViewMaxDatesModel;
import com.flywheel.catalog.api.repository.CountryRepository;
import com.flywheel.catalog.api.repository.RoundupAggBUsReportRepository;
import com.flywheel.catalog.api.repository.RoundupReportRepository;
import com.flywheel.catalog.api.service.RoundupReportService;
import com.flywheel.commons.datatype.*;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.filter.RoundupReportFilter;
import com.flywheel.commons.service.impl.RedshiftTransactionHandlerImpl;
import com.flywheel.commons.service.TransactionHandler;

import java.time.LocalDateTime;
import java.util.*;

import org.apache.commons.lang3.tuple.Pair;

import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.util.ReflectionTestUtils;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.Assert;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;



/**
 * @author nauzeb.akhtar
 */

@ContextConfiguration(classes = RoundupReportServiceImplTest.Context.class)
public class RoundupReportServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    RoundupReportService roundupReportService;

    @Autowired
    CurrencyConverter currencyConverter;

    @Autowired
    CountryClient countryClient;

    @Autowired
    CurrencyExchangeClient currencyExchangeClient;

    public static class Context {

        @Bean
        @Qualifier("RedshiftTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new RedshiftTransactionHandlerImpl();
        }

        @Bean
        public RoundupReportRepository RoundupReportRepository() {

            RoundupReportRepository repository = mock(RoundupReportRepository.class);

            Mockito.when(repository.generateTempTable(any(RoundupReportFilter.class))).thenReturn("temp12345");

            List<CurrentVsPreviousModel> currentVsPreviousModelList = getCurrenVsPreviousModelList();
            Mockito.when(repository.getReportMetricsForCurrentVsLast(any(RoundupReportFilter.class), any(String.class))).
                    thenReturn(currentVsPreviousModelList);

            List<CurrentVsPreviousModel> currentVsPreviousModelList1 = getFiscalYearAndMonthToDatesModel();
            Mockito.when(repository.getReportMetricsForFiscalAndMonthToDates(any(RoundupReportFilter.class), any(String.class))).
                    thenReturn(currentVsPreviousModelList1);

            List<CurrentVsPreviousModel> resultsCategory = getReportMetricBySegmentModel();
            Mockito.when(repository.getReportMetricsBySegment(any(RoundupReportFilter.class), any(String.class))).
                    thenReturn(resultsCategory);

            PaginationList<CurrentVsPreviousModel> currentVsPreviousModelListForByAsin = getReportMetricsByAsin();
            Mockito.when(repository.getReportMetricsByAsin(any(RoundupReportFilter.class), any(String.class))).
                    thenReturn(currentVsPreviousModelListForByAsin.getItems());

            return repository;
        }

        @Bean
        public RoundupAggBUsReportRepository RoundupReportAggBUsRepository() {

            RoundupAggBUsReportRepository repositoryAggBUs = mock(RoundupAggBUsReportRepository.class);

            Mockito.when(repositoryAggBUs.generateTempTable(any(RoundupReportFilter.class), any(String.class))).thenReturn("temp12345");

            List<CurrentVsPreviousModel> resultsAggBUs = getReportMetricBySegmentModel();
            Mockito.when(repositoryAggBUs.getDataByCategorySubCategorySegment(any(RoundupReportFilter.class), any(String.class), any(String.class))).
                    thenReturn(resultsAggBUs);

            List<CurrentVsPreviousModel> currentVsPreviousModelListForByAsin = getCurrenVsPreviousModelListForByAsin();
            Mockito.when(repositoryAggBUs.getDataByAsin(any(RoundupReportFilter.class), any(String.class), any(String.class))).
                    thenReturn(currentVsPreviousModelListForByAsin);

            List<CurrentVsPreviousModel> currentVsPreviousModelList = getCurrenVsPreviousModelListForAggBU();
            Mockito.when(repositoryAggBUs.getReportMetricsForCurrentVsLast(any(RoundupReportFilter.class), any(String.class))).
                    thenReturn(currentVsPreviousModelList);

            List<String> aggPlatform = Arrays.asList("testPlatform1", "testPlatform2", "testPlatform3");
            Mockito.when(repositoryAggBUs.getAggPlatform(any(String.class))).
                    thenReturn(aggPlatform);

            return repositoryAggBUs;
        }

        @Bean
        public RoundupReportService RoundupReportService() {
            return new RoundupReportServiceImpl();
        }

        @Bean
        private CountryRepository countryRepository() {
            CountryRepository repository = mock(CountryRepository.class);

            List<CountryModel> countryModelList = getCountries();
            Mockito.when(repository.findAll()).thenReturn(countryModelList);

            return repository;
        }

        @Bean
        CurrencyExchangeClient currencyExchangeClient() {
            CurrencyExchangeClient currencyExchangeClient = mock(CurrencyExchangeClient.class);

            CurrencyExchangeRate twoArgExchangeRate = new CurrencyExchangeRate("USD", "CAD", LocalDateTime.now(), 1.27);
            Mockito.when(currencyExchangeClient.getExchangeRate(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                    .thenReturn(twoArgExchangeRate);

            CurrencyExchangeRate threeArgExchangeRate = new CurrencyExchangeRate("USD", "CAD", LocalDateTime.now(), 1.30);
            Mockito.when(currencyExchangeClient.getExchangeRate(Mockito.anyString(), Mockito.anyString(), Mockito.any(LocalDateTime.class), Mockito.anyString()))
                    .thenReturn(threeArgExchangeRate);

            return currencyExchangeClient;
        }

        @Bean
        CountryClient countryClient() {
            CountryClient countryClient = mock(CountryClient.class);

            CountryList countryList = getCountryList();
            Mockito.when(countryClient.getCountryList(any(String.class))).thenReturn(countryList);

            return countryClient;
        }

        @Bean
        private CurrencyConverter currencyConverter() {

            return new CurrencyConverter();
        }

        
        private List<CurrentVsPreviousModel> getCurrenVsPreviousModelList() {
            List<CurrentVsPreviousModel> currentVsPreviousModelList = new ArrayList<>();

            CurrentVsPreviousModel currentVsPreviousModel = new CurrentVsPreviousModel();
            currentVsPreviousModel.setMonth(12);
            currentVsPreviousModel.setYear(2019);
            currentVsPreviousModel.setRevenue(119257.2);
            currentVsPreviousModel.setShippedCogs(103700.14);
            currentVsPreviousModel.setUnits(12003.0);
            currentVsPreviousModel.setCurrent(103700.00);
            currentVsPreviousModel.setAverageSellingPrice(9.94);

            currentVsPreviousModelList.add(currentVsPreviousModel);

            return currentVsPreviousModelList;
        }

        private List<CurrentVsPreviousModel> getCurrenVsPreviousModelListForAggBU() {
            List<CurrentVsPreviousModel> currentVsPreviousModelList = new ArrayList<>();

            CurrentVsPreviousModel currentVsPreviousModel1 = new CurrentVsPreviousModel();
            currentVsPreviousModel1.setMonth(4);
            currentVsPreviousModel1.setYear(2020);
            currentVsPreviousModel1.setRevenue(178981.17);
            currentVsPreviousModel1.setShippedCogs(176776.08);
            currentVsPreviousModel1.setUnits(20477.0);
            currentVsPreviousModel1.setCurrent(176776.08);
            currentVsPreviousModel1.setAverageSellingPrice(8.74);
            currentVsPreviousModel1.setCountryCode("US");

            currentVsPreviousModelList.add(currentVsPreviousModel1);

            CurrentVsPreviousModel currentVsPreviousModel2 = new CurrentVsPreviousModel();
            currentVsPreviousModel2.setMonth(4);
            currentVsPreviousModel2.setYear(2020);
            currentVsPreviousModel2.setRevenue(44156.0);
            currentVsPreviousModel2.setShippedCogs(32738.1);
            currentVsPreviousModel2.setUnits(2128.0);
            currentVsPreviousModel2.setCurrent(32738.1);
            currentVsPreviousModel2.setAverageSellingPrice(20.75);
            currentVsPreviousModel2.setCountryCode("CA");

            currentVsPreviousModelList.add(currentVsPreviousModel2);

            CurrentVsPreviousModel currentVsPreviousModel3 = new CurrentVsPreviousModel();
            currentVsPreviousModel3.setMonth(3);
            currentVsPreviousModel3.setYear(2020);
            currentVsPreviousModel3.setRevenue(173781.91);
            currentVsPreviousModel3.setShippedCogs(172918.77);
            currentVsPreviousModel3.setUnits(20018.0);
            currentVsPreviousModel3.setCurrent(172918.77);
            currentVsPreviousModel3.setAverageSellingPrice(8.68);
            currentVsPreviousModel3.setCountryCode("US");

            currentVsPreviousModelList.add(currentVsPreviousModel3);

            CurrentVsPreviousModel currentVsPreviousModel4 = new CurrentVsPreviousModel();
            currentVsPreviousModel4.setMonth(3);
            currentVsPreviousModel4.setYear(2020);
            currentVsPreviousModel4.setRevenue(16579.25);
            currentVsPreviousModel4.setShippedCogs(12311.37);
            currentVsPreviousModel4.setUnits(799.0);
            currentVsPreviousModel4.setCurrent(12311.37);
            currentVsPreviousModel4.setAverageSellingPrice(20.75);
            currentVsPreviousModel4.setCountryCode("CA");

            currentVsPreviousModelList.add(currentVsPreviousModel4);

            return currentVsPreviousModelList;
        }

        private List<CountryModel> getCountries() {
            List<CountryModel> countryModelList = new ArrayList<>();

            CountryModel country1 = new CountryModel();
            country1.setName("Canada");
            country1.setCode("CA");
            country1.setPlatForm("amazon.ca");
            country1.setCurrencySymbol("$");
            country1.setCurrencyCode("CAD");
            country1.setTimeZone("Canada/Pacific");
            country1.setActive(Boolean.TRUE);
            country1.setDeleted(Boolean.FALSE);
            country1.setId(5L);

            CountryModel country2 = new CountryModel();
            country2.setName("United States");
            country2.setCode("US");
            country2.setPlatForm("amazon.com");
            country2.setCurrencySymbol("$");
            country2.setCurrencyCode("USD");
            country2.setTimeZone("US/Pacific");
            country2.setActive(Boolean.TRUE);
            country2.setDeleted(Boolean.FALSE);
            country2.setId(1L);

            countryModelList.add(country1);
            countryModelList.add(country2);

            return countryModelList;
        }

        private CountryList getCountryList() {

            Country Country_ONE = new Country();
            Country_ONE.setCountryId(10L);
            Country_ONE.setCountryCode("US");
            Country_ONE.setCurrencyCode("USD");

            Country Country_TWO = new Country();
            Country_TWO.setCountryId(20L);
            Country_TWO.setCountryCode("CA");
            Country_TWO.setCurrencyCode("CAD");

            CountryList countryList = CountryList.build(Arrays.asList(Country_ONE, Country_TWO));
            return countryList;
        }

        private List<CurrentVsPreviousModel> getFiscalYearAndMonthToDatesModel() {
            List<CurrentVsPreviousModel> currentVsPreviousModelList = new ArrayList<>();

            CurrentVsPreviousModel currentVsPreviousModel1 = new CurrentVsPreviousModel();
            currentVsPreviousModel1.setRowKey("FYTD");
            currentVsPreviousModel1.setBusinessUnitId(0l);

            CurrentVsPreviousModel currentVsPreviousModel2 = new CurrentVsPreviousModel();
            currentVsPreviousModel2.setRowKey("MTD");
            currentVsPreviousModel2.setBusinessUnitId(0l);

            CurrentVsPreviousModel currentVsPreviousModel3 = new CurrentVsPreviousModel();
            currentVsPreviousModel3.setRowKey("LFYTD");
            currentVsPreviousModel3.setShippedCogs(90158.08);
            currentVsPreviousModel3.setUnits(10430.0);
            currentVsPreviousModel3.setCurrent(90158.08);
            currentVsPreviousModel3.setBusinessUnitId(0l);

            currentVsPreviousModelList.add(currentVsPreviousModel1);
            currentVsPreviousModelList.add(currentVsPreviousModel2);
            currentVsPreviousModelList.add(currentVsPreviousModel3);

            return currentVsPreviousModelList;
        }

        private List<CurrentVsPreviousModel> getReportMetricBySegmentModel() {
            List<CurrentVsPreviousModel> currentVsPreviousModelList = new ArrayList<>();

            CurrentVsPreviousModel categoryModel = new CurrentVsPreviousModel();
            categoryModel.setRowKey("LAST");
            categoryModel.setSegmentationValue("Meltable");
            categoryModel.setSegmentationType("fwcustomasinmetadata1");
            categoryModel.setShippedCogs(103700.14);
            categoryModel.setUnits(12003.0);
            categoryModel.setCurrent(103700.14);
            categoryModel.setSegmentationTypeId(1875L);
            categoryModel.setSegmentationValueId(4711L);


            CurrentVsPreviousModel subCategoryModel = new CurrentVsPreviousModel();
            subCategoryModel.setRowKey("LAST");
            subCategoryModel.setSegmentationValue("Chocolate");
            subCategoryModel.setSegmentationType("fwcustomasinmetadata2");
            subCategoryModel.setShippedCogs(103700.14);
            subCategoryModel.setUnits(12003.0);
            subCategoryModel.setCurrent(103700.14);
            subCategoryModel.setSegmentationTypeId(1877L);
            subCategoryModel.setSegmentationValueId(26334L);

            CurrentVsPreviousModel segmentModel = new CurrentVsPreviousModel();
            segmentModel.setRowKey("LAST");
            segmentModel.setSegmentationValue("Party");
            segmentModel.setSegmentationType("fwcustomasinmetadata3");
            segmentModel.setShippedCogs(103700.14);
            segmentModel.setUnits(12003.0);
            segmentModel.setCurrent(103700.14);
            segmentModel.setSegmentationTypeId(1876L);
            segmentModel.setSegmentationValueId(23657L);

            currentVsPreviousModelList.add(subCategoryModel);
            currentVsPreviousModelList.add(segmentModel);
            currentVsPreviousModelList.add(categoryModel);


            return currentVsPreviousModelList;
        }

        private List<CurrentVsPreviousModel> getCurrenVsPreviousModelListForByAsin() {
            List<CurrentVsPreviousModel> currentVsPreviousModelList = new ArrayList<>();

            CurrentVsPreviousModel currentVsPreviousModel = new CurrentVsPreviousModel();
            currentVsPreviousModel.setMonth(12);
            currentVsPreviousModel.setAsin("B07ZHKN8N3");
            currentVsPreviousModel.setAsinId(1466386L);
            currentVsPreviousModel.setAsinTitle("KIT KAT Sweet Cinnamon Miniatures 9 oz.");
            currentVsPreviousModel.setYear(2019);
            currentVsPreviousModel.setBusinessUnitName("Hersheys - US");
            currentVsPreviousModel.setBusinessUnitId(39L);
            currentVsPreviousModel.setRevenue(119257.2);
            currentVsPreviousModel.setShippedCogs(103700.14);
            currentVsPreviousModel.setUnits(12003.0);
            currentVsPreviousModel.setCurrent(103700.00);
            currentVsPreviousModel.setRowKey("LAST");
            currentVsPreviousModel.setPlatform("amazon.com");
            currentVsPreviousModel.setAverageSellingPrice(9.94);

            currentVsPreviousModelList.add(currentVsPreviousModel);

            return currentVsPreviousModelList;
        }

        private PaginationList<CurrentVsPreviousModel> getReportMetricsByAsin() {
            PaginationList<CurrentVsPreviousModel> currentVsPreviousModelList = new PaginationList<>();

            List<CurrentVsPreviousModel> items = new ArrayList<>();
            items.add(new CurrentVsPreviousModel() {{
                setAsin("B07PFF8J2P");
                setAsinTitle("Hershey's Nuggets Assorted Chocolate Candy, Bulk Party Bag, 31.5 Oz");
                setClientAccountName("Hersheys US");
                setBusinessUnitId(0L);
                setAsinId(750039L);
                setIsPriorityAsin(false);
                setRowKey("LAST");
                setCurrent(207400.28);
                setUnits(24006.0);
                setShippedCogs(207400.28);
            }});
            currentVsPreviousModelList.setItems(items);
            return currentVsPreviousModelList;
        }
    }

    @DataProvider
    public Object[] testDataProvider() {
        return new Object[]{
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.SUM);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("asin");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("asin");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("current");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.AVERAGE);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("current");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("asinTitle");
                            setOrderAscending(true);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("asinTitle");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.SUM);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("clientAccountName");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("clientAccountName");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("previous");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.AVERAGE);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("previous");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.BASIC);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("last");
                            setOrderAscending(true);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.BASIC);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("last");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.HYBRID);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.SUM);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("isPriorityAsin");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("isPriorityAsin");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("asinId");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.AVERAGE);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("asinId");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("iya");
                            setOrderAscending(true);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("iya");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.SUM);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("previousPercent");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("previousPercent");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("lastPercent");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.AVERAGE);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("lastPercent");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("changeFromLastYear");
                            setOrderAscending(true);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("changeFromLastYear");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("changeFromPreviousPeriod");
                            setOrderAscending(false);
                        }});
                    }
                },
                new RoundupReportFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(39l);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                    setPriorityAsinSegmentId(1662l);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.AVERAGE);
                    setObsoleteAsinTypeId(3829l);
                    setRequiresMtd(Boolean.FALSE);
                    setFytdStartDate("20210101");
                    setLfytdStartDate("20200101");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(50);
                        setOrderAttribute("changeFromPreviousPeriod");
                        setOrderAscending(true);
                    }});
                }},
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-11-29");
                        setEndDate("2020-12-26");
                        setBusinessUnitId(39l);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("businessUnitName");
                            setOrderAscending(true);
                        }});
                    }
                },
                new RoundupReportFilter() {
                    {
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-22");
                        setEndDate("2021-01-04");
                        setBusinessUnitId(39l);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                        setPriorityAsinSegmentId(1662l);
                        setMaxMonthlyDate("2020-12-01");
                        setMaxWeeklyDate("2020-12-20");
                        setMaxDailyDate("2020-12-31");
                        setIsLastWeekOrMonth(false);
                        setCalculationType(CalculationType.AVERAGE);
                        setObsoleteAsinTypeId(3829l);
                        setRequiresMtd(Boolean.FALSE);
                        setFytdStartDate("20210101");
                        setLfytdStartDate("20200101");
                        setPagingAttributes(new PagingAttributes() {{
                            setPage(1);
                            setPageSize(50);
                            setOrderAttribute("businessUnitName");
                            setOrderAscending(false);
                        }});
                    }
                }
        };
    }

    @DataProvider
    public Object[] testDataProviderForAggBUs() {
        return new Object[]{
                new RoundupReportFilter() {{
                    setCurrencyCode("USD");
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setReportingMetric(ReportingMetric.SHIPPED_COGS);
                    setDistributorView("Manufacturing");
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(191L);
                    setInterval(Interval.MONTHLY);
                    setAsinIds(new ArrayList<>());
                    setPriorityAsinSegmentId(23075L);
                    setMaxMonthlyDate("2020-12-01");
                    setIsLastWeekOrMonth(true);
                    setCalculationType(CalculationType.SUM);
                    setObsoleteAsinTypeId(5029L);
                    setRequiresMtd(Boolean.FALSE);
                }},
                new RoundupReportFilter() {
                    {
                        setCurrencyCode("USD");
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-01");
                        setEndDate("2020-12-31");
                        setBusinessUnitId(191L);
                        setInterval(Interval.WEEKLY);
                        setAsinIds(new ArrayList<>());
                        setPriorityAsinSegmentId(23075L);
                        setMaxMonthlyDate("2020-12-01");
                        setIsLastWeekOrMonth(true);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(5029L);
                        setRequiresMtd(Boolean.FALSE);
                    }
                },
                new RoundupReportFilter() {
                    {
                        setCurrencyCode("USD");
                        setClientAccountType(ClientAccountType.VENDOR);
                        setClientCategory(ClientAccountCategory.PREMIUM);
                        setReportingMetric(ReportingMetric.SHIPPED_COGS);
                        setDistributorView("Manufacturing");
                        setStartDate("2020-12-01");
                        setEndDate("2020-12-31");
                        setBusinessUnitId(191L);
                        setInterval(Interval.DAILY);
                        setAsinIds(new ArrayList<>());
                        setPriorityAsinSegmentId(23075L);
                        setMaxMonthlyDate("2020-12-01");
                        setIsLastWeekOrMonth(true);
                        setCalculationType(CalculationType.SUM);
                        setObsoleteAsinTypeId(5029L);
                        setRequiresMtd(Boolean.FALSE);
                    }
                }
        };
    }

    @Test(dataProvider = "testDataProvider")
    public void testGetTilesAndGraph(RoundupReportFilter filter) {

        Map<String, Object> data = roundupReportService.getTilesAndGraph(filter, "authToken");

        Assert.assertNotNull(data);

        Assert.assertEquals(data.size(), 4, "something is missing from tiles or graph data");

        Assert.assertEquals(data.containsKey("mtdAndFiscalWidget"), true, "mtdAndFiscalWidget is missing");
        Assert.assertEquals(data.containsKey("metricAndAspWidget"), true, "metricAndAspWidget is missing");
        Assert.assertEquals(data.containsKey("popWidget"), true, "popWidget is missing");
        Assert.assertEquals(data.containsKey("yoyWidget"), true, "yoyWidget is missing");

    }

    @Test(dataProvider = "testDataProvider")
    public void testGetReportMetricsBySegment(RoundupReportFilter filter) {


        Map<String, List<CurrentVsPreviousModel>> data = roundupReportService.getReportMetricsBySegment(filter);

        Assert.assertNotNull(data);

        Assert.assertEquals(data.size(), 3, "something is missing from metric by segment data");

        Assert.assertEquals(data.containsKey("category"), true, "category data is missing");
        Assert.assertEquals(data.containsKey("subCategory"), true, "subCategory data is missing");
        Assert.assertEquals(data.containsKey("segment"), true, "segment data is missing");
        Assert.assertEquals(data.get("category").size(), 1, "Category data is missing");
        Assert.assertEquals(data.get("subCategory").size(), 1, "Sub-Category data is missing");
        Assert.assertEquals(data.get("segment").size(), 1, "Segment data is missing");

    }

    @Test(dataProvider = "testDataProvider")
    public void testGetReportMetricsByCategorySubCategorySegment(RoundupReportFilter filter) {
        ReflectionTestUtils.setField(roundupReportService,"countryClient", countryClient );

        ReflectionTestUtils.setField(roundupReportService,"currencyExchangeClient", currencyExchangeClient );

        Map<String, List<CurrentVsPreviousModel>> data = roundupReportService.getDataByCategorySubCategorySegment(filter, "39, 191", "authToken");

        Assert.assertNotNull(data);

        Assert.assertEquals(data.size(), 3, "something is missing from metric by segment data");

        Assert.assertEquals(data.containsKey("category"), true, "category data is missing");
        Assert.assertEquals(data.containsKey("subCategory"), true, "subCategory data is missing");
        Assert.assertEquals(data.containsKey("segment"), true, "segment data is missing");
        Assert.assertEquals(data.get("category").size(), 1, "Category data is missing");
        Assert.assertEquals(data.get("subCategory").size(), 1, "Sub-Category data is missing");
        Assert.assertEquals(data.get("segment").size(), 1, "Segment data is missing");

    }

    @Test(dataProvider = "testDataProvider")
    public void testGetReportMetricsByAsin(RoundupReportFilter filter) {

        PaginationList<CurrentVsPreviousModel> data = roundupReportService.getReportMetricsByAsin(filter);

        Assert.assertNotNull(data);

        Assert.assertEquals(data.getItems().size(), 1, "something is missing from tiles or graph data");

        Assert.assertEquals(data.getItems().get(0).getAsin(), "B07PFF8J2P");
        Assert.assertEquals(data.getItems().get(0).getClientAccountName(), "Hersheys US");

    }

    @Test(dataProvider = "testDataProviderForAggBUs")
    public void getDataByAsin(RoundupReportFilter filter) {
        ReflectionTestUtils.setField(roundupReportService,"countryClient", countryClient );

        ReflectionTestUtils.setField(roundupReportService,"currencyExchangeClient", currencyExchangeClient );

        PagingAttributes pagingAttributes = new PagingAttributes();
        pagingAttributes.setPage(1);
        pagingAttributes.setPageSize(100);
        pagingAttributes.setOrderAttribute("current");
        pagingAttributes.setOrderAscending(true);

        filter.setPagingAttributes(pagingAttributes);

        PaginationList<CurrentVsPreviousModel> data = roundupReportService.getDataByAsin(filter, "39,191", "authToken");

        Assert.assertNotNull(data);

        Assert.assertEquals(data.getItems().size(), 1, "something is missing from tiles or graph data");

        Assert.assertEquals(data.getItems().get(0).getAsin(), "B07ZHKN8N3");
        Assert.assertEquals(data.getItems().get(0).getPlatform(), "amazon.com");

    }

    @DataProvider
    public Object[][] testDataProviderForAggBUGraph() {
        return new Object[][]{
                new Object[]{
                        new RoundupReportFilter() {{
                            setCurrencyCode("CAD");
                            setClientAccountType(ClientAccountType.VENDOR);
                            setClientCategory(ClientAccountCategory.PREMIUM);
                            setReportingMetric(ReportingMetric.SHIPPED_COGS);
                            setDistributorView("Manufacturing");
                            setStartDate("2020-04-01");
                            setEndDate("2020-04-30");
                            setBusinessUnitId(191l);
                            setInterval(Interval.MONTHLY);
                            setAsinIds(new ArrayList<Long>(Arrays.asList(750039L, 1196858L)));
                            setPriorityAsinSegmentId(1662l);
                            setMaxMonthlyDate("2020-05-01");
                            setIsLastWeekOrMonth(false);
                            setCalculationType(CalculationType.SUM);
                            setObsoleteAsinTypeId(3829l);
                            setRequiresMtd(Boolean.FALSE);
                            setSegmentationByNameFilters(new ArrayList<>());
                        }},
                        "39,191",
                        "Bearer eyJraWQiOiJIUVJDNWY5Rl9qUklzaFlrYWhIZVdZWjRkakUzdTRWSFBNaVlaM3lmbGdZIiwiYWxnIjoiUlMyNTYifQ.eyJ2ZXIiOjEsImp0aSI6IkFULlhKZS16Uy1XT2FFZVlDRFIyMkRlSkRLQ2ItMDMxX1dPZmNEOTRCRWxmcXMiLCJpc3MiOiJodHRwczovL2ZseXdoZWVsZGlnaXRhbC5va3RhLmNvbSIsImF1ZCI6Imh0dHBzOi8vZmx5d2hlZWxkaWdpdGFsLm9rdGEuY29tIiwic3ViIjoibmF1emViLmFraHRhckBzc2lkZWNpc2lvbnMuY29tIiwiaWF0IjoxNjEwMDA4ODc0LCJleHAiOjE2MTAwMTI0NzQsImNpZCI6IjBvYTlwZTFid3FHcW43NEpOMXQ3IiwidWlkIjoiMDB1ZzM4NjJoaWRvY3Z3RTgxdDciLCJzY3AiOlsib3BlbmlkIiwicHJvZmlsZSIsImVtYWlsIl19.dBH48IZo58MXo_1pJJyIxUYEykxRJU-f11hIEwLTKmb_NQ_r8AKmZH7mF96_ZQAZb1HeQZ54uYtxYQufpSVL5ESCxUJMAiSIpKLwJYBWX0LQepc7_fAuo1BgFmskRxxJyygjLRYCgqIHJ5lX1mQLuBm9PccTD4z23kLXuSO6hHuTs2P8EmoB8v3ntal28dpqEJF5Qx5QPv_6zidyS3D2taZxIHVWlLDUYVbNgJvOyRhfhM-_C-SarRfo9P1ZnWhUZexPaLwOmz7KtTYVPPfsrAqekg7uCg7jvDacAy9pzxQwF_E-kliPNYFXv6Do_5MstRh7ioUcwJ-jCJJZqzNoAQ"
                },
                new Object[]{
                        new RoundupReportFilter() {
                            {
                                setCurrencyCode("CAD");
                                setClientAccountType(ClientAccountType.VENDOR);
                                setClientCategory(ClientAccountCategory.PREMIUM);
                                setReportingMetric(ReportingMetric.SHIPPED_COGS);
                                setDistributorView("Manufacturing");
                                setStartDate("2020-11-29");
                                setEndDate("2020-12-26");
                                setBusinessUnitId(39l);
                                setInterval(Interval.WEEKLY);
                                setAsinIds(new ArrayList<Long>(Arrays.asList(750039L, 1196858L)));
                                setPriorityAsinSegmentId(1662l);
                                setMaxMonthlyDate("2020-12-01");
                                setMaxWeeklyDate("2020-12-20");
                                setIsLastWeekOrMonth(false);
                                setCalculationType(CalculationType.SUM);
                                setObsoleteAsinTypeId(3829l);
                                setRequiresMtd(Boolean.FALSE);
                                setFytdStartDate("20210101");
                                setLfytdStartDate("20200101");
                                setSegmentationByNameFilters(new ArrayList<>());
                            }
                        },
                        "39,191",
                        "Bearer eyJraWQiOiJIUVJDNWY5Rl9qUklzaFlrYWhIZVdZWjRkakUzdTRWSFBNaVlaM3lmbGdZIiwiYWxnIjoiUlMyNTYifQ.eyJ2ZXIiOjEsImp0aSI6IkFULlhKZS16Uy1XT2FFZVlDRFIyMkRlSkRLQ2ItMDMxX1dPZmNEOTRCRWxmcXMiLCJpc3MiOiJodHRwczovL2ZseXdoZWVsZGlnaXRhbC5va3RhLmNvbSIsImF1ZCI6Imh0dHBzOi8vZmx5d2hlZWxkaWdpdGFsLm9rdGEuY29tIiwic3ViIjoibmF1emViLmFraHRhckBzc2lkZWNpc2lvbnMuY29tIiwiaWF0IjoxNjEwMDA4ODc0LCJleHAiOjE2MTAwMTI0NzQsImNpZCI6IjBvYTlwZTFid3FHcW43NEpOMXQ3IiwidWlkIjoiMDB1ZzM4NjJoaWRvY3Z3RTgxdDciLCJzY3AiOlsib3BlbmlkIiwicHJvZmlsZSIsImVtYWlsIl19.dBH48IZo58MXo_1pJJyIxUYEykxRJU-f11hIEwLTKmb_NQ_r8AKmZH7mF96_ZQAZb1HeQZ54uYtxYQufpSVL5ESCxUJMAiSIpKLwJYBWX0LQepc7_fAuo1BgFmskRxxJyygjLRYCgqIHJ5lX1mQLuBm9PccTD4z23kLXuSO6hHuTs2P8EmoB8v3ntal28dpqEJF5Qx5QPv_6zidyS3D2taZxIHVWlLDUYVbNgJvOyRhfhM-_C-SarRfo9P1ZnWhUZexPaLwOmz7KtTYVPPfsrAqekg7uCg7jvDacAy9pzxQwF_E-kliPNYFXv6Do_5MstRh7ioUcwJ-jCJJZqzNoAQ"
                },
                new Object[]{
                        new RoundupReportFilter() {
                            {
                                setCurrencyCode("CAD");
                                setClientAccountType(ClientAccountType.VENDOR);
                                setClientCategory(ClientAccountCategory.PREMIUM);
                                setReportingMetric(ReportingMetric.SHIPPED_COGS);
                                setDistributorView("Manufacturing");
                                setStartDate("2020-12-22");
                                setEndDate("2021-01-04");
                                setBusinessUnitId(39l);
                                setInterval(Interval.DAILY);
                                setAsinIds(new ArrayList<Long>(Arrays.asList(750039L, 1196858L)));
                                setPriorityAsinSegmentId(1662l);
                                setMaxMonthlyDate("2020-12-01");
                                setMaxWeeklyDate("2020-12-20");
                                setMaxDailyDate("2020-12-31");
                                setIsLastWeekOrMonth(false);
                                setCalculationType(CalculationType.SUM);
                                setObsoleteAsinTypeId(3829l);
                                setRequiresMtd(Boolean.FALSE);
                                setFytdStartDate("20210101");
                                setLfytdStartDate("20200101");
                                setSegmentationByNameFilters(new ArrayList<>());
                            }
                        },
                        "39,191",
                        "Bearer eyJraWQiOiJIUVJDNWY5Rl9qUklzaFlrYWhIZVdZWjRkakUzdTRWSFBNaVlaM3lmbGdZIiwiYWxnIjoiUlMyNTYifQ.eyJ2ZXIiOjEsImp0aSI6IkFULlhKZS16Uy1XT2FFZVlDRFIyMkRlSkRLQ2ItMDMxX1dPZmNEOTRCRWxmcXMiLCJpc3MiOiJodHRwczovL2ZseXdoZWVsZGlnaXRhbC5va3RhLmNvbSIsImF1ZCI6Imh0dHBzOi8vZmx5d2hlZWxkaWdpdGFsLm9rdGEuY29tIiwic3ViIjoibmF1emViLmFraHRhckBzc2lkZWNpc2lvbnMuY29tIiwiaWF0IjoxNjEwMDA4ODc0LCJleHAiOjE2MTAwMTI0NzQsImNpZCI6IjBvYTlwZTFid3FHcW43NEpOMXQ3IiwidWlkIjoiMDB1ZzM4NjJoaWRvY3Z3RTgxdDciLCJzY3AiOlsib3BlbmlkIiwicHJvZmlsZSIsImVtYWlsIl19.dBH48IZo58MXo_1pJJyIxUYEykxRJU-f11hIEwLTKmb_NQ_r8AKmZH7mF96_ZQAZb1HeQZ54uYtxYQufpSVL5ESCxUJMAiSIpKLwJYBWX0LQepc7_fAuo1BgFmskRxxJyygjLRYCgqIHJ5lX1mQLuBm9PccTD4z23kLXuSO6hHuTs2P8EmoB8v3ntal28dpqEJF5Qx5QPv_6zidyS3D2taZxIHVWlLDUYVbNgJvOyRhfhM-_C-SarRfo9P1ZnWhUZexPaLwOmz7KtTYVPPfsrAqekg7uCg7jvDacAy9pzxQwF_E-kliPNYFXv6Do_5MstRh7ioUcwJ-jCJJZqzNoAQ"
                },
                new Object[]{
                        new RoundupReportFilter() {{
                            setClientAccountType(ClientAccountType.VENDOR);
                            setClientCategory(ClientAccountCategory.PREMIUM);
                            setReportingMetric(ReportingMetric.SHIPPED_COGS);
                            setDistributorView("Manufacturing");
                            setStartDate("2020-12-01");
                            setEndDate("2020-12-31");
                            setBusinessUnitId(39l);
                            setInterval(Interval.MONTHLY);
                            setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                            setPriorityAsinSegmentId(1662l);
                            setMaxMonthlyDate("2020-12-01");
                            setIsLastWeekOrMonth(true);
                            setCalculationType(CalculationType.SUM);
                            setObsoleteAsinTypeId(3829l);
                            setRequiresMtd(Boolean.FALSE);
                            setFytdStartDate("20210101");
                            setLfytdStartDate("20200101");
                        }},
                        "39,191",
                        "Bearer eyJraWQiOiJIUVJDNWY5Rl9qUklzaFlrYWhIZVdZWjRkakUzdTRWSFBNaVlaM3lmbGdZIiwiYWxnIjoiUlMyNTYifQ.eyJ2ZXIiOjEsImp0aSI6IkFULlhKZS16Uy1XT2FFZVlDRFIyMkRlSkRLQ2ItMDMxX1dPZmNEOTRCRWxmcXMiLCJpc3MiOiJodHRwczovL2ZseXdoZWVsZGlnaXRhbC5va3RhLmNvbSIsImF1ZCI6Imh0dHBzOi8vZmx5d2hlZWxkaWdpdGFsLm9rdGEuY29tIiwic3ViIjoibmF1emViLmFraHRhckBzc2lkZWNpc2lvbnMuY29tIiwiaWF0IjoxNjEwMDA4ODc0LCJleHAiOjE2MTAwMTI0NzQsImNpZCI6IjBvYTlwZTFid3FHcW43NEpOMXQ3IiwidWlkIjoiMDB1ZzM4NjJoaWRvY3Z3RTgxdDciLCJzY3AiOlsib3BlbmlkIiwicHJvZmlsZSIsImVtYWlsIl19.dBH48IZo58MXo_1pJJyIxUYEykxRJU-f11hIEwLTKmb_NQ_r8AKmZH7mF96_ZQAZb1HeQZ54uYtxYQufpSVL5ESCxUJMAiSIpKLwJYBWX0LQepc7_fAuo1BgFmskRxxJyygjLRYCgqIHJ5lX1mQLuBm9PccTD4z23kLXuSO6hHuTs2P8EmoB8v3ntal28dpqEJF5Qx5QPv_6zidyS3D2taZxIHVWlLDUYVbNgJvOyRhfhM-_C-SarRfo9P1ZnWhUZexPaLwOmz7KtTYVPPfsrAqekg7uCg7jvDacAy9pzxQwF_E-kliPNYFXv6Do_5MstRh7ioUcwJ-jCJJZqzNoAQ"
                },
                new Object[]{
                        new RoundupReportFilter() {
                            {
                                setClientAccountType(ClientAccountType.VENDOR);
                                setClientCategory(ClientAccountCategory.PREMIUM);
                                setReportingMetric(ReportingMetric.SHIPPED_COGS);
                                setDistributorView("Manufacturing");
                                setStartDate("2020-11-29");
                                setEndDate("2020-12-26");
                                setBusinessUnitId(39l);
                                setInterval(Interval.WEEKLY);
                                setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                                setPriorityAsinSegmentId(1662l);
                                setMaxMonthlyDate("2020-12-01");
                                setMaxWeeklyDate("2020-12-20");
                                setIsLastWeekOrMonth(true);
                                setCalculationType(CalculationType.SUM);
                                setObsoleteAsinTypeId(3829l);
                                setRequiresMtd(Boolean.FALSE);
                                setFytdStartDate("20210101");
                                setLfytdStartDate("20200101");
                            }
                        },
                        "39,191",
                        "Bearer eyJraWQiOiJIUVJDNWY5Rl9qUklzaFlrYWhIZVdZWjRkakUzdTRWSFBNaVlaM3lmbGdZIiwiYWxnIjoiUlMyNTYifQ.eyJ2ZXIiOjEsImp0aSI6IkFULlhKZS16Uy1XT2FFZVlDRFIyMkRlSkRLQ2ItMDMxX1dPZmNEOTRCRWxmcXMiLCJpc3MiOiJodHRwczovL2ZseXdoZWVsZGlnaXRhbC5va3RhLmNvbSIsImF1ZCI6Imh0dHBzOi8vZmx5d2hlZWxkaWdpdGFsLm9rdGEuY29tIiwic3ViIjoibmF1emViLmFraHRhckBzc2lkZWNpc2lvbnMuY29tIiwiaWF0IjoxNjEwMDA4ODc0LCJleHAiOjE2MTAwMTI0NzQsImNpZCI6IjBvYTlwZTFid3FHcW43NEpOMXQ3IiwidWlkIjoiMDB1ZzM4NjJoaWRvY3Z3RTgxdDciLCJzY3AiOlsib3BlbmlkIiwicHJvZmlsZSIsImVtYWlsIl19.dBH48IZo58MXo_1pJJyIxUYEykxRJU-f11hIEwLTKmb_NQ_r8AKmZH7mF96_ZQAZb1HeQZ54uYtxYQufpSVL5ESCxUJMAiSIpKLwJYBWX0LQepc7_fAuo1BgFmskRxxJyygjLRYCgqIHJ5lX1mQLuBm9PccTD4z23kLXuSO6hHuTs2P8EmoB8v3ntal28dpqEJF5Qx5QPv_6zidyS3D2taZxIHVWlLDUYVbNgJvOyRhfhM-_C-SarRfo9P1ZnWhUZexPaLwOmz7KtTYVPPfsrAqekg7uCg7jvDacAy9pzxQwF_E-kliPNYFXv6Do_5MstRh7ioUcwJ-jCJJZqzNoAQ"
                },
                new Object[]{
                        new RoundupReportFilter() {
                            {
                                setClientAccountType(ClientAccountType.VENDOR);
                                setClientCategory(ClientAccountCategory.PREMIUM);
                                setReportingMetric(ReportingMetric.SHIPPED_COGS);
                                setDistributorView("Manufacturing");
                                setStartDate("2020-12-22");
                                setEndDate("2021-01-04");
                                setBusinessUnitId(39l);
                                setInterval(Interval.DAILY);
                                setAsinIds(new ArrayList<Long>(Arrays.asList(750039L)));
                                setPriorityAsinSegmentId(1662l);
                                setMaxMonthlyDate("2020-12-01");
                                setMaxWeeklyDate("2020-12-20");
                                setMaxDailyDate("2020-12-31");
                                setIsLastWeekOrMonth(true);
                                setCalculationType(CalculationType.SUM);
                                setObsoleteAsinTypeId(3829l);
                                setRequiresMtd(Boolean.FALSE);
                                setFytdStartDate("20210101");
                                setLfytdStartDate("20200101");
                            }
                        },
                        "39,191",
                        "Bearer eyJraWQiOiJIUVJDNWY5Rl9qUklzaFlrYWhIZVdZWjRkakUzdTRWSFBNaVlaM3lmbGdZIiwiYWxnIjoiUlMyNTYifQ.eyJ2ZXIiOjEsImp0aSI6IkFULlhKZS16Uy1XT2FFZVlDRFIyMkRlSkRLQ2ItMDMxX1dPZmNEOTRCRWxmcXMiLCJpc3MiOiJodHRwczovL2ZseXdoZWVsZGlnaXRhbC5va3RhLmNvbSIsImF1ZCI6Imh0dHBzOi8vZmx5d2hlZWxkaWdpdGFsLm9rdGEuY29tIiwic3ViIjoibmF1emViLmFraHRhckBzc2lkZWNpc2lvbnMuY29tIiwiaWF0IjoxNjEwMDA4ODc0LCJleHAiOjE2MTAwMTI0NzQsImNpZCI6IjBvYTlwZTFid3FHcW43NEpOMXQ3IiwidWlkIjoiMDB1ZzM4NjJoaWRvY3Z3RTgxdDciLCJzY3AiOlsib3BlbmlkIiwicHJvZmlsZSIsImVtYWlsIl19.dBH48IZo58MXo_1pJJyIxUYEykxRJU-f11hIEwLTKmb_NQ_r8AKmZH7mF96_ZQAZb1HeQZ54uYtxYQufpSVL5ESCxUJMAiSIpKLwJYBWX0LQepc7_fAuo1BgFmskRxxJyygjLRYCgqIHJ5lX1mQLuBm9PccTD4z23kLXuSO6hHuTs2P8EmoB8v3ntal28dpqEJF5Qx5QPv_6zidyS3D2taZxIHVWlLDUYVbNgJvOyRhfhM-_C-SarRfo9P1ZnWhUZexPaLwOmz7KtTYVPPfsrAqekg7uCg7jvDacAy9pzxQwF_E-kliPNYFXv6Do_5MstRh7ioUcwJ-jCJJZqzNoAQ"
                }
        };
    }

    @Test(dataProvider = "testDataProviderForAggBUGraph")
    public void testDataProviderForAggBUGraph(RoundupReportFilter filter, String aggBUIds, String authToken) throws NoSuchFieldException {
        ReflectionTestUtils.setField(roundupReportService,"countryClient", countryClient );

        ReflectionTestUtils.setField(roundupReportService,"currencyExchangeClient", currencyExchangeClient );

        Pair<List<CurrentVsPreviousModel>, List<CurrentVsPreviousModel>> data = roundupReportService.retrieveYoyAndPopGraphData(filter, aggBUIds, authToken);

        Assert.assertNotNull(data);

        Assert.assertEquals(data.getKey().size(), data.getValue().size(), "Pair should contain equal number of key and value");

    }

    @Test(dataProvider = "testDataProvider")
    public void testGetSummaryWidgets(RoundupReportFilter filter) {

        Map<String, Object> data = roundupReportService.getSummaryWidgets(filter);

        Assert.assertNotNull(data);


        Assert.assertEquals(data.size(), 2, "something is missing from tiles or graph data");

        Assert.assertEquals(data.containsKey("mtdAndFiscalWidget"), true, "mtdAndFiscalWidget is missing");
        Assert.assertEquals(data.containsKey("metricAndAspWidget"), true, "metricAndAspWidget is missing");


    }

    @Test
    public void testGetAggPlatform() {

        List<String> data= roundupReportService.getAggPlatform("39");

        Assert.assertNotNull(data);


        Assert.assertEquals(data.size(), 3, "Something returned from repository is missing");

        Assert.assertEquals(data.contains("testPlatform1"), true, "testPlatform1 is missing");
        Assert.assertEquals(data.contains("testPlatform2"), true, "testPlatform2 is missing");
        Assert.assertEquals(data.contains("testPlatform3"), true, "testPlatform3 is missing");


    }

    @Test(dataProvider = "testDataProviderForAggBUs")
    public void testGetMaxDatesWithKey(RoundupReportFilter filter){
        Map<String, String> result = roundupReportService.getMaxDatesWithKey(filter);
        Assert.assertNotNull(result);
        Assert.assertEquals(result.size(),2);
        Assert.assertTrue(result.containsKey("weekly"));
        Assert.assertTrue(result.containsKey("monthly"));
    }

    @Test
    public void testGetDistributorViewMaxDates() {
        List<DistributorViewMaxDatesModel> result = roundupReportService.getDistributorViewMaxDates(new RoundupReportFilter());
        Assert.assertNotNull(result);
        Assert.assertEquals(result.size(),0);
    }

    @Test
    public void testGetDistributorViewMaxDatesWithAggBUIds() {
        List<DistributorViewMaxDatesModel> result = roundupReportService.getDistributorViewMaxDates(new RoundupReportFilter(), "");
        Assert.assertNotNull(result);
        Assert.assertEquals(result.size(),0);
    }

    @Test
    public void testGetPlatform() {
        List<String> result = roundupReportService.getPlatform(0L);
        Assert.assertNotNull(result);
        Assert.assertEquals(result.size(),0);
    }

}