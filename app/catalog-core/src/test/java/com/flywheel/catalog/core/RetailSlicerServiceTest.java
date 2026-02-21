package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.slicer.SlicerAggregateResponseModel;
import com.flywheel.catalog.api.model.slicer.SlicerAsinGroupValuesModel;
import com.flywheel.catalog.api.model.slicer.SlicerDataModel;
import com.flywheel.catalog.api.model.summarytable.SummaryTableModel;
import com.flywheel.catalog.api.repository.RetailSlicerRepository;
import com.flywheel.catalog.api.service.RetailSlicerService;
import com.flywheel.commons.datatype.*;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.filter.RetailSlicerFilter;
import com.flywheel.commons.filter.RetailSummaryFilter;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.MySqlTransactionHandlerImpl;
import com.flywheel.commons.service.impl.RedshiftTransactionHandlerImpl;
import org.apache.commons.lang3.tuple.Pair;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;

/**
 * @author abdullah aziz
 */

@ContextConfiguration(classes = RetailSlicerServiceTest.Context.class)
public class RetailSlicerServiceTest extends AbstractTestNGSpringContextTests {
    @Autowired
    RetailSlicerService retailSlicerService;

    public static class Context {

        @Bean
        @Qualifier("RedshiftTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new RedshiftTransactionHandlerImpl();
        }

        @MockBean
        private RetailSlicerRepository retailSlicerRepository;

        @Bean
        public RetailSlicerService RetailSlicerService() {
            RetailSlicerServiceImpl retailSlicerService = new RetailSlicerServiceImpl();
            return retailSlicerService;
        }
    }

    @Autowired
    private RetailSlicerRepository repository;

    @DataProvider
    public Object[] testSlicerDataByCategory() {
        return new Object[]{
                new RetailSlicerFilter() {{
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("lwCogs");
                    }});
                    setInterval(Interval.WEEKLY);
                    setRequiresAsinLevel(false);
                    setMetric(RetailSlicerMetric.SHIPPED_COGS);
                    setStartDate("2020-10-18");
                    setEndDate("2021-01-16");
                    setBusinessUnitId(26L);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setClientAccountType(ClientAccountType.VENDOR);
                    setSegmentationFilters(new ArrayList<>());
                    setObsoleteAsinTypeId(3820L);
                    setViewById(124L);
                    setDistributorView("Manufacturing");
                }}

        };
    }

    @DataProvider
    public Object[] testSlicerDataByDistributorView() {
        return new Object[]{
                new RetailSlicerFilter() {{
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("lwCogs");
                    }});
                    setInterval(Interval.WEEKLY);
                    setRequiresAsinLevel(false);
                    setMetric(RetailSlicerMetric.SHIPPED_COGS);
                    setStartDate("2020-10-18");
                    setEndDate("2021-01-16");
                    setBusinessUnitId(26L);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setClientAccountType(ClientAccountType.VENDOR);
                    setSegmentationFilters(new ArrayList<>());
                    setObsoleteAsinTypeId(3820L);
                    setViewById(-1L);
                    setDistributorView("Manufacturing");
                    setSliceBy(SliceType.BY_DISTRIBUTOR_VIEW);
                    setViewByName("-1");

                }}
        };
    }

    @DataProvider
    public Object[] testSlicerDataByBusinessUnit() {
        return new Object[]{
                new RetailSlicerFilter() {{
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("lwCogs");
                    }});
                    setInterval(Interval.WEEKLY);
                    setRequiresAsinLevel(false);
                    setMetric(RetailSlicerMetric.SHIPPED_COGS);
                    setStartDate("2020-10-18");
                    setEndDate("2021-01-16");
                    setBusinessUnitId(26L);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setClientAccountType(ClientAccountType.VENDOR);
                    setSegmentationFilters(new ArrayList<>());
                    setObsoleteAsinTypeId(3820L);
                    setViewById(-5L);
                    setDistributorView("Manufacturing");
                    setSliceBy(SliceType.BY_BUSINESS_UNIT);
                    setViewByName("-5");

                }}
        };
    }

    @DataProvider
    public Object[] testSlicerDataByASIN() {
        return new Object[]{
                new RetailSlicerFilter() {{
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("lwCogs");
                    }});
                    setInterval(Interval.WEEKLY);
                    setRequiresAsinLevel(false);
                    setMetric(RetailSlicerMetric.SHIPPED_COGS);
                    setStartDate("2020-10-18");
                    setEndDate("2021-01-16");
                    setBusinessUnitId(26L);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setClientAccountType(ClientAccountType.VENDOR);
                    setSegmentationFilters(new ArrayList<>());
                    setObsoleteAsinTypeId(3820L);
                    setViewById(-2L);
                    setDistributorView("Manufacturing");
                    ArrayList asins = new ArrayList();
                    asins.add(314850L);
                    setAsinIds(asins);
                }}

        };
    }

    @DataProvider
    public Object[] testSummaryDate() {
        return new Object[]{
                new RetailSummaryFilter() {{
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("lwCogs");
                    }});
                    setInterval(Interval.WEEKLY);
                    setRequiresAsinLevel(false);
                    setMetric(RetailSlicerMetric.SHIPPED_COGS);
                    setStartDate("2020-10-18");
                    setEndDate("2021-01-16");
                    setBusinessUnitId(26L);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setClientAccountType(ClientAccountType.VENDOR);
                    setSegmentationFilters(new ArrayList<>());
                    setObsoleteAsinTypeId(3820L);
                    setViewById(-5L);
                    setDistributorView("Manufacturing");
                    setSliceBy(SliceType.BY_SEGMENTATION);
                    setViewByName("-5");

                }}
        };
    }

    @BeforeClass
    public void setUp() {

        List<SlicerDataModel> slicerDataModels = getSlicerData();
        Pair<Long, List<SlicerDataModel>> countAndRecords = getSlicerDataModelPair();

        Mockito.when(repository.getAggregatedMetricDataByFilter(any())).thenReturn(slicerDataModels);
        Mockito.when(repository.getAggregatedMetricDataByFilterAggBU(any(),any())).thenReturn(slicerDataModels);
        Mockito.when(repository.getAggregatedAsinDataByFilterAggBU(any(),any())).thenReturn(countAndRecords);
        Mockito.when(repository.getAggregatedAsinDataByFilter(any())).thenReturn(countAndRecords);
        Mockito.when(repository.getRetailSummaryTableData((any()))).thenReturn(getSummaryData());
        Mockito.when(repository.getRetailSummaryTableDataAggBU(any(),any())).thenReturn(getSummaryData());

    }

    private List<SlicerDataModel> getSlicerData() {
        List<SlicerDataModel> slicerList = new ArrayList<>();
        SlicerDataModel model1 = new SlicerDataModel();
        model1.setDateKey("2020-09-01");
        model1.setSegmentationValueId(6687L);
        model1.setSegmentationValue("IBG");
        model1.setPercentage(15.4000);
        model1.setValue(4897651.91000);
        model1.setDistributorView("Manufacturing");
        model1.setAsin("B000J07BRQ");
        model1.setBusinessUnitId(26L);
        slicerList.add(model1);

        SlicerDataModel model2 = new SlicerDataModel();
        model2.setDateKey("2020-07-01");
        model2.setSegmentationValueId(25147L);
        model2.setSegmentationValue("Furnace");
        model2.setPercentage(21.9700);
        model2.setValue(7586289.28000);
        model2.setDistributorView("Sourcing");
        model2.setAsin("B073XR4X72");
        model2.setBusinessUnitId(191L);
        slicerList.add(model2);

        return slicerList;
    }

    private List<SummaryTableModel> getSummaryData() {
        List<SummaryTableModel> summaryTableModels = new ArrayList<>();
        SummaryTableModel model1 = new SummaryTableModel();
        model1.setSegmentationValueId(6687L);
        model1.setGroupBy("segmentation");
        model1.setCpc(1.2);
        model1.setCpa(1.4);
        model1.setAverageSellingPrice(50.0);
        model1.setBusinessUnitId(26L);
        summaryTableModels.add(model1);

        SummaryTableModel model2 = new SummaryTableModel();
        model2.setSegmentationValueId(25147L);
        model2.setBusinessUnitId(191L);
        model2.setGroupBy("segmentation");
        model2.setCpc(1.2);
        model2.setCpa(1.4);
        model2.setAverageSellingPrice(50.0);
        model2.setBusinessUnitId(191L);
        summaryTableModels.add(model2);

        return summaryTableModels;
    }

    private Pair<Long, List<SlicerDataModel>> getSlicerDataModelPair() {

        List<SlicerDataModel> slicerList = new ArrayList<>();

        Map<String, Double> dateValues = new HashMap<>();
        dateValues.put("2020-07-01",0.0);

        SlicerDataModel model1 = new SlicerDataModel();
        model1.setDateKey("2020-09-01");
        model1.setSegmentationValueId(6687L);
        model1.setSegmentationValue("IBG");
        model1.setPercentage(15.4000);
        model1.setValue(4897651.91000);
        model1.setDistributorView("Manufacturing");
        model1.setAsin("B000J07BRQ");
        model1.setDateValues(dateValues);
        slicerList.add(model1);

        SlicerDataModel model2 = new SlicerDataModel();
        model2.setDateKey("2020-07-01");
        model2.setSegmentationValueId(25147L);
        model2.setSegmentationValue("Furnace");
        model2.setPercentage(21.9700);
        model2.setValue(7586289.28000);
        model2.setDateValues(dateValues);
        model2.setDistributorView("Sourcing");
        model2.setAsin("B073XR4X72");
        slicerList.add(model2);

        return Pair.of(2L, slicerList);
    }

    @Test(dataProvider = "testSlicerDataByCategory")
    public void testGetSegmentAggregatedDataByCategory(RetailSlicerFilter filter) {
        SlicerAggregateResponseModel response = retailSlicerService.getSegmentAggregatedData(filter);

        Assert.assertEquals(response.getSlicerData().get(0).getSegmentationValue(), "IBG", "wrong value");
        Assert.assertEquals(response.getSlicerData().get(1).getSegmentationValue(), "Furnace", "wrong value");
        Assert.assertEquals(java.util.Optional.ofNullable(response.getSlicerData().get(0).getSegmentationValueId()), java.util.Optional.ofNullable(6687L), "wrong value Id");
        Assert.assertEquals(java.util.Optional.ofNullable(response.getSlicerData().get(1).getSegmentationValueId()), java.util.Optional.ofNullable(25147L), "wrong value Id");
        runTests(response);
    }

    @Test(dataProvider = "testSlicerDataByDistributorView")
    public void testGetSegmentAggregatedDataByDistributorView(RetailSlicerFilter filter) {
        SlicerAggregateResponseModel response = retailSlicerService.getSegmentAggregatedData(filter);

//        Assert.assertEquals(response.getSlicerData().get(0).getDistributorView(), "Manufacturing", "wrong distributor view");
//        Assert.assertEquals(response.getSlicerData().get(1).getDistributorView(), "Sourcing", "wrong distributor view");
        runTests(response);
    }

    @Test(dataProvider = "testSlicerDataByASIN")
    public void testGetSegmentAggregatedDataByASIN(RetailSlicerFilter filter) {
        SlicerAggregateResponseModel response = retailSlicerService.getSegmentAggregatedData(filter);
        Assert.assertEquals(response.getSlicerData().get(0).getAsin(), "B000J07BRQ", "wrong ASIN");
        Assert.assertEquals(response.getSlicerData().get(1).getAsin(), "B073XR4X72", "wrong ASIN");
        runTests(response);
    }

    public void runTests(SlicerAggregateResponseModel response) {
        Assert.assertNotNull(response);
        Assert.assertEquals(response.getDateKeys().get(0), "2020-07-01", "wrong date");
        Assert.assertEquals(response.getDateKeys().get(1), "2020-09-01", "wrong date");
        Assert.assertEquals(response.getSlicerData().get(0).getData().get(1).getPercentage(), 15.4000, "wrong percentage");
        Assert.assertEquals(response.getSlicerData().get(0).getData().get(1).getValue(), 4897651.91000, "wrong value");
        Assert.assertEquals(response.getSlicerData().get(1).getData().get(0).getPercentage(), 21.9700, "wrong percentage");
        Assert.assertEquals(response.getSlicerData().get(1).getData().get(0).getValue(), 7586289.28000, "wrong value");

    }

    @Test(dataProvider = "testSlicerDataByDistributorView")
    public void getPaginatedAsinDataByFilterTest(RetailSlicerFilter filter) {

        PaginationList<SlicerAsinGroupValuesModel> paginationList = retailSlicerService.getPaginatedAsinDataByFilter(filter);

        Assert.assertNotNull(paginationList);

        Assert.assertEquals(paginationList.getItems().size(), 2, "something is missing from data");

        Assert.assertEquals(paginationList.getItems().get(0).getAsin(), "B000J07BRQ");
        Assert.assertEquals(paginationList.getItems().get(1).getAsin(), "B073XR4X72");

    }

    @Test(dataProvider = "testSlicerDataByDistributorView")
    public void getPaginatedAsinDataByFilterAggBUTest(RetailSlicerFilter filter) {

        PaginationList<SlicerAsinGroupValuesModel> paginationList = retailSlicerService.getPaginatedAsinDataByFilterAggBU(filter,"26,191");

        Assert.assertNotNull(paginationList);

        Assert.assertEquals(paginationList.getItems().size(), 2, "something is missing from data");

        Assert.assertEquals(paginationList.getItems().get(0).getAsin(), "B000J07BRQ");
        Assert.assertEquals(paginationList.getItems().get(1).getAsin(), "B073XR4X72");

    }

    @Test(dataProvider = "testSlicerDataByCategory")
    public void testGetSegmentAggregatedDataAggBUByCategory(RetailSlicerFilter filter) {
        SlicerAggregateResponseModel response = retailSlicerService.getSegmentAggregatedDataAggBU(filter,"26,191");

        Assert.assertEquals(response.getSlicerData().get(0).getSegmentationValue(), "IBG", "wrong value");
        Assert.assertEquals(response.getSlicerData().get(1).getSegmentationValue(), "Furnace", "wrong value");
        Assert.assertEquals(java.util.Optional.ofNullable(response.getSlicerData().get(0).getSegmentationValueId()), java.util.Optional.ofNullable(6687L), "wrong value Id");
        Assert.assertEquals(java.util.Optional.ofNullable(response.getSlicerData().get(1).getSegmentationValueId()), java.util.Optional.ofNullable(25147L), "wrong value Id");
        runTests(response);
    }

    @Test(dataProvider = "testSlicerDataByDistributorView")
    public void testGetSegmentAggregatedDataAggBUByDistributorView(RetailSlicerFilter filter) {
        SlicerAggregateResponseModel response = retailSlicerService.getSegmentAggregatedDataAggBU(filter,"26,191");

        Assert.assertEquals(response.getSlicerData().get(0).getDistributorView(), "Manufacturing", "wrong distributor view");
        Assert.assertEquals(response.getSlicerData().get(1).getDistributorView(), "Sourcing", "wrong distributor view");
        runTests(response);
    }

    @Test(dataProvider = "testSlicerDataByASIN")
    public void testGetSegmentAggregatedDataAggBUByASIN(RetailSlicerFilter filter) {
        SlicerAggregateResponseModel response = retailSlicerService.getSegmentAggregatedDataAggBU(filter,"26,191");
        Assert.assertEquals(response.getSlicerData().get(0).getAsin(), "B000J07BRQ", "wrong ASIN");
        Assert.assertEquals(response.getSlicerData().get(1).getAsin(), "B073XR4X72", "wrong ASIN");
        runTests(response);
    }

    @Test(dataProvider = "testSlicerDataByBusinessUnit")
    public void testGetSegmentAggregatedDataAggBUByBusinessUnit(RetailSlicerFilter filter) {
        SlicerAggregateResponseModel response = retailSlicerService.getSegmentAggregatedDataAggBU(filter,"26,191");
        Assert.assertEquals(response.getSlicerData().get(0).getBusinessUnitId(), 26L, "wrong businessUnit");
        Assert.assertEquals(response.getSlicerData().get(1).getBusinessUnitId(), 191L, "wrong businessUnit");
        runTests(response);
    }

    @Test(dataProvider = "testSummaryDate")
    public void testGetRetailSummaryTableData(RetailSummaryFilter filter) {
        List<SummaryTableModel> response = retailSlicerService.getRetailSummaryTableData(filter);
        Assert.assertEquals(response.get(0).getBusinessUnitId(), 26L, "wrong businessUnit");
        Assert.assertEquals(response.get(1).getBusinessUnitId(), 191L, "wrong businessUnit");
    }

    @Test(dataProvider = "testSummaryDate")
    public void testGetRetailSummaryTableAggBUData(RetailSummaryFilter filter) {
        List<SummaryTableModel> response = retailSlicerService.getRetailSummaryTableDataAggBU(filter,"26,191");
        Assert.assertEquals(response.get(0).getBusinessUnitId(), 26L, "wrong businessUnit");
        Assert.assertEquals(response.get(1).getBusinessUnitId(), 191L, "wrong businessUnit");
    }
}
