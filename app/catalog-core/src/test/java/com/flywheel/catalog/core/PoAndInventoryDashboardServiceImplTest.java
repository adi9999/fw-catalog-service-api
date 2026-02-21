package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.poandinventorytracker.ComparisonModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoGridFieldModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoGridModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoIssuesModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.PoAndInventoryDashboardRepository;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.PoAndInventoryFilter;
import com.flywheel.commons.util.FlywheelAWSUtils;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.testng.Assert;


import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;


public class PoAndInventoryDashboardServiceImplTest{

    @Mock
    PoAndInventoryDashboardRepository repository;

    @Mock
    AsinSegmentationDetailRepository asinSegmentationDetailRepository;

    @InjectMocks
    PoAndInventoryDashboardServiceImpl service;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);


    @BeforeEach
    public void init_mocks() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void testGenerateExport() throws ExecutionException, InterruptedException, JsonProcessingException {
        PoAndInventoryFilter filter = getFilterInput();
        Mockito.when(repository.generateExportQueryByFilter(Mockito.any(PoAndInventoryFilter.class))).thenReturn("DROP TABLE IF EXISTS #tempPOs; !@#$% CREATE TABLE #tempPOs ( businessunit_bk INTEGER ENCODE DELTA, link_client_account_asin_sk CHAR(32) ENCODE ZSTD, clientaccount_bk INTEGER ENCODE DELTA, asin_bk CHAR(32) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD, profitability VARCHAR(20) ENCODE ZSTD) DISTSTYLE ALL INTERLEAVED SORTKEY (link_client_account_asin_sk, clientaccount_bk, asin_bk); !@#$% INSERT INTO #tempPOs SELECT bu.businessunit_bk, lca.link_clientaccount_asin_sk, ca.clientaccount_bk, asn.asin_bk, ca.clientaccountname, TPD.profitability FROM fw.populate_asin_segmentation_daily dim JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin \n" +
                " LEFT JOIN ams.T_PRODUCT_DETAILS AS TPD ON dim.asin_id = TPD.asin_id JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk AND asn.asin_sk = lca.asin_sk  WHERE asn.isactive = TRUE AND ca.isactive = TRUE AND bu.isactive = TRUE AND lca.isactive = TRUE AND bu.businessunit_bk = 17    AND dim.fwcustomasinmetadata7 IS NULL  ; !@#$% ANALYZE #tempPOs;!@#$%SELECT F.id AS asinId, po.vendor, F.asin, F.asin_title AS asinTitle, A.client_account_name, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)), 2) AS cutRate, A.profitability AS profitability FROM #tempPOs A INNER JOIN vc.fact_po_weekly po ON po.link_clientaccount_asin_sk = A.link_client_account_asin_sk INNER JOIN vc.dim_date E ON E.date_sk = po.date_sk" +
                " INNER JOIN ams.t_asin F ON F.client_account_id = A.clientaccount_bk AND F.asin = A.asin_bk INNER JOIN ams.t_asin_detail G ON G.asin_id = F.id WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND F.is_deleted = 'N' AND F.is_active = 'Y' AND E.date_sk BETWEEN 20200126 AND 20200425   GROUP BY F.asin, F.asin_title, F.id, po.vendor, A.client_account_name, A.profitability ORDER BY 3 DESC");
        Mockito.mockStatic(FlywheelAWSUtils.class);
        ByteBuffer result = Mockito.mock(ByteBuffer.class);
        Mockito.when(FlywheelAWSUtils.invokeLambda(Mockito.eq(null),Mockito.anyString())).thenReturn(result);
        Mockito.mockStatic(CompletableFuture.class);
        CompletableFuture<ByteBuffer> byteBuffer = Mockito.mock(CompletableFuture.class);
        Mockito.when(byteBuffer.get()).thenReturn(result);
        Mockito.mockStatic(FlywheelUtils.class);
        Mockito.when(FlywheelUtils.byteBufferToString(Mockito.any(ByteBuffer.class),Mockito.any(Charset.class))).thenReturn("test Url");
        Mockito.when(CompletableFuture.completedFuture(Mockito.any(ByteBuffer.class))).thenReturn(byteBuffer);
        String fileUrl = service.generateExport(filter);
        Assert.assertEquals("test Url",fileUrl);
    }

    private PoAndInventoryFilter getFilterInput() throws JsonProcessingException {
        String JSON_GENERATE_EXPORT_QUERY_NO_PROFIT_FILTER = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"],\"exportType\":\"SUMMARY\"}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_GENERATE_EXPORT_QUERY_NO_PROFIT_FILTER, PoAndInventoryFilter.class);
        return filter;
    }

    @Test
    public void testGetGridDataByFilter() throws JsonProcessingException, SQLException {
        PoAndInventoryFilter filter = getFilterInput();

        List<PoGridFieldModel> poGridFieldModelList =new ArrayList<>();

        List<String> columnLabels = List.of("asinid","lastorderedondate","rejectedpopercentage","poamountrejected","priorityasin","submitted","received","accepted","shippedunits"
                ,"unhealthyInventory","asin_bk","test column");

        ResultSet rs = Mockito.mock(ResultSet.class);
        ResultSetMetaData resultSetMetaData = Mockito.mock(ResultSetMetaData.class);
        Mockito.when(rs.getMetaData()).thenReturn(resultSetMetaData);
        Mockito.when(resultSetMetaData.getColumnCount()).thenReturn(13);
        Mockito.when(resultSetMetaData.getColumnLabel(2)).thenReturn("asinid");
        Mockito.when(resultSetMetaData.getColumnLabel(3)).thenReturn("lastorderedondate");
        Mockito.when(resultSetMetaData.getColumnLabel(4)).thenReturn("rejectedpopercentage");
        Mockito.when(resultSetMetaData.getColumnLabel(5)).thenReturn("poamountrejected");
        Mockito.when(resultSetMetaData.getColumnLabel(6)).thenReturn("priorityasin");
        Mockito.when(resultSetMetaData.getColumnLabel(7)).thenReturn("submitted");
        Mockito.when(resultSetMetaData.getColumnLabel(8)).thenReturn("received");
        Mockito.when(resultSetMetaData.getColumnLabel(9)).thenReturn("accepted");
        Mockito.when(resultSetMetaData.getColumnLabel(10)).thenReturn("shippedunits");
        Mockito.when(resultSetMetaData.getColumnLabel(11)).thenReturn("unhealthyInventory");
        Mockito.when(resultSetMetaData.getColumnLabel(12)).thenReturn("asin_bk");
        Mockito.when(resultSetMetaData.getColumnLabel(13)).thenReturn("test column");

        Mockito.when(rs.getLong(ArgumentMatchers.anyString()))
                .thenReturn(1L);
        Mockito.when(rs.getDouble(ArgumentMatchers.anyString()))
                .thenReturn(1.0);
        Mockito.when(rs.getBoolean(ArgumentMatchers.anyString()))
                .thenReturn(true);
        Mockito.when(rs.getString(ArgumentMatchers.anyString()))
                .thenReturn("test");
        Mockito.when(rs.wasNull())
                .thenReturn(false);

        PoGridModel poGridModel = PoGridModel.build(rs,columnLabels);
        List<PoGridModel> poGridModels = List.of(poGridModel);
        Pair<Long, List<PoGridModel>> countAndModels = Pair.of(1L,poGridModels);

        Mockito.when(repository.getAsinDataByFilter(Mockito.any(PoAndInventoryFilter.class))).thenReturn(countAndModels);

        AsinSegmentationDetailModel asinSegmentationDetailModel = new AsinSegmentationDetailModel();
        AsinSegmentationValueModel asinSegmentationValueModel = new AsinSegmentationValueModel();
        asinSegmentationValueModel.setId(1L);
        asinSegmentationValueModel.setSegmentationValue("test");

        AsinSegmentationTypeModel asinSegmentationTypeModel = new AsinSegmentationTypeModel();
        asinSegmentationTypeModel.setId(2L);
        asinSegmentationTypeModel.setSegmentationLabel("test2");
        asinSegmentationValueModel.setAsinSegmentation(asinSegmentationTypeModel);

        asinSegmentationDetailModel.setId(3L);
        asinSegmentationDetailModel.setAsinSegmentationValue(asinSegmentationValueModel);
        asinSegmentationDetailModel.setActive(true);

        List<AsinSegmentationDetailModel> filteredDetailItems = List.of(asinSegmentationDetailModel);
        Map<Long, List<AsinSegmentationDetailModel>> recordsFetched = new HashMap<>();
        recordsFetched.put(1L,filteredDetailItems);

        Mockito.when(asinSegmentationDetailRepository
                .getAsinSegmentationDetailMap(Mockito.anyList(), Mockito.anyLong(), Mockito.anyBoolean())).thenReturn(recordsFetched);

        Mockito.when(FlywheelUtils.createPaginationList(Mockito.anyInt(),Mockito.anyInt(),Mockito.anyLong(),Mockito.anyString(),Mockito.anyBoolean(),
                Mockito.anyList())).thenReturn(new PaginationList<>());

        PaginationList<PoGridModel> result = service.getGridDataByFilter(filter);
        Assert.assertNotNull(result);
    }

    @Test
    public void testGetWidgetDataDaily() throws JsonProcessingException, SQLException {
        final String JSON_INPUT_DAILY = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":32,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"DAILY\",\"businessUnitId\":39,\"clientCategory\":\"PREMIUM\",\"dateRange\":{\"label\":\"Last 7 Days\",\"startDate\":\"2021-02-15T19:00:00.000Z\",\"endDate\":\"2021-02-21T19:00:00.000Z\"},\"startDate\":\"2021-02-16\",\"endDate\":\"2021-02-22\",\"groupByField\":\"Brand\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-22\",\"unitType\":\"UNITS\",\"vendorCodes\":[\"APUAN\",\"HEHE9\"],\"poNumber\":\"3112IEKX,6HG12PRO\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_DAILY, PoAndInventoryFilter.class);

        ResultSet resultSet = Mockito.mock(ResultSet.class);
        Mockito.when(resultSet.getString("rowKey")).thenReturn("FYTD_RESULTS","LFYTD_RESULTS","INTERVAL_BASED_RESULTS"
                ,"INTERVAL_BASED_RESULTS","INTERVAL_BASED_RESULTS","INTERVAL_BASED_RESULTS","INTERVAL_BASED_RESULTS","CURRENT_INTERVAL_BASED_RESULTS");
        Mockito.when(resultSet.getDouble("submittedOrders")).thenReturn(1d);
        Mockito.when(resultSet.getDouble("acceptedOrders")).thenReturn(1d);
        Mockito.when(resultSet.getDouble("cutRate")).thenReturn(1d);
        Mockito.when(resultSet.getDouble("poQuantity")).thenReturn(1d);
        Mockito.when(resultSet.getInt("aggregatedYear")).thenReturn(2021);
        Mockito.when(resultSet.getInt("aggregatedWeekOrMonth")).thenReturn(1,1,53,52,46,47,40,1);
        Mockito.when(resultSet.getInt("aggregatedDay")).thenReturn(1);

        List<ComparisonModel> comparisonModels = List.of(ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet)
                ,ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet)
                ,ComparisonModel.build(resultSet));
        Mockito.when(repository.getAggregateData(Mockito.any(PoAndInventoryFilter.class))).thenReturn(comparisonModels);

        Map<String, Object> results = service.getWidgetData(filter);

        Assert.assertEquals(7,((List)results.get("wowMom")).size());

    }

    @Test
    public void testGetWidgetDataWeekly() throws JsonProcessingException, SQLException {
        final String JSON_INPUT = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\"}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, PoAndInventoryFilter.class);

        ResultSet resultSet = Mockito.mock(ResultSet.class);
        Mockito.when(resultSet.getString("rowKey")).thenReturn("FYTD_RESULTS","LFYTD_RESULTS","INTERVAL_BASED_RESULTS"
                ,"INTERVAL_BASED_RESULTS","INTERVAL_BASED_RESULTS","CURRENT_INTERVAL_BASED_RESULTS","CURRENT_INTERVAL_BASED_RESULTS");
        Mockito.when(resultSet.getDouble("submittedOrders")).thenReturn(1d);
        Mockito.when(resultSet.getDouble("acceptedOrders")).thenReturn(1d);
        Mockito.when(resultSet.getDouble("cutRate")).thenReturn(1d);
        Mockito.when(resultSet.getDouble("poQuantity")).thenReturn(1d);
        Mockito.when(resultSet.getInt("aggregatedYear")).thenReturn(2021,2021,2020,2020,2020,2021,2021);
        Mockito.when(resultSet.getInt("aggregatedWeekOrMonth")).thenReturn(1,1,48,47,35,8,7);
        Mockito.when(resultSet.getInt("aggregatedDay")).thenReturn(1);

        List<ComparisonModel> comparisonModels = List.of(ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet)
                ,ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet));
        Mockito.when(repository.getAggregateData(Mockito.any(PoAndInventoryFilter.class))).thenReturn(comparisonModels);

        Map<String, Object> results = service.getWidgetData(filter);

        Assert.assertEquals(13,((List)results.get("wowMom")).size());

    }

    @Test
    public void testGetWidgetDataMonthly() throws JsonProcessingException, SQLException {
        final String JSON_INPUT_MONTHLY =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"MONTHLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_MONTHLY, PoAndInventoryFilter.class);

        ResultSet resultSet = Mockito.mock(ResultSet.class);
        Mockito.when(resultSet.getString("rowKey")).thenReturn("FYTD_RESULTS","LFYTD_RESULTS","INTERVAL_BASED_RESULTS"
                ,"INTERVAL_BASED_RESULTS","INTERVAL_BASED_RESULTS","INTERVAL_BASED_RESULTS","INTERVAL_BASED_RESULTS",
                "CURRENT_INTERVAL_BASED_RESULTS");
        Mockito.when(resultSet.getDouble("submittedOrders")).thenReturn(0d,0d,1d,0d,0d,0d,1d,0d);
        Mockito.when(resultSet.getDouble("acceptedOrders")).thenReturn(0d,0d,1d,0d,0d,0d,1d,0d);
        Mockito.when(resultSet.getDouble("cutRate")).thenReturn(1d);
        Mockito.when(resultSet.getDouble("poQuantity")).thenReturn(1d);
        Mockito.when(resultSet.getInt("aggregatedYear")).thenReturn(2021,2021,2020,2020,2020,2021,2021,2021);
        Mockito.when(resultSet.getInt("aggregatedWeekOrMonth")).thenReturn(1,1,11,10,7,2,1,1);
        Mockito.when(resultSet.getInt("aggregatedDay")).thenReturn(1);

        List<ComparisonModel> comparisonModels = List.of(ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet)
                ,ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet),ComparisonModel.build(resultSet)
                ,ComparisonModel.build(resultSet));
        Mockito.when(repository.getAggregateData(Mockito.any(PoAndInventoryFilter.class))).thenReturn(comparisonModels);

        Map<String, Object> results = service.getWidgetData(filter);

        Assert.assertEquals(4,((List)results.get("wowMom")).size());

    }
    @Test
    public void testGetDistinctVendorCodes() throws JsonProcessingException {
        PoAndInventoryFilter filter = getFilterInput();
        Mockito.when(repository.getDistinctVendorCodes(Mockito.any(PoAndInventoryFilter.class))).thenReturn(List.of("testVendor"));
        List<String> vendorCodes = service.getDistinctVendorCodes(filter);
        Assert.assertEquals(1,vendorCodes.size());
    }

    @Test
    public void testGetDataDates(){
        Mockito.when(repository.getMaxDates(Mockito.anyLong())).thenReturn(Map.of("testDate", Map.of("test","test")));
        Map<String, Map<String, String>> dates = service.getDataDates(100L);
        Assert.assertEquals(1,dates.size());
    }

    @Test
    public void testFindAllPoIssues() throws JsonProcessingException {
        PoAndInventoryFilter filter = getFilterInput();
        Mockito.when(repository.findAllPoIssues(Mockito.any(PoAndInventoryFilter.class))).thenReturn(new PoIssuesModel());
        PoIssuesModel poIssuesModel = service.findAllPoIssues(filter);
        Assert.assertNotNull(poIssuesModel);
    }

    @Test
    public void testGetDistinctPoNumbers() throws JsonProcessingException {
        PoAndInventoryFilter filter = getFilterInput();
        Mockito.when(repository.getAllPoNumbers(Mockito.any(PoAndInventoryFilter.class))).thenReturn(List.of("testPO"));
        List<String> poNumbers = service.getDistinctPoNumbers(filter);
        Assert.assertEquals(1,poNumbers.size());
    }


    @Test
    public void testCheckPoApiDataInfo() throws JsonProcessingException {
        PoAndInventoryFilter filter = getFilterInput();
        Mockito.when(repository.checkPoApiDataInfo(Mockito.any(PoAndInventoryFilter.class))).thenReturn(true);
        Boolean isCheckPoApiDataInfo = service.checkPoApiDataInfo(filter);
        Assert.assertTrue(isCheckPoApiDataInfo);
    }

}

