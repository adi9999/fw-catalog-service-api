
package com.flywheel.catalog.persistence;
import com.flywheel.catalog.api.model.poandinventorytracker.PoGridModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoIssuesModel;
import org.apache.commons.lang3.StringUtils;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.catalog.api.model.poandinventorytracker.ComparisonModel;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.testng.Assert;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.filter.PoAndInventoryFilter;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.*;
import java.util.stream.Stream;


public class POAndInventoryDashboardRepositoryImplTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Mock
    NamedParameterJdbcTemplate redshiftTemplate;
    @Mock
    JdbcTemplate redshiftJdbcTemplate;

    @InjectMocks
    PoAndInventoryDashboardRepositoryImpl repository;

    @BeforeEach
    public void init_mocks() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testTempTable() throws JsonProcessingException {

        final String JSON_INPUT_TEMP_TABLE =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";

        final String EXPECTED_OUTPUT_TEMP_TABLE = "DROP TABLE IF EXISTS #tempPOsGrid; CREATE TABLE #tempPOsGrid ( client_sk CHAR(32) ENCODE ZSTD, countryregion CHAR(32) ENCODE ZSTD, asinId INTEGER ENCODE DELTA, asin_sk CHAR(32) ENCODE ZSTD, asin_bk CHAR(32) ENCODE ZSTD, asin_title VARCHAR(1000) ENCODE ZSTD, product_image VARCHAR(1000) ENCODE ZSTD, vendor_id INTEGER ENCODE DELTA, clientaccount_sk CHAR(32), link_client_account_asin_sk char(32) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL INTERLEAVED SORTKEY (vendor_id, client_sk, countryregion, asinId); INSERT INTO #tempPOsGrid SELECT DISTINCT dimClient.client_sk, dimCountry.countryregion, tAsin.id asinId, dimAsin.asin_sk, dimAsin.asin_bk, tAsin.asin_title, tAsin.product_image, clientAccount.vendor_id_old vendor_id, dimClientAccount.clientaccount_sk, link_clientaccount_asin_sk, clientAccount.name FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.link_clientaccount_asin linkClientAccountAsin ON linkClientAccountAsin.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkClientAccountAsin.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN vc.dim_asin dimAsin ON dimAsin.asin_sk = linkClientAccountAsin.asin_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN ams.t_asin tAsin ON tAsin.asin = dimAsin.asin_bk AND tAsin.client_account_id = dimClientAccount.clientaccount_bk   WHERE dimBusinessUnit.businessunit_bk = :businessUnitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND linkClientAccountAsin.isactive = TRUE AND dimClientAccount.isactive = TRUE AND dimAsin.isactive = TRUE AND clientAccount.is_active = 'Y' AND tAsin.is_active = 'Y' AND tAsin.is_deleted = 'N'   AND NOT EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail asinSegDetail JOIN ams.t_asin_segmentation_value asinSegValue ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id JOIN ams.t_asin_segmentation_type asinSegType ON asinSegValue.asin_segmentation_type_id = asinSegType.id JOIN ams.t_asin asin ON asinSegDetail.asin_id = asin.id WHERE asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' AND asinSegValue.is_active = 'Y' AND asinSegValue.is_deleted = 'N' AND asin.is_active = 'Y' AND asin.is_deleted = 'N' AND asinSegType.id = :asinSegTypeId AND asin.asin = dimAsin.asin_bk AND asin.client_account_id = dimClientAccount.clientaccount_bk) AND EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail A INNER JOIN ams.t_asin_segmentation_value B ON A.asin_segmentation_value_id = B.id INNER JOIN ams.t_asin_segmentation_type C ON B.asin_segmentation_type_id = C.id WHERE C.business_unit_id = :businessUnitId AND tAsin.id = A.asin_id AND A.is_active = 'Y' AND A.is_deleted = 'N' AND B.is_active = 'Y' AND B.is_deleted = 'N' AND C.is_active = 'Y' AND C.is_deleted = 'N') ; ANALYZE #tempPOsGrid;";
        PoAndInventoryDashboardRepositoryImpl repository = new PoAndInventoryDashboardRepositoryImpl();


        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_TEMP_TABLE, PoAndInventoryFilter.class);

        String query = repository.generatePOGridTempTableQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_TEMP_TABLE, query);

    }

    @Test
    public void testPOGridSegmentationTempTable() throws JsonProcessingException {

        final String JSON_INPUT_TEMP_TABLE =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";


        final String EXPECTED_OUTPUT_TEMP_TABLE = "DROP TABLE IF EXISTS #tempAsinSegmentation; CREATE TABLE #tempAsinSegmentation ( client_account_id Bigint ENCODE DELTA ,asin_id Bigint ENCODE DELTA ,segmentation_label VARCHAR(450) ENCODE ZSTD ,segmentation_value VARCHAR(450) ENCODE ZSTD ) DISTSTYLE ALL INTERLEAVED SORTKEY ( client_account_id ,asin_id ); INSERT INTO #tempAsinSegmentation SELECT DISTINCT D.client_account_id ,A_0.asin_id ,C.segmentation_label ,B.segmentation_value FROM ams.t_asin_segmentation_detail A_0 INNER JOIN ams.t_asin_segmentation_value B ON A_0.ASIN_SEGMENTATION_VALUE_ID = B.ID AND A_0.IS_DELETED = 'N' AND A_0.IS_ACTIVE = 'Y' AND B.IS_DELETED = 'N' AND B.IS_ACTIVE = 'Y' INNER JOIN ams.t_asin_segmentation_type C ON B.ASIN_SEGMENTATION_TYPE_ID = C.ID AND C.IS_DELETED = 'N' AND C.IS_ACTIVE = 'Y' AND C.BUSINESS_UNIT_ID = :businessUnitId INNER JOIN ams.t_asin D ON A_0.asin_id = D.ID AND D.is_active = 'Y' AND D.is_deleted = 'N'  WHERE C.segmentation_label IN (:groupByField) ;ANALYZE #tempAsinSegmentation;";

        PoAndInventoryDashboardRepositoryImpl repository = new PoAndInventoryDashboardRepositoryImpl();


        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_TEMP_TABLE, PoAndInventoryFilter.class);

        String query = repository.generatePOGridSegmentationTempTableQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_TEMP_TABLE, query);

    }

    @Test
    public void testGetMaxDatesQuery() {

        final String EXPECTED_OUTPUT_MAX_DATES =

             "SELECT 'Monthly' AS interval ,trunc(MAX(dimDate.firstdayofmonth)) AS MAX_DATE ,trunc(MAX(fpm.po_monthly_sldts)) AS MAX_REFRESH_DATE FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN (select clientaccount_sk, max(date_sk) AS date_sk, max(po_monthly_sldts) AS po_monthly_sldts from vc.fact_po_monthly where iscurrent = true group by clientaccount_sk) fpm on fpm.clientaccount_sk = dimClientAccount.clientaccount_sk INNER JOIN vc.dim_date dimDate ON fpm.date_sk = dimDate.date_sk WHERE dimBusinessUnit.businessunit_bk = :businessUnitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND dimClientAccount.isactive = TRUE AND clientAccount.is_active = 'Y'\n" +
                     "\n" +
                     "union all\n" +
                     "\n" +
                     "SELECT 'Weekly' AS interval ,trunc(MAX(dimDate.firstdayofweek)) AS MAX_DATE ,trunc(MAX(fpw.po_weekly_sldts)) AS MAX_REFRESH_DATE FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN (select clientaccount_sk, max(date_sk) AS date_sk, max(po_weekly_sldts) AS po_weekly_sldts from vc.fact_po_weekly where iscurrent = true group by clientaccount_sk) fpw on fpw.clientaccount_sk = dimClientAccount.clientaccount_sk INNER JOIN vc.dim_date dimDate ON fpw.date_sk = dimDate.date_sk WHERE dimBusinessUnit.businessunit_bk = :businessUnitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND dimClientAccount.isactive = TRUE AND clientAccount.is_active = 'Y'\n" +
                     "\n" +
                     "union all\n" +
                     "\n" +
                     "SELECT'Daily' AS interval ,trunc(MAX(dimDate.date)) AS MAX_DATE ,trunc(MAX(fpd.po_daily_sldts)) AS MAX_REFRESH_DATE FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN (select clientaccount_sk, max(date_sk) AS date_sk, max(po_daily_sldts) AS po_daily_sldts from vc.fact_po_daily where iscurrent = true group by clientaccount_sk) fpd on fpd.clientaccount_sk = dimClientAccount.clientaccount_sk INNER JOIN vc.dim_date dimDate ON fpd.date_sk = dimDate.date_sk WHERE dimBusinessUnit.businessunit_bk = :businessUnitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND dimClientAccount.isactive = TRUE AND clientAccount.is_active = 'Y';\n";
        PoAndInventoryDashboardRepositoryImpl poAndInventoryDashboardRepository = new PoAndInventoryDashboardRepositoryImpl();
        String query = poAndInventoryDashboardRepository.getMaxDatesQuery();

        Assert.assertEquals(EXPECTED_OUTPUT_MAX_DATES, query);
    }

    @Test
    public void testGetAllPoNumbers() throws JsonProcessingException {

        final String  JSON_INPUT = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"unitType\":\"UNITS\",\"poNumber\":\"1\",\"vendorCodes\":[],\"metrics\":[],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\"}";

        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, PoAndInventoryFilter.class);


        final String EXPECTED_OUTPUT = "SELECT pod.ponumber AS po FROM vc.fact_po_daily pod INNER JOIN vc.dim_clientaccount dc ON dc.clientaccount_sk = pod.clientaccount_sk INNER JOIN vc.link_businessunit_clientaccount lbc ON lbc.clientaccount_sk = dc.clientaccount_sk INNER JOIN vc.dim_businessunit bu ON bu.businessunit_sk = lbc.businessunit_sk AND bu.client_sk = dc.client_sk AND bu.country_sk = dc.country_sk WHERE bu.businessunit_bk = :businessUnitId AND pod.iscurrent = 'Y' AND dc.isactive = 'Y' AND bu.isactive = 'Y' AND pod.ponumber ILIKE :ponumber   GROUP BY pod.ponumber;";
        PoAndInventoryDashboardRepositoryImpl poAndInventoryDashboardRepository = new PoAndInventoryDashboardRepositoryImpl();
        String query = poAndInventoryDashboardRepository.getAllPoNumbersQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT, query);
    }

    @Test
    public void testGetDistinctVendorCodesQuery() throws JsonProcessingException {

        final String  JSON_INPUT = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\"}";

        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, PoAndInventoryFilter.class);


        final String EXPECTED_OUTPUT = "SELECT summary.vendor AS VENDOR_CODE FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN vc.fact_po_daily summary ON summary.clientaccount_sk = dimClientAccount.clientaccount_sk WHERE dimBusinessUnit.businessunit_bk = :businessunitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND dimClientAccount.isactive = TRUE AND clientAccount.is_active = 'Y' AND summary.iscurrent = 'Y'  GROUP BY summary.vendor;";

        PoAndInventoryDashboardRepositoryImpl poAndInventoryDashboardRepository = new PoAndInventoryDashboardRepositoryImpl();
        String query = poAndInventoryDashboardRepository.getDistinctVendorCodesQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT, query);
    }
    @ParameterizedTest
    @MethodSource("getFilterInput")
    public void testGetDistinctVendorCodes(PoAndInventoryFilter filter)
    {
        Map<String,Object> vendorMap = new HashMap<>();
        vendorMap.put("VENDOR_CODE","test");
        Mockito.when(redshiftTemplate.queryForList(ArgumentMatchers.anyString(),ArgumentMatchers.any(MapSqlParameterSource.class))).thenReturn(List.of(vendorMap));

        List<String> results = repository.getDistinctVendorCodes(filter);

        Assert.assertEquals(1,results.size());
    }
    @Test
    public void testGetMaxDates()
    {
        Long businessUnitId = 100L;
        Map<String,Object> maxDateMap = new HashMap<>();
        maxDateMap.put("MAX_DATE",new Date());
        maxDateMap.put("MAX_REFRESH_DATE",new Date());
        maxDateMap.put("INTERVAL","monthly");

        Mockito.when(redshiftTemplate.queryForList(ArgumentMatchers.anyString(),ArgumentMatchers.any(MapSqlParameterSource.class))).thenReturn(List.of(maxDateMap));

        Map<String, Map<String, String>> results = repository.getMaxDates(businessUnitId);

        Assert.assertEquals(1,results.size());
    }
    @ParameterizedTest
    @MethodSource("getFilterInput")
    public void testGetAggregateData(PoAndInventoryFilter filter) {

        Mockito.doNothing().when(redshiftJdbcTemplate).execute(ArgumentMatchers.anyString());

        Mockito.when(redshiftTemplate.query(
                        ArgumentMatchers.anyString(),ArgumentMatchers.any(MapSqlParameterSource.class),ArgumentMatchers.any(ResultSetExtractor.class)))
                .thenAnswer((invocation) -> {

                    ResultSetExtractor<List<ComparisonModel>> resultSetExtractor =
                            (ResultSetExtractor<List<ComparisonModel>>) invocation.getArgument(2);

                    ResultSet rs = Mockito.mock(ResultSet.class);

                    Mockito.when(rs.next()).thenReturn(true, false);


                    Mockito.when(rs.getInt(ArgumentMatchers.anyString()))
                            .thenReturn(1);
                    Mockito.when(rs.getDouble(ArgumentMatchers.anyString()))
                            .thenReturn(1.0);

                    return resultSetExtractor.extractData(rs);
                });
        List<ComparisonModel> models = repository.getAggregateData(filter);
        Assert.assertEquals(1,models.size());
    }

    @ParameterizedTest
    @MethodSource({"getFilterInputGroupByASIN"})
    public void testGetAsinDataByFilterGroupByASIN(PoAndInventoryFilter filter)
    {
        Mockito.doNothing().when(redshiftJdbcTemplate).execute(ArgumentMatchers.anyString());
        Mockito.when(redshiftTemplate.query(
                        ArgumentMatchers.anyString(),ArgumentMatchers.any(MapSqlParameterSource.class), ArgumentMatchers.any(ResultSetExtractor.class)))
                .thenAnswer((invocation) -> {

                    ResultSetExtractor<Pair<Long, List<PoGridModel>>> resultSetExtractor =
                            (ResultSetExtractor<Pair<Long, List<PoGridModel>> >) invocation.getArgument(2);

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


                    Mockito.when(rs.next()).thenReturn(true, false);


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

                    return resultSetExtractor.extractData(rs);
                });

        Pair<Long, List<PoGridModel>> result = repository.getAsinDataByFilter(filter);
        Assert.assertEquals(1,result.getLeft());
        Assert.assertEquals(1,result.getRight().size());
    }

    @ParameterizedTest
    @MethodSource({"getFilterInputGroupByBrand"})
    public void testGetAsinDataByFilterGroupByBrand(PoAndInventoryFilter filter)
    {
        Mockito.doNothing().when(redshiftJdbcTemplate).execute(ArgumentMatchers.anyString());
        Mockito.when(redshiftTemplate.query(
                        ArgumentMatchers.anyString(),ArgumentMatchers.any(MapSqlParameterSource.class), ArgumentMatchers.any(ResultSetExtractor.class)))
                .thenAnswer((invocation) -> {

                    ResultSetExtractor<Pair<Long, List<PoGridModel>>> resultSetExtractor =
                            (ResultSetExtractor<Pair<Long, List<PoGridModel>> >) invocation.getArgument(2);

                    ResultSet rs = Mockito.mock(ResultSet.class);
                    ResultSetMetaData resultSetMetaData = Mockito.mock(ResultSetMetaData.class);
                    Mockito.when(rs.getMetaData()).thenReturn(resultSetMetaData);
                    Mockito.when(resultSetMetaData.getColumnCount()).thenReturn(12);
                    Mockito.when(resultSetMetaData.getColumnLabel(2)).thenReturn("lastorderedondate");
                    Mockito.when(resultSetMetaData.getColumnLabel(3)).thenReturn("rejectedpopercentage");
                    Mockito.when(resultSetMetaData.getColumnLabel(4)).thenReturn("poamountrejected");
                    Mockito.when(resultSetMetaData.getColumnLabel(5)).thenReturn("priorityasin");
                    Mockito.when(resultSetMetaData.getColumnLabel(6)).thenReturn("submitted");
                    Mockito.when(resultSetMetaData.getColumnLabel(7)).thenReturn("received");
                    Mockito.when(resultSetMetaData.getColumnLabel(8)).thenReturn("accepted");
                    Mockito.when(resultSetMetaData.getColumnLabel(9)).thenReturn("shippedunits");
                    Mockito.when(resultSetMetaData.getColumnLabel(10)).thenReturn("unhealthyInventory");
                    Mockito.when(resultSetMetaData.getColumnLabel(11)).thenReturn("asin_bk");
                    Mockito.when(resultSetMetaData.getColumnLabel(12)).thenReturn("test column");


                    Mockito.when(rs.next()).thenReturn(true, false);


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

                    return resultSetExtractor.extractData(rs);
                });
        Pair<Long, List<PoGridModel>> result = repository.getAsinDataByFilter(filter);
        Assert.assertEquals(1,result.getLeft());
        Assert.assertEquals(1,result.getRight().size());
    }



    private static Stream<Arguments> getFilterInput() throws JsonProcessingException {

        final String JSON_INPUT = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\"}";

        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, PoAndInventoryFilter.class);

        return Stream.of(Arguments.of(filter));
    }

    private static Stream<Arguments> getFilterInputGroupByASIN() throws JsonProcessingException {

        final String JSON_INPUT =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";

        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, PoAndInventoryFilter.class);

        return Stream.of(Arguments.of(filter));
    }

    private static Stream<Arguments> getFilterInputGroupByBrand() throws JsonProcessingException {

        final String JSON_INPUT =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Units Shipped\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";

        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, PoAndInventoryFilter.class);

        return Stream.of(Arguments.of(filter));
    }




    @Test
    public void testGetPurchaseOrdersGridQuery() throws JsonProcessingException{

        final String JSON_INPUT_ASIN_GROUP_BY_OPTION =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"Rejected PO %\"},\"interval\":\"MONTHLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"]}";

        final String JSON_INPUT_OTHER_THAN_ASIN_GROUP_BY_OPTION =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"PO $ Rejected\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"]}";

        final String EXPECTED_OUTPUT_QUERY = "SELECT result.totalCount, result.asin_bk, result.asinId,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.priorityAsin, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER ( PARTITION BY 1 ) totalCount,main.asin_bk ,main.asinId,main.lastOrderedOnDate,sum(main.submittedOrders) Submitted,sum(main.quantity_received) Received,sum(main.acceptedOrders) Accepted,sum(main.total_quantity) total_quantity, ((sum(main.submittedOrders) - sum(main.acceptedOrders)) ::NUMERIC(18, 6)/ nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage ,(sum( main.POAmountRejected)) POAmountRejected , CASE WHEN asinSeg.id IS NULL THEN FALSE ELSE TRUE END AS priorityAsin    FROM ( SELECT poSummary.asin_bk,poSummary.asin_sk,poSummary.asinId, poSummary.submittedOrders, poSummary.acceptedOrders , poSummary.ordered_on AS lastOrderedOnDate,poSummary.total_quantity,poSummary.quantity_received,poSummary.POAmountRejected FROM ( SELECT temp.asin_bk, temp.asin_sk, temp.asinId , DATE (to_char(po.date_sk, '99999999')) AS ordered_on, SUM( po.quantity_submitted)AS submittedOrders, SUM( po.quantity_accepted) AS acceptedOrders, SUM( po.total_quantity) AS total_quantity, SUM( po.quantity_received) quantity_received, ((SUM( po.quantity_submitted) - SUM( po.quantity_accepted) - SUM( po.quantity_received)) * max( po.unit_cost)) POAmountRejected FROM #tempPOsGrid temp INNER JOIN vc.fact_po_monthly po ON po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = TRUE AND po.STATUS IN ( 'Submitted', 'Closed', 'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate   GROUP BY temp.asinId,temp.asin_bk,temp.asin_sk, po.date_sk ) poSummary) MAIN  LEFT JOIN ams.t_asin_segmentation_detail asinSeg ON main.asinId = asinSeg.asin_id AND asinSeg.asin_segmentation_value_id = :priorityAsinSegmentId AND asinSeg.is_active = 'Y' AND asinSeg.is_deleted = 'N'   GROUP BY MAIN.lastOrderedOnDate,MAIN.asinId,MAIN.asin_bk , asinSeg.id ORDER BY rejectedPoPercentage DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";
        final String EXPECTED_OUTPUT_QUERY_OTHER_THAN_ASIN_GROUP_BY_OPTION = "SELECT result.totalCount, result.segmentation_label ,result.segmentation_value ,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER (PARTITION BY 1) totalCount ,tas.segmentation_label ,tas.segmentation_value ,main.lastOrderedOnDate ,sum(main.submittedOrders) Submitted ,sum(main.quantity_received) Received ,sum(main.acceptedOrders) Accepted ,sum(main.total_quantity) total_quantity ,((sum(main.submittedOrders) - sum(main.acceptedOrders))::NUMERIC(18, 6) / nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage, ((SUM(main.submittedOrders) - SUM(main.acceptedOrders) - SUM(main.quantity_received)) * max(main.unit_cost)) POAmountRejected   FROM ( SELECT poSummary.asinId ,poSummary.submittedOrders ,poSummary.acceptedOrders ,poSummary.ordered_on AS lastOrderedOnDate ,poSummary.total_quantity, poSummary.quantity_received, poSummary.unit_cost FROM ( SELECT temp.asinId , date(to_char(po.date_sk,'99999999')) AS ordered_on ,SUM(po.quantity_submitted) AS submittedOrders ,SUM(po.quantity_accepted) AS acceptedOrders ,SUM(po.total_quantity) AS total_quantity ,SUM(po.quantity_received) quantity_received, max(po.unit_cost) unit_cost FROM #tempPOsGrid temp INNER JOIN vc.fact_po_weekly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = true AND po.STATUS IN ( 'Submitted' ,'Closed' ,'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate   GROUP BY temp.asinId, po.date_sk ) poSummary ) main INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = main.asinId   GROUP BY main.lastOrderedOnDate ,tas.segmentation_label ,tas.segmentation_value ORDER BY POAmountRejected DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";

        final String JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"Units Shipped\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";

        final String JSON_INPUT_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"Unhealthy Inventory\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";


        final String EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES = "SELECT result.totalCount, result.asin_bk, result.asinId,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.priorityAsin, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER ( PARTITION BY 1 ) totalCount,main.asin_bk ,main.asinId,main.lastOrderedOnDate,sum(main.submittedOrders) Submitted,sum(main.quantity_received) Received,sum(main.acceptedOrders) Accepted,sum(main.total_quantity) total_quantity, ((sum(main.submittedOrders) - sum(main.acceptedOrders)) ::NUMERIC(18, 6)/ nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage ,(sum( main.POAmountRejected)) POAmountRejected , CASE WHEN asinSeg.id IS NULL THEN FALSE ELSE TRUE END AS priorityAsin    FROM ( SELECT poSummary.asin_bk,poSummary.asin_sk,poSummary.asinId, poSummary.submittedOrders, poSummary.acceptedOrders , poSummary.ordered_on AS lastOrderedOnDate,poSummary.total_quantity,poSummary.quantity_received,poSummary.POAmountRejected FROM ( SELECT temp.asin_bk, temp.asin_sk, temp.asinId , DATE (to_char(po.date_sk, '99999999')) AS ordered_on, SUM( po.quantity_submitted)AS submittedOrders, SUM( po.quantity_accepted) AS acceptedOrders, SUM( po.total_quantity) AS total_quantity, SUM( po.quantity_received) quantity_received, ((SUM( po.quantity_submitted) - SUM( po.quantity_accepted) - SUM( po.quantity_received)) * max( po.unit_cost)) POAmountRejected FROM #tempPOsGrid temp INNER JOIN vc.fact_po_weekly po ON po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = TRUE AND po.STATUS IN ( 'Submitted', 'Closed', 'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate AND po.vendor IN (:vendorCodes)  GROUP BY temp.asinId,temp.asin_bk,temp.asin_sk, po.date_sk ) poSummary) MAIN  LEFT JOIN ams.t_asin_segmentation_detail asinSeg ON main.asinId = asinSeg.asin_id AND asinSeg.asin_segmentation_value_id = :priorityAsinSegmentId AND asinSeg.is_active = 'Y' AND asinSeg.is_deleted = 'N'   GROUP BY MAIN.lastOrderedOnDate,MAIN.asinId,MAIN.asin_bk , asinSeg.id ORDER BY shippedunits DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";
        final String EXPECTED_OUTPUT_QUERY_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES = "SELECT result.totalCount, result.segmentation_label ,result.segmentation_value ,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER (PARTITION BY 1) totalCount ,tas.segmentation_label ,tas.segmentation_value ,main.lastOrderedOnDate ,sum(main.submittedOrders) Submitted ,sum(main.quantity_received) Received ,sum(main.acceptedOrders) Accepted ,sum(main.total_quantity) total_quantity ,((sum(main.submittedOrders) - sum(main.acceptedOrders))::NUMERIC(18, 6) / nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage, ((SUM(main.submittedOrders) - SUM(main.acceptedOrders) - SUM(main.quantity_received)) * max(main.unit_cost)) POAmountRejected   FROM ( SELECT poSummary.asinId ,poSummary.submittedOrders ,poSummary.acceptedOrders ,poSummary.ordered_on AS lastOrderedOnDate ,poSummary.total_quantity, poSummary.quantity_received, poSummary.unit_cost FROM ( SELECT temp.asinId , date(to_char(po.date_sk,'99999999')) AS ordered_on ,SUM(po.quantity_submitted) AS submittedOrders ,SUM(po.quantity_accepted) AS acceptedOrders ,SUM(po.total_quantity) AS total_quantity ,SUM(po.quantity_received) quantity_received, max(po.unit_cost) unit_cost FROM #tempPOsGrid temp INNER JOIN vc.fact_po_weekly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = true AND po.STATUS IN ( 'Submitted' ,'Closed' ,'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate AND po.vendor IN (:vendorCodes)  GROUP BY temp.asinId, po.date_sk ) poSummary ) main INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = main.asinId   GROUP BY main.lastOrderedOnDate ,tas.segmentation_label ,tas.segmentation_value ORDER BY unhealthyInventory DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";
        final String JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_PO_NUMBERS =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"Priority ASIN\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"poNumber\":\"1RVQY2NE,7851XXRN,4GZ4J1LS,7WQC16ZX,1N7N2ERN,1IQS25WG,1EFAFHVZ,11ZTO5XE\"}";

        final String JSON_INPUT_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_PO_NUMBERS =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"DATE\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"poNumber\":\"1RVQY2NE,7851XXRN,4GZ4J1LS,7WQC16ZX,1N7N2ERN,1IQS25WG,1EFAFHVZ,11ZTO5XE\"}";


        final String EXPECTED_OUTPUT_QUERY_WITH_PO_NUMBERS = "SELECT result.totalCount, result.asin_bk, result.asinId,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.priorityAsin, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER ( PARTITION BY 1 ) totalCount,main.asin_bk ,main.asinId,main.lastOrderedOnDate,sum(main.submittedOrders) Submitted,sum(main.quantity_received) Received,sum(main.acceptedOrders) Accepted,sum(main.total_quantity) total_quantity, ((sum(main.submittedOrders) - sum(main.acceptedOrders)) ::NUMERIC(18, 6)/ nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage ,(sum( main.POAmountRejected)) POAmountRejected , CASE WHEN asinSeg.id IS NULL THEN FALSE ELSE TRUE END AS priorityAsin    FROM ( SELECT poSummary.asin_bk,poSummary.asin_sk,poSummary.asinId, poSummary.submittedOrders, poSummary.acceptedOrders , poSummary.ordered_on AS lastOrderedOnDate,poSummary.total_quantity,poSummary.quantity_received,poSummary.POAmountRejected FROM ( SELECT temp.asin_bk, temp.asin_sk, temp.asinId , DATE (to_char(po.date_sk, '99999999')) AS ordered_on, SUM( po.quantity_submitted)AS submittedOrders, SUM( po.quantity_accepted) AS acceptedOrders, SUM( po.total_quantity) AS total_quantity, SUM( po.quantity_received) quantity_received, ((SUM( po.quantity_submitted) - SUM( po.quantity_accepted) - SUM( po.quantity_received)) * max( po.unit_cost)) POAmountRejected FROM #tempPOsGrid temp INNER JOIN vc.fact_po_daily po ON po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = TRUE AND po.STATUS IN ( 'Submitted', 'Closed', 'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate   AND po.ponumber IN(:poNumbers) GROUP BY temp.asinId,temp.asin_bk,temp.asin_sk, po.date_sk ) poSummary) MAIN  LEFT JOIN ams.t_asin_segmentation_detail asinSeg ON main.asinId = asinSeg.asin_id AND asinSeg.asin_segmentation_value_id = :priorityAsinSegmentId AND asinSeg.is_active = 'Y' AND asinSeg.is_deleted = 'N'   GROUP BY MAIN.lastOrderedOnDate,MAIN.asinId,MAIN.asin_bk , asinSeg.id ORDER BY priorityAsin DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";

        final String EXPECTED_OUTPUT_QUERY_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_PO_NUMBERS = "SELECT result.totalCount, result.segmentation_label ,result.segmentation_value ,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER (PARTITION BY 1) totalCount ,tas.segmentation_label ,tas.segmentation_value ,main.lastOrderedOnDate ,sum(main.submittedOrders) Submitted ,sum(main.quantity_received) Received ,sum(main.acceptedOrders) Accepted ,sum(main.total_quantity) total_quantity ,((sum(main.submittedOrders) - sum(main.acceptedOrders))::NUMERIC(18, 6) / nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage, ((SUM(main.submittedOrders) - SUM(main.acceptedOrders) - SUM(main.quantity_received)) * max(main.unit_cost)) POAmountRejected   FROM ( SELECT poSummary.asinId ,poSummary.submittedOrders ,poSummary.acceptedOrders ,poSummary.ordered_on AS lastOrderedOnDate ,poSummary.total_quantity, poSummary.quantity_received, poSummary.unit_cost FROM ( SELECT temp.asinId , date(to_char(po.date_sk,'99999999')) AS ordered_on ,SUM(po.quantity_submitted) AS submittedOrders ,SUM(po.quantity_accepted) AS acceptedOrders ,SUM(po.total_quantity) AS total_quantity ,SUM(po.quantity_received) quantity_received, max(po.unit_cost) unit_cost FROM #tempPOsGrid temp INNER JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = true AND po.STATUS IN ( 'Submitted' ,'Closed' ,'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate   AND po.ponumber IN(:poNumbers) GROUP BY temp.asinId, po.date_sk ) poSummary ) main INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = main.asinId   GROUP BY main.lastOrderedOnDate ,tas.segmentation_label ,tas.segmentation_value ORDER BY lastOrderedOnDate DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";

        final String JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"Date\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"poNumber\":\"1RVQY2NE,7851XXRN,4GZ4J1LS,7WQC16ZX,1N7N2ERN,1IQS25WG,1EFAFHVZ,11ZTO5XE\",\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";

        final String JSON_INPUT_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"poNumber\":\"1RVQY2NE,7851XXRN,4GZ4J1LS,7WQC16ZX,1N7N2ERN,1IQS25WG,1EFAFHVZ,11ZTO5XE\",\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";

        final String EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES_AND_PO_NUMBERS = "SELECT result.totalCount, result.asin_bk, result.asinId,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.priorityAsin, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER ( PARTITION BY 1 ) totalCount,main.asin_bk ,main.asinId,main.lastOrderedOnDate,sum(main.submittedOrders) Submitted,sum(main.quantity_received) Received,sum(main.acceptedOrders) Accepted,sum(main.total_quantity) total_quantity, ((sum(main.submittedOrders) - sum(main.acceptedOrders)) ::NUMERIC(18, 6)/ nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage ,(sum( main.POAmountRejected)) POAmountRejected , CASE WHEN asinSeg.id IS NULL THEN FALSE ELSE TRUE END AS priorityAsin    FROM ( SELECT poSummary.asin_bk,poSummary.asin_sk,poSummary.asinId, poSummary.submittedOrders, poSummary.acceptedOrders , poSummary.ordered_on AS lastOrderedOnDate,poSummary.total_quantity,poSummary.quantity_received,poSummary.POAmountRejected FROM ( SELECT temp.asin_bk, temp.asin_sk, temp.asinId , DATE (to_char(po.date_sk, '99999999')) AS ordered_on, SUM( po.quantity_submitted)AS submittedOrders, SUM( po.quantity_accepted) AS acceptedOrders, SUM( po.total_quantity) AS total_quantity, SUM( po.quantity_received) quantity_received, ((SUM( po.quantity_submitted) - SUM( po.quantity_accepted) - SUM( po.quantity_received)) * max( po.unit_cost)) POAmountRejected FROM #tempPOsGrid temp INNER JOIN vc.fact_po_daily po ON po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = TRUE AND po.STATUS IN ( 'Submitted', 'Closed', 'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate AND po.vendor IN (:vendorCodes)  AND po.ponumber IN(:poNumbers) GROUP BY temp.asinId,temp.asin_bk,temp.asin_sk, po.date_sk ) poSummary) MAIN  LEFT JOIN ams.t_asin_segmentation_detail asinSeg ON main.asinId = asinSeg.asin_id AND asinSeg.asin_segmentation_value_id = :priorityAsinSegmentId AND asinSeg.is_active = 'Y' AND asinSeg.is_deleted = 'N'   GROUP BY MAIN.lastOrderedOnDate,MAIN.asinId,MAIN.asin_bk , asinSeg.id ORDER BY lastOrderedOnDate DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";
        final String EXPECTED_OUTPUT_QUERY_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS = "SELECT result.totalCount, result.segmentation_label ,result.segmentation_value ,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER (PARTITION BY 1) totalCount ,tas.segmentation_label ,tas.segmentation_value ,main.lastOrderedOnDate ,sum(main.submittedOrders) Submitted ,sum(main.quantity_received) Received ,sum(main.acceptedOrders) Accepted ,sum(main.total_quantity) total_quantity ,((sum(main.submittedOrders) - sum(main.acceptedOrders))::NUMERIC(18, 6) / nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage, ((SUM(main.submittedOrders) - SUM(main.acceptedOrders) - SUM(main.quantity_received)) * max(main.unit_cost)) POAmountRejected   FROM ( SELECT poSummary.asinId ,poSummary.submittedOrders ,poSummary.acceptedOrders ,poSummary.ordered_on AS lastOrderedOnDate ,poSummary.total_quantity, poSummary.quantity_received, poSummary.unit_cost FROM ( SELECT temp.asinId , date(to_char(po.date_sk,'99999999')) AS ordered_on ,SUM(po.quantity_submitted) AS submittedOrders ,SUM(po.quantity_accepted) AS acceptedOrders ,SUM(po.total_quantity) AS total_quantity ,SUM(po.quantity_received) quantity_received, max(po.unit_cost) unit_cost FROM #tempPOsGrid temp INNER JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = true AND po.STATUS IN ( 'Submitted' ,'Closed' ,'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate AND po.vendor IN (:vendorCodes)  AND po.ponumber IN(:poNumbers) GROUP BY temp.asinId, po.date_sk ) poSummary ) main INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = main.asinId   GROUP BY main.lastOrderedOnDate ,tas.segmentation_label ,tas.segmentation_value ORDER BY lastOrderedOnDate DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";

        final String JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_NULL =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":null},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"poNumber\":\"1RVQY2NE,7851XXRN,4GZ4J1LS,7WQC16ZX,1N7N2ERN,1IQS25WG,1EFAFHVZ,11ZTO5XE\",\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";
        final String EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_NULL  = "SELECT result.totalCount, result.asin_bk, result.asinId,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.priorityAsin, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER ( PARTITION BY 1 ) totalCount,main.asin_bk ,main.asinId,main.lastOrderedOnDate,sum(main.submittedOrders) Submitted,sum(main.quantity_received) Received,sum(main.acceptedOrders) Accepted,sum(main.total_quantity) total_quantity, ((sum(main.submittedOrders) - sum(main.acceptedOrders)) ::NUMERIC(18, 6)/ nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage ,(sum( main.POAmountRejected)) POAmountRejected , CASE WHEN asinSeg.id IS NULL THEN FALSE ELSE TRUE END AS priorityAsin    FROM ( SELECT poSummary.asin_bk,poSummary.asin_sk,poSummary.asinId, poSummary.submittedOrders, poSummary.acceptedOrders , poSummary.ordered_on AS lastOrderedOnDate,poSummary.total_quantity,poSummary.quantity_received,poSummary.POAmountRejected FROM ( SELECT temp.asin_bk, temp.asin_sk, temp.asinId , DATE (to_char(po.date_sk, '99999999')) AS ordered_on, SUM( po.quantity_submitted)AS submittedOrders, SUM( po.quantity_accepted) AS acceptedOrders, SUM( po.total_quantity) AS total_quantity, SUM( po.quantity_received) quantity_received, ((SUM( po.quantity_submitted) - SUM( po.quantity_accepted) - SUM( po.quantity_received)) * max( po.unit_cost)) POAmountRejected FROM #tempPOsGrid temp INNER JOIN vc.fact_po_daily po ON po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = TRUE AND po.STATUS IN ( 'Submitted', 'Closed', 'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate AND po.vendor IN (:vendorCodes)  AND po.ponumber IN(:poNumbers) GROUP BY temp.asinId,temp.asin_bk,temp.asin_sk, po.date_sk ) poSummary) MAIN  LEFT JOIN ams.t_asin_segmentation_detail asinSeg ON main.asinId = asinSeg.asin_id AND asinSeg.asin_segmentation_value_id = :priorityAsinSegmentId AND asinSeg.is_active = 'Y' AND asinSeg.is_deleted = 'N'   GROUP BY MAIN.lastOrderedOnDate,MAIN.asinId,MAIN.asin_bk , asinSeg.id ORDER BY 1 DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";
        final String JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_ASIN =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":null,\"orderAttribute\":\"ASIN\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"poNumber\":\"1RVQY2NE,7851XXRN,4GZ4J1LS,7WQC16ZX,1N7N2ERN,1IQS25WG,1EFAFHVZ,11ZTO5XE\",\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";
        final String EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_ASIN  = "SELECT result.totalCount, result.asin_bk, result.asinId,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.priorityAsin, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER ( PARTITION BY 1 ) totalCount,main.asin_bk ,main.asinId,main.lastOrderedOnDate,sum(main.submittedOrders) Submitted,sum(main.quantity_received) Received,sum(main.acceptedOrders) Accepted,sum(main.total_quantity) total_quantity, ((sum(main.submittedOrders) - sum(main.acceptedOrders)) ::NUMERIC(18, 6)/ nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage ,(sum( main.POAmountRejected)) POAmountRejected , CASE WHEN asinSeg.id IS NULL THEN FALSE ELSE TRUE END AS priorityAsin    FROM ( SELECT poSummary.asin_bk,poSummary.asin_sk,poSummary.asinId, poSummary.submittedOrders, poSummary.acceptedOrders , poSummary.ordered_on AS lastOrderedOnDate,poSummary.total_quantity,poSummary.quantity_received,poSummary.POAmountRejected FROM ( SELECT temp.asin_bk, temp.asin_sk, temp.asinId , DATE (to_char(po.date_sk, '99999999')) AS ordered_on, SUM( po.quantity_submitted)AS submittedOrders, SUM( po.quantity_accepted) AS acceptedOrders, SUM( po.total_quantity) AS total_quantity, SUM( po.quantity_received) quantity_received, ((SUM( po.quantity_submitted) - SUM( po.quantity_accepted) - SUM( po.quantity_received)) * max( po.unit_cost)) POAmountRejected FROM #tempPOsGrid temp INNER JOIN vc.fact_po_daily po ON po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = TRUE AND po.STATUS IN ( 'Submitted', 'Closed', 'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate AND po.vendor IN (:vendorCodes)  AND po.ponumber IN(:poNumbers) GROUP BY temp.asinId,temp.asin_bk,temp.asin_sk, po.date_sk ) poSummary) MAIN  LEFT JOIN ams.t_asin_segmentation_detail asinSeg ON main.asinId = asinSeg.asin_id AND asinSeg.asin_segmentation_value_id = :priorityAsinSegmentId AND asinSeg.is_active = 'Y' AND asinSeg.is_deleted = 'N'   GROUP BY MAIN.lastOrderedOnDate,MAIN.asinId,MAIN.asin_bk , asinSeg.id ORDER BY MAIN.asin_bk DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";
        final String JSON_INPUT_BRAND_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_BRAND =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":null,\"orderAttribute\":\"BRAND\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"BRAND\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\"],\"poNumber\":\"1RVQY2NE,7851XXRN,4GZ4J1LS,7WQC16ZX,1N7N2ERN,1IQS25WG,1EFAFHVZ,11ZTO5XE\",\"vendorCodes\":[\"AG102\",\"APUAN\",\"FX4GP\",\"HEHE8\",\"HEHE9\",\"HES3T\",\"HESGW\",\"HETK9\",\"HEUOG\",\"KRAVF\",\"SCGUA\",\"SKIQX\",\"SKJE1\"]}";
        final String EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_BRAND  = "SELECT result.totalCount, result.segmentation_label ,result.segmentation_value ,result.lastOrderedOnDate , result.Accepted, result.POAmountRejected, result.Received, result.rejectedPoPercentage, result.Submitted FROM ( SELECT COUNT(*) OVER (PARTITION BY 1) totalCount ,tas.segmentation_label ,tas.segmentation_value ,main.lastOrderedOnDate ,sum(main.submittedOrders) Submitted ,sum(main.quantity_received) Received ,sum(main.acceptedOrders) Accepted ,sum(main.total_quantity) total_quantity ,((sum(main.submittedOrders) - sum(main.acceptedOrders))::NUMERIC(18, 6) / nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage, ((SUM(main.submittedOrders) - SUM(main.acceptedOrders) - SUM(main.quantity_received)) * max(main.unit_cost)) POAmountRejected   FROM ( SELECT poSummary.asinId ,poSummary.submittedOrders ,poSummary.acceptedOrders ,poSummary.ordered_on AS lastOrderedOnDate ,poSummary.total_quantity, poSummary.quantity_received, poSummary.unit_cost FROM ( SELECT temp.asinId , date(to_char(po.date_sk,'99999999')) AS ordered_on ,SUM(po.quantity_submitted) AS submittedOrders ,SUM(po.quantity_accepted) AS acceptedOrders ,SUM(po.total_quantity) AS total_quantity ,SUM(po.quantity_received) quantity_received, max(po.unit_cost) unit_cost FROM #tempPOsGrid temp INNER JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = true AND po.STATUS IN ( 'Submitted' ,'Closed' ,'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate AND po.vendor IN (:vendorCodes)  AND po.ponumber IN(:poNumbers) GROUP BY temp.asinId, po.date_sk ) poSummary ) main INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = main.asinId   GROUP BY main.lastOrderedOnDate ,tas.segmentation_label ,tas.segmentation_value ORDER BY segmentation_value DESC NULLS LAST LIMIT 100 OFFSET 0 ) result;";
        String selectString = StringUtils.EMPTY;



        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_GROUP_BY_OPTION, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        String query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY, query);

        // other than ASIN group by option



        filter = OBJECT_MAPPER.readValue(JSON_INPUT_OTHER_THAN_ASIN_GROUP_BY_OPTION, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_OTHER_THAN_ASIN_GROUP_BY_OPTION, query);

        // WITH VENDOR CODES
        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES, query);

        // other than ASIN group by option with vendor codes



        filter = OBJECT_MAPPER.readValue(JSON_INPUT_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES, query);

        // WITH PO Numbers
        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_PO_NUMBERS, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_WITH_PO_NUMBERS, query);

        // other than ASIN group by option with PO Numbers



        filter = OBJECT_MAPPER.readValue(JSON_INPUT_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_PO_NUMBERS, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_PO_NUMBERS, query);

        // WITH vendor codes & PO Numbers
        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES_AND_PO_NUMBERS, query);

        // other than ASIN group by option with vendor codes & PO Numbers



        filter = OBJECT_MAPPER.readValue(JSON_INPUT_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_OTHER_THAN_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS, query);

        // WITH vendor codes & PO Numbers & order attribute null
        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_NULL, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_NULL, query);

        // WITH vendor codes & PO Numbers & order attribute ASIN
        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_ASIN, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_ASIN, query);

        // WITH vendor codes & PO Numbers & order attribute BRAND
        filter = OBJECT_MAPPER.readValue(JSON_INPUT_BRAND_GROUP_BY_OPTION_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_BRAND, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        query = repository.getPurchaseOrdersGridQuery(filter, selectString, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_WITH_VENDOR_CODES_AND_PO_NUMBERS_ORDER_ATTRIBUTE_BRAND, query);

    }

    @Test
    public void testGetUnhealthyInventoryLeftJoinQuery() throws JsonProcessingException{

        final String JSON_INPUT_MONTHLY =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"MONTHLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";

        final String JSON_INPUT_WEEKLY =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";

        final String JSON_INPUT_DAILY = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":32,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"DAILY\",\"businessUnitId\":39,\"clientCategory\":\"PREMIUM\",\"dateRange\":{\"label\":\"Last 7 Days\",\"startDate\":\"2021-02-15T19:00:00.000Z\",\"endDate\":\"2021-02-21T19:00:00.000Z\"},\"startDate\":\"2021-02-16\",\"endDate\":\"2021-02-22\",\"groupByField\":\"Brand\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-22\",\"unitType\":\"UNITS\",\"vendorCodes\":[\"APUAN\",\"HEHE9\"],\"poNumber\":\"3112IEKX,6HG12PRO\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";

        final String EXPECTED_OUTPUT_QUERY_DAILY = "LEFT JOIN ( SELECT dd.fulldate date_sk, sum(inv.unhealthyinventory) unhealthyinventory, tas.segmentation_label, tas.segmentation_value FROM vc.fact_arap_api_inventoryhealth_daily inv JOIN #tempPOsGrid tmp ON tmp.asin_sk = inv.asin_sk AND tmp.clientaccount_sk = inv.clientaccount_sk INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId JOIN ams.dimdate dd ON dd.datekey = inv.date_sk WHERE inv.date_sk BETWEEN :startDate AND :endDate AND inv.iscurrent = true AND inv.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, tas.segmentation_label, tas.segmentation_value) health ON health.date_sk = main.lastOrderedOnDate and health.segmentation_label = tas.segmentation_label and health.segmentation_value = tas.segmentation_value ";
        final String EXPECTED_OUTPUT_QUERY_MONTHLY = "LEFT JOIN ( SELECT dd.fulldate date_sk ,sum(inv.unhealthyinventory) unhealthyinventory , inv.asin_sk FROM vc.fact_arap_api_inventoryhealth_monthly inv JOIN #tempPOsGrid tmp ON tmp.asin_sk = inv.asin_sk AND tmp.clientaccount_sk = inv.clientaccount_sk  JOIN ams.dimdate dd ON dd.datekey = inv.date_sk WHERE inv.date_sk BETWEEN :startDate AND :endDate AND inv.iscurrent = true AND inv.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, inv.asin_sk ) health ON health.date_sk = main.lastOrderedOnDate and health.asin_sk = main.asin_sk ";
        final String EXPECTED_OUTPUT_QUERY_WEEKLY = "LEFT JOIN ( SELECT dd.fulldate date_sk, sum(inv.unhealthyinventory) unhealthyinventory, inv.asin_sk FROM vc.fact_arap_api_inventoryhealth_weekly inv JOIN #tempPOsGrid tmp ON tmp.asin_sk = inv.asin_sk AND tmp.clientaccount_sk = inv.clientaccount_sk  JOIN ams.dimdate dd ON dd.weekofmonth = inv.date_sk WHERE inv.date_sk BETWEEN :startDate AND :endDate AND inv.iscurrent = true AND inv.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, inv.asin_sk) health ON health.date_sk = main.lastOrderedOnDate and health.asin_sk = main.asin_sk";
        String selectString = StringUtils.EMPTY;



        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_MONTHLY, PoAndInventoryFilter.class);

        if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
            selectString = StringUtils.join(filter.getMetrics(), ", result.");
            selectString = ", result." + selectString;
            selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
        }

        boolean unhealthInventoryRequired = selectString.contains("unhealthyInventory");

        String query = repository.getUnhealthyInventoryLeftJoinQuery(filter, unhealthInventoryRequired);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_MONTHLY, query);

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_WEEKLY, PoAndInventoryFilter.class);

        query = repository.getUnhealthyInventoryLeftJoinQuery(filter, unhealthInventoryRequired);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_WEEKLY, query);

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_DAILY, PoAndInventoryFilter.class);

        query = repository.getUnhealthyInventoryLeftJoinQuery(filter, unhealthInventoryRequired);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_DAILY, query);

    }

    @Test
    public void testGetShippedUnitsLeftJoinQuery() throws JsonProcessingException{

        final String JSON_INPUT_MONTHLY =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"MONTHLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";

        final String JSON_INPUT_WEEKLY =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"ASIN\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";

        final String JSON_INPUT_DAILY = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":32,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"DAILY\",\"businessUnitId\":39,\"clientCategory\":\"PREMIUM\",\"dateRange\":{\"label\":\"Last 7 Days\",\"startDate\":\"2021-02-15T19:00:00.000Z\",\"endDate\":\"2021-02-21T19:00:00.000Z\"},\"startDate\":\"2021-02-16\",\"endDate\":\"2021-02-22\",\"groupByField\":\"Brand\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-22\",\"unitType\":\"UNITS\",\"vendorCodes\":[\"APUAN\",\"HEHE9\"],\"poNumber\":\"3112IEKX,6HG12PRO\",\"metrics\":[]}";

        final String EXPECTED_OUTPUT_QUERY_DAILY = "LEFT JOIN ( SELECT dd.fulldate date_sk ,sum(cogs.shippedunits) shippedunits , tas.segmentation_label, tas.segmentation_value FROM vc.fact_arap_api_salesdiagnostic_shippedcogs_daily cogs JOIN #tempPOsGrid tmp ON tmp.asin_sk = cogs.asin_sk AND tmp.clientaccount_sk = cogs.clientaccount_sk INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId JOIN ams.dimdate dd ON dd.datekey = cogs.date_sk WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, tas.segmentation_label, tas.segmentation_value  ) units ON units.date_sk = main.lastOrderedOnDate and units.segmentation_label = tas.segmentation_label and units.segmentation_value = tas.segmentation_value ";
        final String EXPECTED_OUTPUT_QUERY_MONTHLY = "LEFT JOIN ( SELECT dd.fulldate date_sk ,sum(cogs.shippedunits) shippedunits , cogs.asin_sk FROM vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly cogs JOIN #tempPOsGrid tmp ON tmp.asin_sk = cogs.asin_sk AND tmp.clientaccount_sk = cogs.clientaccount_sk  JOIN ams.dimdate dd ON dd.datekey = cogs.date_sk WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, cogs.asin_sk  ) units ON units.date_sk = main.lastOrderedOnDate and units.asin_sk = main.asin_sk ";
        final String JSON_INPUT_MONTHLY_HYBRID =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"lastOrderedOnDate\",\"orderAscending\":false},\"interval\":\"MONTHLY\",\"businessUnitId\":247,\"clientCategory\":\"HYBRID\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[{\"segmentationTypeId\":3909,\"segmentationValues\":[8732]}],\"obsoleteAsinTypeId\":3909,\"priorityAsinSegmentId\":4252,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"],\"asinIds\":[]}";

        final String JSON_INPUT_WEEKLY_HYBRID =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"lastOrderedOnDate\",\"orderAscending\":false},\"interval\":\"WEEKLY\",\"businessUnitId\":247,\"clientCategory\":\"HYBRID\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[{\"segmentationTypeId\":3909,\"segmentationValues\":[8732]}],\"obsoleteAsinTypeId\":3909,\"priorityAsinSegmentId\":4252,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"],\"asinIds\":[]}";

        final String JSON_INPUT_DAILY_HYBRID =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"lastOrderedOnDate\",\"orderAscending\":false},\"interval\":\"DAILY\",\"businessUnitId\":247,\"clientCategory\":\"HYBRID\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[{\"segmentationTypeId\":3909,\"segmentationValues\":[8732]}],\"obsoleteAsinTypeId\":3909,\"priorityAsinSegmentId\":4252,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"],\"asinIds\":[]}";


        final String EXPECTED_OUTPUT_QUERY_WEEKLY = "LEFT JOIN ( SELECT dd.fulldate date_sk, sum(cogs.shippedunits) shippedunits, cogs.asin_sk from vc.fact_arap_api_salesdiagnostic_shippedcogs_weekly cogs join #tempPOsGrid tmp on tmp.asin_sk = cogs.asin_sk and tmp.clientaccount_sk = cogs.clientaccount_sk  join ams.dimdate dd on dd.weekofmonth = cogs.date_sk where cogs.date_sk between :startDate and :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName group by dd.fulldate, cogs.asin_sk ) units ON units.date_sk = main.lastOrderedOnDate and units.asin_sk = main.asin_sk ";
        final String EXPECTED_OUTPUT_QUERY_HYBRID_MONTHLY = "LEFT JOIN ( SELECT date_sk, shippedunits, segmentation_label, segmentation_value FROM ( (SELECT dd.fulldate date_sk ,sum(cogs.shippedunits) shippedunits , tas.segmentation_label, tas.segmentation_value FROM vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly cogs JOIN #tempPOsGrid tmp ON tmp.asin_sk = cogs.asin_sk AND tmp.clientaccount_sk = cogs.clientaccount_sk INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId JOIN ams.dimdate dd ON dd.datekey = cogs.date_sk WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, tas.segmentation_label, tas.segmentation_value ) UNION ALL (SELECT dd.fulldate date_sk ,sum(cogs.shippedunits) shippedunits , tas.segmentation_label, tas.segmentation_value FROM vc.fact_arab_api_salesdiagnostic_shippedunits_monthly cogs JOIN #tempPOsGrid tmp ON tmp.asin_sk = cogs.asin_sk AND tmp.clientaccount_sk = cogs.clientaccount_sk INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId JOIN ams.dimdate dd ON dd.datekey = cogs.date_sk WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, tas.segmentation_label, tas.segmentation_value )) ) units ON units.date_sk = main.lastOrderedOnDate and units.segmentation_label = tas.segmentation_label and units.segmentation_value = tas.segmentation_value ";
        final String EXPECTED_OUTPUT_QUERY_HYBRID_WEEKLY = "LEFT JOIN ( SELECT date_sk, shippedunits, segmentation_label, segmentation_value FROM ( (SELECT dd.fulldate date_sk, sum(cogs.shippedunits) shippedunits, segmentation_label, segmentation_value from vc.fact_arap_api_salesdiagnostic_shippedcogs_weekly cogs join #tempPOsGrid tmp on tmp.asin_sk = cogs.asin_sk and tmp.clientaccount_sk = cogs.clientaccount_sk INNER JOIN #tempAsinSegmentation tas on tas.asin_id = tmp.asinId join ams.dimdate dd on dd.weekofmonth = cogs.date_sk where cogs.date_sk between :startDate and :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName group by dd.fulldate, tas.segmentation_label, tas.segmentation_value) UNION ALL (SELECT dd.fulldate date_sk, sum(cogs.shippedunits) shippedunits, segmentation_label, segmentation_value from vc.fact_arab_api_salesdiagnostic_shippedunits_weekly cogs join #tempPOsGrid tmp on tmp.asin_sk = cogs.asin_sk and tmp.clientaccount_sk = cogs.clientaccount_sk INNER JOIN #tempAsinSegmentation tas on tas.asin_id = tmp.asinId join ams.dimdate dd on dd.weekofmonth = cogs.date_sk where cogs.date_sk between :startDate and :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName group by dd.fulldate, tas.segmentation_label, tas.segmentation_value)) ) units ON units.date_sk = main.lastOrderedOnDate and units.segmentation_label = tas.segmentation_label and units.segmentation_value = tas.segmentation_value ";
        final String EXPECTED_OUTPUT_QUERY_HYBRID_DAILY = "LEFT JOIN ( SELECT date_sk, shippedunits, segmentation_label, segmentation_value FROM ( (SELECT dd.fulldate date_sk ,sum(cogs.shippedunits) shippedunits , tas.segmentation_label, tas.segmentation_value FROM vc.fact_arap_api_salesdiagnostic_shippedcogs_daily cogs JOIN #tempPOsGrid tmp ON tmp.asin_sk = cogs.asin_sk AND tmp.clientaccount_sk = cogs.clientaccount_sk INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId JOIN ams.dimdate dd ON dd.datekey = cogs.date_sk WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, tas.segmentation_label, tas.segmentation_value ) UNION ALL (SELECT dd.fulldate date_sk ,sum(cogs.shippedunits) shippedunits , tas.segmentation_label, tas.segmentation_value FROM vc.fact_arab_api_salesdiagnostic_shippedunits_daily cogs JOIN #tempPOsGrid tmp ON tmp.asin_sk = cogs.asin_sk AND tmp.clientaccount_sk = cogs.clientaccount_sk INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId JOIN ams.dimdate dd ON dd.datekey = cogs.date_sk WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.iscurrent = true AND cogs.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, tas.segmentation_label, tas.segmentation_value )) ) units ON units.date_sk = main.lastOrderedOnDate and units.segmentation_label = tas.segmentation_label and units.segmentation_value = tas.segmentation_value ";
        PoAndInventoryDashboardRepositoryImpl repository = new PoAndInventoryDashboardRepositoryImpl();

        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_MONTHLY, PoAndInventoryFilter.class);

        String query = repository.getShippedUnitsLeftJoinQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_MONTHLY, query);

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_WEEKLY, PoAndInventoryFilter.class);

        query = repository.getShippedUnitsLeftJoinQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_WEEKLY, query);

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_DAILY, PoAndInventoryFilter.class);

        query = repository.getShippedUnitsLeftJoinQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_DAILY, query);

        // HYBRID

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_MONTHLY_HYBRID, PoAndInventoryFilter.class);

        query = repository.getShippedUnitsLeftJoinQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_HYBRID_MONTHLY, query);

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_WEEKLY_HYBRID, PoAndInventoryFilter.class);

        query = repository.getShippedUnitsLeftJoinQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_HYBRID_WEEKLY, query);

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_DAILY_HYBRID, PoAndInventoryFilter.class);

        query = repository.getShippedUnitsLeftJoinQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_QUERY_HYBRID_DAILY, query);
    }

    public void testGraphTempTable() throws JsonProcessingException {

        final String JSON_INPUT_TEMP_TABLE =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\"}";

        final String EXPECTED_OUTPUT_TEMP_TABLE = "DROP TABLE IF EXISTS #tempPOs;  CREATE TABLE #tempPOs ( businessunit_sk CHAR(32) ENCODE ZSTD, client_sk CHAR(32) ENCODE ZSTD, countryregion CHAR(32) ENCODE ZSTD, asin_bk CHAR(32) ENCODE ZSTD, clientaccount_bk INTEGER ENCODE DELTA, link_client_account_asin_sk CHAR(32) ENCODE ZSTD, vendor_id INTEGER ENCODE DELTA, fytd_start DATE ENCODE DELTA, lfytd_start DATE ENCODE DELTA, fytd_end DATE ENCODE DELTA, lfytd_end DATE ENCODE DELTA, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL INTERLEAVED SORTKEY (vendor_id, client_sk, countryregion, fytd_start, fytd_end, lfytd_start, lfytd_end);  INSERT INTO #tempPOs SELECT DISTINCT dimBusinessUnit.businessunit_sk, dimClient.client_sk, dimCountry.countryregion, dimAsin.asin_bk, dimClientAccount.clientaccount_bk, linkClientAccountAsin.link_clientaccount_asin_sk, clientAccount.vendor_id_old, ams.get_fiscal_start_date_from_month_and_day(client.fiscal_year_start_month, client.fiscal_year_start_day) fytdStart, CAST(DATEADD(YEAR, -1, TO_DATE( ams.get_fiscal_start_date_from_month_and_day(client.fiscal_year_start_month, client.fiscal_year_start_day), 'YYYY-MM-DD')) AS DATE) lfytdStart, CAST(GETDATE() AS DATE) fytdEnd, CAST(DATEADD(YEAR, -1, GETDATE()) AS DATE) lfytdEnd, clientAccount.name FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.link_clientaccount_asin linkClientAccountAsin ON linkClientAccountAsin.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkClientAccountAsin.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN vc.dim_asin dimAsin ON dimAsin.asin_sk = linkClientAccountAsin.asin_sk INNER JOIN ams.t_client client ON client.id = dimClient.client_bk INNER JOIN ams.t_asin tAsin ON tAsin.asin = dimAsin.asin_bk AND tAsin.client_account_id = dimClientAccount.clientaccount_bk AND tAsin.is_active = 'Y' AND tAsin.is_deleted = 'N' INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk  WHERE dimBusinessUnit.businessunit_bk = 39  AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND linkClientAccountAsin.isactive = TRUE AND dimClientAccount.isactive = TRUE AND dimAsin.isactive = TRUE AND client.is_active = 'Y' AND client.is_deleted = 'N' AND clientAccount.is_active = 'Y'   AND EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail A INNER JOIN ams.t_asin_segmentation_value B ON A.asin_segmentation_value_id = B.id INNER JOIN ams.t_asin_segmentation_type C ON B.asin_segmentation_type_id = C.id INNER JOIN ams.t_asin D ON A.asin_id = D.id WHERE C.business_unit_id = 39 AND D.asin = dimAsin.asin_bk AND D.client_account_id = dimClientAccount.clientaccount_bk AND A.is_active = 'Y' AND A.is_deleted = 'N' AND B.is_active = 'Y' AND B.is_deleted = 'N' AND C.is_active = 'Y' AND C.is_deleted = 'N' AND D.is_active = 'Y' AND D.is_deleted = 'N') AND NOT EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail asinSegDetail JOIN ams.t_asin_segmentation_value asinSegValue ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id JOIN ams.t_asin_segmentation_type asinSegType ON asinSegValue.asin_segmentation_type_id = asinSegType.id JOIN ams.t_asin asin ON asinSegDetail.asin_id = asin.id WHERE asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' AND asinSegValue.is_active = 'Y' AND asinSegValue.is_deleted = 'N' AND asin.is_active = 'Y' AND asin.is_deleted = 'N' AND asinSegType.id = 3829 AND asin.asin = dimAsin.asin_bk AND asin.client_account_id = dimClientAccount.clientaccount_bk);  ANALYZE #tempPOs;";



        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_TEMP_TABLE, PoAndInventoryFilter.class);

        //Filter Pre Processing
        filter = preProcessFilterForGraph(filter);

        String query = repository.generateTempTableSql(filter, Boolean.FALSE);

        Assert.assertEquals(EXPECTED_OUTPUT_TEMP_TABLE, query);

    }

    @Test
    public void testGraphTableQuery() throws JsonProcessingException {

        final String JSON_INPUT_GRAPH_WEEKLY =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"fytdStartDate\": \"20210101\",\"lfytdStartDate\":\"20200101\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\"}";

        LocalDate currentDate = LocalDate.now();
        String fytdEndDate = currentDate.toString().replaceAll("-", "");
        String lfytdEndDate = currentDate.minusYears(1).toString().replaceAll("-", "");

        String EXPECTED_OUTPUT_GRAPH_QUERY_WEEKLY = "SELECT 'FYTD_RESULTS' AS rowKey, NULL AS aggregatedOnDate, NULL AS aggregatedDay, NULL AS aggregatedWeekOrMonth, NULL AS aggregatedYear, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_weekly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = true AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :fytdStartDate AND :fytdEndDate   UNION ALL SELECT 'LFYTD_RESULTS' AS rowKey, NULL AS aggregatedOnDate, NULL AS aggregatedDay, NULL AS aggregatedWeekOrMonth, NULL AS aggregatedYear, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_weekly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :lfytdStartDate AND :lfytdEndDate   UNION ALL SELECT 'INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.firstdayofweek AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.firstdayofweek) AS aggregatedDay, dimDate.weekofyear AS aggregatedWeekOrMonth, dimDate.year_of_week AS aggregatedYear, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_weekly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open')  AND dimDate.date_sk BETWEEN :startDate AND :endDate  GROUP BY dimDate.firstdayofweek, dimDate.weekofyear, dimDate.year_of_week UNION ALL SELECT 'CURRENT_INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.firstdayofweek AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.firstdayofweek) AS aggregatedDay, dimDate.weekofyear AS aggregatedWeekOrMonth, dimDate.year_of_week AS aggregatedYear, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_weekly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :weeklyCurrentStartDate AND :weeklyCurrentEndDate  GROUP BY dimDate.firstdayofweek, dimDate.weekofyear, dimDate.year_of_week;";
        EXPECTED_OUTPUT_GRAPH_QUERY_WEEKLY = String.format(EXPECTED_OUTPUT_GRAPH_QUERY_WEEKLY,fytdEndDate,lfytdEndDate);



        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_GRAPH_WEEKLY, PoAndInventoryFilter.class);

        //Filter Pre Processing
        filter = preProcessFilterForGraph(filter);

        String query = repository.getAgregateDataQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_GRAPH_QUERY_WEEKLY, query);



        final String JSON_INPUT_GRAPH_MONTHLY =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":127,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"MONTHLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 6 Months\",\"startDate\":\"2020-07-31T19:00:00.000Z\",\"endDate\":\"2021-01-30T19:00:00.000Z\"},\"startDate\":\"2020-08-01\",\"endDate\":\"2021-01-31\",\"fytdStartDate\": \"20210101\",\"lfytdStartDate\":\"20200101\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3829,\"priorityAsinSegmentId\":1662,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-01\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[]}";

        String EXPECTED_OUTPUT_GRAPH_QUERY_MONTHLY = "SELECT 'FYTD_RESULTS' AS rowKey, NULL AS aggregatedOnDate, NULL AS aggregatedDay, NULL AS aggregatedWeekOrMonth, NULL AS aggregatedYear, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_monthly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = true AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :fytdStartDate AND :fytdEndDate   UNION ALL SELECT 'LFYTD_RESULTS' AS rowKey, NULL AS aggregatedOnDate, NULL AS aggregatedDay, NULL AS aggregatedWeekOrMonth, NULL AS aggregatedYear, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_monthly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :lfytdStartDate AND :lfytdEndDate   UNION ALL SELECT 'INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.firstdayofmonth AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.firstdayofmonth) AS aggregatedDay, dimDate.month AS aggregatedWeekOrMonth, dimDate.year AS aggregatedYear, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_monthly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open')  AND dimDate.date_sk BETWEEN :startDate AND :endDate  GROUP BY dimDate.firstdayofmonth, dimDate.month, dimDate.year UNION ALL SELECT 'CURRENT_INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.firstdayofmonth AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.firstdayofmonth) AS aggregatedDay, dimDate.month AS aggregatedWeekOrMonth, dimDate.year AS aggregatedYear, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_monthly po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :monthlyCurrentStartDate AND :monthlyCurrentEndDate  GROUP BY dimDate.firstdayofmonth, dimDate.month, dimDate.year;";
        EXPECTED_OUTPUT_GRAPH_QUERY_MONTHLY = String.format(EXPECTED_OUTPUT_GRAPH_QUERY_MONTHLY,fytdEndDate,lfytdEndDate);

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_GRAPH_MONTHLY, PoAndInventoryFilter.class);

        //Filter Pre Processing
        filter = preProcessFilterForGraph(filter);

        query = repository.getAgregateDataQuery(filter);

        Assert.assertEquals(EXPECTED_OUTPUT_GRAPH_QUERY_MONTHLY, query);

    }

    LocalDate getNormalizedStartDate(String dateToNormalize, Interval interval){
        LocalDate date = LocalDate.parse(dateToNormalize, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 1L) :
                interval == Interval.MONTHLY ? date.withDayOfMonth(1) :
                        interval == Interval.DAILY ? date : LocalDate.now();
    }

    LocalDate getNormalizedEndDate(String dateToNormalize, Interval interval) {
        LocalDate date = LocalDate.parse(dateToNormalize, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 7L) :
                interval == Interval.MONTHLY ? date.withDayOfMonth(date.lengthOfMonth()) :
                        interval == Interval.DAILY ? date : LocalDate.now();
    }

    public PoAndInventoryFilter preProcessFilterForGraph(PoAndInventoryFilter filter)
    {
        LocalDate startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval());
        LocalDate endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval());
        LocalDate previousPeriodStartDate;

        switch (filter.getInterval()) {

            case WEEKLY:

                WeekFields weekFields = WeekFields.of(DayOfWeek.SUNDAY, 4);

                int weekSpan = (int) (ChronoUnit.DAYS.between(startDate, endDate) + 1) / 7;

                previousPeriodStartDate = startDate.with(weekFields.dayOfWeek(), 1L).minusWeeks(weekSpan);

                filter.setStartDate(previousPeriodStartDate.toString());
                filter.setEndDate(endDate.toString());

                break;

            case MONTHLY:

                int monthSpan = (int) ChronoUnit.MONTHS.between(startDate, endDate) + 1;

                previousPeriodStartDate = startDate.minusMonths(monthSpan).withDayOfMonth(1);

                filter.setStartDate(previousPeriodStartDate.toString());
                filter.setEndDate(endDate.toString());

                break;
        }
        return filter;
    }


    @Test
    public void TestGenerateExportQueryByFilter() throws JsonProcessingException {
        String EXPECTED_QUERY_OUTPUT = "DROP TABLE IF EXISTS #tempPOs; !@#$% CREATE TABLE #tempPOs ( businessunit_bk INTEGER ENCODE DELTA, link_client_account_asin_sk CHAR(32) ENCODE ZSTD, clientaccount_bk INTEGER ENCODE DELTA, asin_bk CHAR(32) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD, profitability VARCHAR(20) ENCODE ZSTD) DISTSTYLE ALL INTERLEAVED SORTKEY (link_client_account_asin_sk, clientaccount_bk, asin_bk); !@#$% INSERT INTO #tempPOs SELECT bu.businessunit_bk, lca.link_clientaccount_asin_sk, ca.clientaccount_bk, asn.asin_bk, ca.clientaccountname, TPD.profitability FROM fw.populate_asin_segmentation_daily dim JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin \n" +
                " JOIN ams.T_PRODUCT_DETAILS AS TPD ON dim.asin_id = TPD.asin_id JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk AND asn.asin_sk = lca.asin_sk  WHERE asn.isactive = TRUE AND ca.isactive = TRUE AND bu.isactive = TRUE AND lca.isactive = TRUE AND bu.businessunit_bk = :businessUnitId    AND dim.fwcustomasinmetadata7 IS NULL  AND LOWER(TPD.profitability) IN (:profitability)  ; !@#$% ANALYZE #tempPOs;!@#$%SELECT tA.id AS asinId, po.vendor, tA.asin, tA.asin_title AS asinTitle,tT.client_account_name, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)), 2) AS cutRate,tT.profitability AS profitability FROM #tempPOs tT INNER JOIN vc.fact_po_weekly po ON po.link_clientaccount_asin_sk =tT.link_client_account_asin_sk INNER JOIN vc.dim_date dD ON dD.date_sk = po.date_sk INNER JOIN ams.t_asin tA ON tA.client_account_id =tT.clientaccount_bk AND tA.asin =tT.asin_bk INNER JOIN ams.t_asin_detail G ON G.asin_id = tA.id WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND tA.is_deleted = 'N' AND tA.is_active = 'Y' AND dD.date_sk BETWEEN :startDate AND :endDate   GROUP BY tA.asin, tA.asin_title, tA.id, po.vendor,tT.client_account_name,tT.profitability ORDER BY 3 DESC;";
        String EXPECTED_QUERY_NO_PROFIT_OUTPUT = "DROP TABLE IF EXISTS #tempPOs; !@#$% CREATE TABLE #tempPOs ( businessunit_bk INTEGER ENCODE DELTA, link_client_account_asin_sk CHAR(32) ENCODE ZSTD, clientaccount_bk INTEGER ENCODE DELTA, asin_bk CHAR(32) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD, profitability VARCHAR(20) ENCODE ZSTD) DISTSTYLE ALL INTERLEAVED SORTKEY (link_client_account_asin_sk, clientaccount_bk, asin_bk); !@#$% INSERT INTO #tempPOs SELECT bu.businessunit_bk, lca.link_clientaccount_asin_sk, ca.clientaccount_bk, asn.asin_bk, ca.clientaccountname, TPD.profitability FROM fw.populate_asin_segmentation_daily dim JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin \n" +
                " LEFT JOIN ams.T_PRODUCT_DETAILS AS TPD ON dim.asin_id = TPD.asin_id JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk AND asn.asin_sk = lca.asin_sk  WHERE asn.isactive = TRUE AND ca.isactive = TRUE AND bu.isactive = TRUE AND lca.isactive = TRUE AND bu.businessunit_bk = :businessUnitId    AND dim.fwcustomasinmetadata7 IS NULL  ; !@#$% ANALYZE #tempPOs;!@#$%SELECT tA.id AS asinId, po.vendor, tA.asin, tA.asin_title AS asinTitle,tT.client_account_name, SUM(po.quantity_submitted) AS submittedOrders, SUM(po.quantity_accepted) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)), 2) AS cutRate,tT.profitability AS profitability FROM #tempPOs tT INNER JOIN vc.fact_po_weekly po ON po.link_clientaccount_asin_sk =tT.link_client_account_asin_sk INNER JOIN vc.dim_date dD ON dD.date_sk = po.date_sk INNER JOIN ams.t_asin tA ON tA.client_account_id =tT.clientaccount_bk AND tA.asin =tT.asin_bk INNER JOIN ams.t_asin_detail G ON G.asin_id = tA.id WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND tA.is_deleted = 'N' AND tA.is_active = 'Y' AND dD.date_sk BETWEEN :startDate AND :endDate   GROUP BY tA.asin, tA.asin_title, tA.id, po.vendor,tT.client_account_name,tT.profitability ORDER BY 3 DESC;";
        String JSON_GENERATE_EXPORT_QUERY_NO_PROFIT_FILTER = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"lastOrderedOnDate\",\"orderAscending\":false},\"interval\":\"WEEKLY\",\"businessUnitId\":17,\"fytdStartDate\":\"20210701\",\"lfytdStartDate\":\"20200701\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-01-25T19:00:00.000Z\",\"endDate\":\"2020-04-24T19:00:00.000Z\"},\"startDate\":\"2020-01-26\",\"endDate\":\"2020-04-25\",\"groupByField\":\"Brand\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3811,\"priorityAsinSegmentId\":1053,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2020-04-19\",\"clientCategory\":\"PREMIUM\",\"exportType\":\"SUMMARY\"}";

        String JSON_GENERATE_EXPORT_QUERY_FILTER = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"lastOrderedOnDate\",\"orderAscending\":false},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"fytdStartDate\":\"20210701\",\"lfytdStartDate\":\"20190701\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2010-01-25T19:00:00.000Z\",\"endDate\":\"2020-04-24T19:00:00.000Z\"},\"startDate\":\"2019-01-26\",\"endDate\":\"2021-04-25\",\"groupByField\":\"Brand\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"profitability\":[\"High\",\"Low\",\"Medium\"],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3811,\"priorityAsinSegmentId\":1053,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2020-04-19\",\"clientCategory\":\"PREMIUM\",\"requiresProfitability\":true,\"exportType\":\"SUMMARY\"}";

        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_GENERATE_EXPORT_QUERY_FILTER, PoAndInventoryFilter.class);



        String query = repository.generateExportQueryByFilter(filter);

        Assert.assertEquals(EXPECTED_QUERY_OUTPUT, query);

        filter = OBJECT_MAPPER.readValue(JSON_GENERATE_EXPORT_QUERY_NO_PROFIT_FILTER, PoAndInventoryFilter.class);

        query = repository.generateExportQueryByFilter(filter);

        Assert.assertEquals(EXPECTED_QUERY_NO_PROFIT_OUTPUT, query);

    }

    @Test
    public void TestGenerateExportDetailedQueryByFilter() throws JsonProcessingException {
        String EXPECTED_QUERY_OUTPUT = "DROP TABLE IF EXISTS #tempPOs; !@#$% CREATE TABLE #tempPOs ( businessunit_bk INTEGER ENCODE DELTA, link_client_account_asin_sk CHAR(32) ENCODE ZSTD, clientaccount_bk INTEGER ENCODE DELTA, asin_bk CHAR(32) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD, profitability VARCHAR(20) ENCODE ZSTD) DISTSTYLE ALL INTERLEAVED SORTKEY (link_client_account_asin_sk, clientaccount_bk, asin_bk); !@#$% INSERT INTO #tempPOs SELECT bu.businessunit_bk, lca.link_clientaccount_asin_sk, ca.clientaccount_bk, asn.asin_bk, ca.clientaccountname, TPD.profitability FROM fw.populate_asin_segmentation_daily dim JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin \n" +
                " JOIN ams.T_PRODUCT_DETAILS AS TPD ON dim.asin_id = TPD.asin_id JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk AND asn.asin_sk = lca.asin_sk  WHERE asn.isactive = TRUE AND ca.isactive = TRUE AND bu.isactive = TRUE AND lca.isactive = TRUE AND bu.businessunit_bk = :businessUnitId    AND dim.fwcustomasinmetadata7 IS NULL  AND LOWER(TPD.profitability) IN (:profitability)  ; !@#$% ANALYZE #tempPOs;!@#$%SELECT OD.aggregatedOnDate, OD.asinid, OD.vendor, OD.ASIN, OD.asinTitle, OD.client_account_name, MAX(OD.brand) AS brand, MAX(OD.category) AS category, MAX(OD.subCategory) AS subCategory, MAX(OD.segment) AS segment, MAX(OD.priorityAsin) AS priorityAsin, OD.submittedOrders, OD.acceptedOrders, OD.cutRate, OD.profitability as profitability FROM ( SELECT POD.aggregatedOnDate, POD.asinId, POD.vendor, POD.ASIN, N.asin_title asinTitle, POD.client_account_name, CASE WHEN POD.segmentationName = 'DEFAULT BRAND SEGMENT' THEN POD.segmentationValue END AS brand, CASE WHEN POD.segmentationName = 'fwcustomasinmetadata1' THEN POD.segmentationValue END AS category, CASE WHEN POD.segmentationName = 'fwcustomasinmetadata2' THEN POD.segmentationValue END AS subCategory, CASE WHEN POD.segmentationName = 'fwcustomasinmetadata3' THEN POD.segmentationValue END AS segment, CASE WHEN POD.segmentationName = 'DEFAULT PRIORITY ASIN SEGMENT' THEN POD.segmentationValue END AS priorityAsin, SUM(POD.submittedOrders) AS submittedOrders, SUM(POD.acceptedOrders) AS acceptedOrders, ROUND((1 - CAST(SUM(POD.acceptedOrders) AS NUMERIC) / CAST(NULLIF(SUM(POD.submittedOrders), 0) AS NUMERIC)), 2) AS cutRate , POD.profitability as profitability FROM ( SELECT CAST(dD.firstdayofweek AS DATE) AS aggregatedOnDate, segDetail.asin_id AS asinId, segDetail.asin AS ASIN, tT.client_account_name, tT.profitability, segDetail.segmentation_name AS segmentationName, segDetail.segmentation_value AS segmentationValue, po.quantity_submitted AS submittedOrders, po.quantity_accepted AS acceptedOrders, po.unit_cost, po.vendor FROM #tempPODs tT INNER JOIN vc.fact_po_weekly po ON po.link_clientaccount_asin_sk = tT.link_client_account_asin_sk INNER JOIN vc.dim_date dD ON dD.date_sk = po.date_sk LEFT JOIN ( SELECT DISTINCT asinSegDetail.asin_id, tAsin.asin, tAsin.client_account_id, asinSegType.segmentation_name, asinSegValue.segmentation_value FROM ams.t_asin_segmentation_detail asinSegDetail INNER JOIN ams.t_asin_segmentation_value asinSegValue ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id INNER JOIN ams.t_asin_segmentation_type asinSegType ON asinSegType.id = asinSegValue.asin_segmentation_type_id INNER JOIN ams.t_asin tAsin ON asinSegDetail.asin_id = tAsin.id AND tAsin.is_active = 'Y' AND tAsin.is_deleted = 'N' WHERE asinSegType.business_unit_id = :businessUnitId AND asinSegType.segmentation_name IN ('DEFAULT BRAND SEGMENT', 'fwcustomasinmetadata1', 'fwcustomasinmetadata2', 'fwcustomasinmetadata3', 'DEFAULT PRIORITY ASIN SEGMENT','DEFAULT MANUFACTURER SEGMENT' ,'DEFAULT OBSOLETE ASIN SEGMENT') AND asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegValue.is_deleted = 'N' AND asinSegValue.is_active = 'Y' AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' ) segDetail ON segDetail.asin = tT.asin_bk AND segDetail.client_account_id = tT.clientaccount_bk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dD.date_sk BETWEEN :startDate AND :endDate  ) POD INNER JOIN ams.t_asin N ON N.id = POD.asinId INNER JOIN ams.t_asin_detail tAD ON tAD.asin_id = N.id GROUP BY POD.aggregatedOnDate, POD.asinId, POD.vendor, POD.ASIN, N.asin_title, POD.client_account_name, POD.segmentationName, POD.segmentationValue, POD.profitability ) OD GROUP BY OD.aggregatedOnDate, OD.asinId, OD.vendor, OD.ASIN, OD.asinTitle, OD.client_account_name, OD.submittedOrders, OD.acceptedOrders, OD.cutRate, OD.profitability ORDER BY OD.asin, OD.aggregatedOnDate DESC;";
        String EXPECTED_QUERY_NO_PROFIT_OUTPUT = "DROP TABLE IF EXISTS #tempPOs; !@#$% CREATE TABLE #tempPOs ( businessunit_bk INTEGER ENCODE DELTA, link_client_account_asin_sk CHAR(32) ENCODE ZSTD, clientaccount_bk INTEGER ENCODE DELTA, asin_bk CHAR(32) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD, profitability VARCHAR(20) ENCODE ZSTD) DISTSTYLE ALL INTERLEAVED SORTKEY (link_client_account_asin_sk, clientaccount_bk, asin_bk); !@#$% INSERT INTO #tempPOs SELECT bu.businessunit_bk, lca.link_clientaccount_asin_sk, ca.clientaccount_bk, asn.asin_bk, ca.clientaccountname, TPD.profitability FROM fw.populate_asin_segmentation_daily dim JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin \n" +
                " LEFT JOIN ams.T_PRODUCT_DETAILS AS TPD ON dim.asin_id = TPD.asin_id JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk AND asn.asin_sk = lca.asin_sk  WHERE asn.isactive = TRUE AND ca.isactive = TRUE AND bu.isactive = TRUE AND lca.isactive = TRUE AND bu.businessunit_bk = :businessUnitId    AND dim.fwcustomasinmetadata7 IS NULL  ; !@#$% ANALYZE #tempPOs;!@#$%SELECT OD.aggregatedOnDate, OD.asinid, OD.vendor, OD.ASIN, OD.asinTitle, OD.client_account_name, MAX(OD.brand) AS brand, MAX(OD.category) AS category, MAX(OD.subCategory) AS subCategory, MAX(OD.segment) AS segment, MAX(OD.priorityAsin) AS priorityAsin, OD.submittedOrders, OD.acceptedOrders, OD.cutRate, OD.profitability as profitability FROM ( SELECT POD.aggregatedOnDate, POD.asinId, POD.vendor, POD.ASIN, N.asin_title asinTitle, POD.client_account_name, CASE WHEN POD.segmentationName = 'DEFAULT BRAND SEGMENT' THEN POD.segmentationValue END AS brand, CASE WHEN POD.segmentationName = 'fwcustomasinmetadata1' THEN POD.segmentationValue END AS category, CASE WHEN POD.segmentationName = 'fwcustomasinmetadata2' THEN POD.segmentationValue END AS subCategory, CASE WHEN POD.segmentationName = 'fwcustomasinmetadata3' THEN POD.segmentationValue END AS segment, CASE WHEN POD.segmentationName = 'DEFAULT PRIORITY ASIN SEGMENT' THEN POD.segmentationValue END AS priorityAsin, SUM(POD.submittedOrders) AS submittedOrders, SUM(POD.acceptedOrders) AS acceptedOrders, ROUND((1 - CAST(SUM(POD.acceptedOrders) AS NUMERIC) / CAST(NULLIF(SUM(POD.submittedOrders), 0) AS NUMERIC)), 2) AS cutRate , POD.profitability as profitability FROM ( SELECT CAST(dD.firstdayofweek AS DATE) AS aggregatedOnDate, segDetail.asin_id AS asinId, segDetail.asin AS ASIN, tT.client_account_name, tT.profitability, segDetail.segmentation_name AS segmentationName, segDetail.segmentation_value AS segmentationValue, po.quantity_submitted AS submittedOrders, po.quantity_accepted AS acceptedOrders, po.unit_cost, po.vendor FROM #tempPODs tT INNER JOIN vc.fact_po_weekly po ON po.link_clientaccount_asin_sk = tT.link_client_account_asin_sk INNER JOIN vc.dim_date dD ON dD.date_sk = po.date_sk LEFT JOIN ( SELECT DISTINCT asinSegDetail.asin_id, tAsin.asin, tAsin.client_account_id, asinSegType.segmentation_name, asinSegValue.segmentation_value FROM ams.t_asin_segmentation_detail asinSegDetail INNER JOIN ams.t_asin_segmentation_value asinSegValue ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id INNER JOIN ams.t_asin_segmentation_type asinSegType ON asinSegType.id = asinSegValue.asin_segmentation_type_id INNER JOIN ams.t_asin tAsin ON asinSegDetail.asin_id = tAsin.id AND tAsin.is_active = 'Y' AND tAsin.is_deleted = 'N' WHERE asinSegType.business_unit_id = :businessUnitId AND asinSegType.segmentation_name IN ('DEFAULT BRAND SEGMENT', 'fwcustomasinmetadata1', 'fwcustomasinmetadata2', 'fwcustomasinmetadata3', 'DEFAULT PRIORITY ASIN SEGMENT','DEFAULT MANUFACTURER SEGMENT' ,'DEFAULT OBSOLETE ASIN SEGMENT') AND asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegValue.is_deleted = 'N' AND asinSegValue.is_active = 'Y' AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' ) segDetail ON segDetail.asin = tT.asin_bk AND segDetail.client_account_id = tT.clientaccount_bk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dD.date_sk BETWEEN :startDate AND :endDate  ) POD INNER JOIN ams.t_asin N ON N.id = POD.asinId INNER JOIN ams.t_asin_detail tAD ON tAD.asin_id = N.id GROUP BY POD.aggregatedOnDate, POD.asinId, POD.vendor, POD.ASIN, N.asin_title, POD.client_account_name, POD.segmentationName, POD.segmentationValue, POD.profitability ) OD GROUP BY OD.aggregatedOnDate, OD.asinId, OD.vendor, OD.ASIN, OD.asinTitle, OD.client_account_name, OD.submittedOrders, OD.acceptedOrders, OD.cutRate, OD.profitability ORDER BY OD.asin, OD.aggregatedOnDate DESC;";
        String JSON_GENERATE_EXPORT_QUERY_NO_PROFIT_FILTER = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"lastOrderedOnDate\",\"orderAscending\":false},\"interval\":\"WEEKLY\",\"businessUnitId\":17,\"fytdStartDate\":\"20210701\",\"lfytdStartDate\":\"20200701\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-01-25T19:00:00.000Z\",\"endDate\":\"2020-04-24T19:00:00.000Z\"},\"startDate\":\"2020-01-26\",\"endDate\":\"2020-04-25\",\"groupByField\":\"Brand\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3811,\"priorityAsinSegmentId\":1053,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2020-04-19\",\"clientCategory\":\"PREMIUM\",\"exportType\":\"DETAIL\"}";

        String JSON_GENERATE_EXPORT_QUERY_FILTER = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"lastOrderedOnDate\",\"orderAscending\":false},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"fytdStartDate\":\"20210701\",\"lfytdStartDate\":\"20190701\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2010-01-25T19:00:00.000Z\",\"endDate\":\"2020-04-24T19:00:00.000Z\"},\"startDate\":\"2019-01-26\",\"endDate\":\"2021-04-25\",\"groupByField\":\"Brand\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"profitability\":[\"High\",\"Low\",\"Medium\"],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3811,\"priorityAsinSegmentId\":1053,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2020-04-19\",\"clientCategory\":\"PREMIUM\",\"requiresProfitability\":true,\"exportType\":\"DETAIL\"}";


        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_GENERATE_EXPORT_QUERY_FILTER, PoAndInventoryFilter.class);



        String query = repository.generateExportQueryByFilter(filter);

        Assert.assertEquals(EXPECTED_QUERY_OUTPUT, query);

        filter = OBJECT_MAPPER.readValue(JSON_GENERATE_EXPORT_QUERY_NO_PROFIT_FILTER, PoAndInventoryFilter.class);

        query = repository.generateExportQueryByFilter(filter);

        Assert.assertEquals(EXPECTED_QUERY_NO_PROFIT_OUTPUT, query);

    }

    @Test
    public void testcheckPoApiDataInfo() throws JsonProcessingException {

        final String  JSON_INPUT = "{\"businessUnitId\":26}";
        final String  JSON_INPUT_WITH_CLIENT_ACCOUNT_FILTER = "{\"businessUnitId\":26, \"clientAccountIds\":[\"100\"]}";

        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, PoAndInventoryFilter.class);

        final String EXPECTED_OUTPUT = "WITH dimFilter\n" +
                "AS (\n" +
                "    SELECT lca.link_clientaccount_asin_sk\n" +
                "    FROM fw.populate_asin_segmentation_daily dim\n" +
                "    JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id\n" +
                "    JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id\n" +
                "    JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin\n" +
                "    JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk\n" +
                "        AND asn.asin_sk = lca.asin_sk\n" +
                "    WHERE bu.businessunit_bk = :businessUnitId\n" +
                "        and asn.isactive = true and ca.isactive = true and bu.isactive = true and lca.isactive = true\n" +
                "    group by lca.link_clientaccount_asin_sk\n" +
                "   )\n" +
                "select count(1) as totalCount \n" +
                "from dimFilter filter\n" +
                "join vc.fact_po_api_data po ON po.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk\n" +
                "where po.iscurrent = true;";

        final String EXPECTED_OUTPUT_WITH_CLIENT_ACCOUNT_FILTER = "WITH dimFilter\n" +
                "AS (\n" +
                "    SELECT lca.link_clientaccount_asin_sk\n" +
                "    FROM fw.populate_asin_segmentation_daily dim\n" +
                "    JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id\n" +
                "    JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id\n" +
                "    JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin\n" +
                "    JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk\n" +
                "        AND asn.asin_sk = lca.asin_sk\n" +
                "    WHERE bu.businessunit_bk = :businessUnitId\n" +
                "    AND dim.client_account_id IN (:clientAccountIds)    and asn.isactive = true and ca.isactive = true and bu.isactive = true and lca.isactive = true\n" +
                "    group by lca.link_clientaccount_asin_sk\n" +
                "   )\n" +
                "select count(1) as totalCount \n" +
                "from dimFilter filter\n" +
                "join vc.fact_po_api_data po ON po.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk\n" +
                "where po.iscurrent = true;";


        String query = repository.fetchPoApiInfo(filter);
        Assert.assertEquals(EXPECTED_OUTPUT, query);

        // WITH CLIENT ACCOUNT FILTER
        filter = OBJECT_MAPPER.readValue(JSON_INPUT_WITH_CLIENT_ACCOUNT_FILTER, PoAndInventoryFilter.class);
        query = repository.fetchPoApiInfo(filter);
        Assert.assertEquals(EXPECTED_OUTPUT_WITH_CLIENT_ACCOUNT_FILTER, query);
    }

    @Test
    public void testFindAllPoIssuesWithProfitabilityQuery() throws JsonProcessingException {

        String JSON_FIND_ALL_ISSUES_WITH_PROFITABILITY = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"lastOrderedOnDate\",\"orderAscending\":false},\"interval\":\"WEEKLY\",\"businessUnitId\":17,\"fytdStartDate\":\"20210701\",\"lfytdStartDate\":\"20200701\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-01-25T19:00:00.000Z\",\"endDate\":\"2020-04-24T19:00:00.000Z\"},\"startDate\":\"2020-01-26\",\"endDate\":\"2020-04-25\",\"groupByField\":\"Brand\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"metrics\":[],\"profitability\":[\"High\",\"Low\",\"Medium\"],\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3811,\"priorityAsinSegmentId\":1053,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2020-04-19\",\"clientCategory\":\"PREMIUM\",\"requiresProfitability\":true}";



        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_FIND_ALL_ISSUES_WITH_PROFITABILITY, PoAndInventoryFilter.class);

        String query = repository.findAllPoIssuesGetQuery(filter);

        String EXPECTED_FIND_ALL_PO_ISSUES = "SELECT CRA.changetype, isnull(RR.actionid,0) statusCount FROM ( SELECT A.confid_fk, count(distinct A.id) actionid from ams.t_asin_bu_segmentation_layer asbl \n" +
                " JOIN ams.changereport A ON A.asin = asbl.asin and A.country = asbl.region and A.is_po_change = true \n" +
                " JOIN ams.changereportconfiguration B ON B.id = A.confid_fk AND B.isactive = true \n" +
                " JOIN ams.changereportconfiguration_businessunit crb ON crb.confid_fk = B.id and crb.business_unit_id = asbl.BUSINESS_UNIT_ID JOIN ams.T_PRODUCT_DETAILS pd ON pd.asin_id = asbl.asinid \n" +
                " \n" +
                "   WHERE asbl.BUSINESS_UNIT_ID = :businessUnitId AND CAST(A.download_date AS DATE) BETWEEN :startDate AND :endDate  AND asbl.segmentation_type_id is not null and asbl.segmentation_value_id is not null AND B.isactive = true AND LOWER(pd.profitability) IN (:profitability) \n" +
                " group by A.confid_fk)RR \n" +
                " RIGHT JOIN AMS.changereportconfiguration CRA ON RR.confid_fk=CRA.id \n" +
                " WHERE CRA.changetype IN ('Master ID', 'UPC', 'Model Number', 'Case Pack Size', 'Cost Price Case', 'Client Ordering Status'); ";


        Assert.assertEquals(EXPECTED_FIND_ALL_PO_ISSUES, query);



    }
    @Test
    public void testFindAllPoIssues() throws JsonProcessingException {
        final String JSON_INPUT_TEMP_TABLE =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_TEMP_TABLE, PoAndInventoryFilter.class);

        List<Map<String, Object>> countRows = new ArrayList<>();
        Map<String, Object> countRowMap1 = new HashMap<>();
        countRowMap1.put("changetype","Master ID");
        countRowMap1.put("statuscount",100L);

        Map<String, Object> countRowMap2 = new HashMap<>();
        countRowMap2.put("changetype","UPC");
        countRowMap2.put("statuscount",100L);

        Map<String, Object> countRowMap3 = new HashMap<>();
        countRowMap3.put("changetype","Model Number");
        countRowMap3.put("statuscount",100L);

        Map<String, Object> countRowMap4 = new HashMap<>();
        countRowMap4.put("changetype","Client Ordering Status");
        countRowMap4.put("statuscount",100L);

        Map<String, Object> countRowMap5 = new HashMap<>();
        countRowMap5.put("changetype","Case Pack Size");
        countRowMap5.put("statuscount",100L);

        Map<String, Object> countRowMap6 = new HashMap<>();
        countRowMap6.put("changetype","Cost Price Case");
        countRowMap6.put("statuscount",100L);

        countRows.add(countRowMap1);
        countRows.add(countRowMap2);
        countRows.add(countRowMap3);
        countRows.add(countRowMap4);
        countRows.add(countRowMap5);
        countRows.add(countRowMap6);

        Mockito.when(redshiftTemplate.queryForList(ArgumentMatchers.anyString(),ArgumentMatchers.any(MapSqlParameterSource.class))).thenReturn(countRows);
        PoIssuesModel poIssuesModel = repository.findAllPoIssues(filter);

        Assertions.assertEquals(100,poIssuesModel.getGtin());
        Assertions.assertEquals(100,poIssuesModel.getUpc());
    }


    @Test
    public void testGetAllPoNumbersList() throws JsonProcessingException {
        final String JSON_INPUT_TEMP_TABLE =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_TEMP_TABLE, PoAndInventoryFilter.class);

        List<Map<String,Object>> poListMap = new ArrayList<>();
        Map<String,Object> poMap1 = new HashMap<>();
        poMap1.put("po","test");

        Map<String,Object> poMap2 = new HashMap<>();
        poMap2.put("po","test");

        poListMap.add(poMap1);
        poListMap.add(poMap2);

        Mockito.when(redshiftTemplate.queryForList(ArgumentMatchers.anyString(),ArgumentMatchers.any(MapSqlParameterSource.class))).thenReturn(poListMap);
        List<String> results = repository.getAllPoNumbers(filter);

        Assertions.assertEquals(2,results.size());
    }

    @Test
    public void testCheckPoApiDataInfo() throws JsonProcessingException {
        final String JSON_INPUT_TEMP_TABLE =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_TEMP_TABLE, PoAndInventoryFilter.class);


        SqlRowSet resultSet = Mockito.mock(SqlRowSet.class);
        Mockito.when(resultSet.next()).thenReturn(true).thenReturn(true);
        Mockito.when(resultSet.getBigDecimal("totalCount"))
                .thenReturn(BigDecimal.ONE).thenReturn(BigDecimal.ZERO);

        Mockito.when(redshiftTemplate.queryForRowSet(ArgumentMatchers.anyString(),ArgumentMatchers.any(MapSqlParameterSource.class)))
                .thenReturn(resultSet).thenReturn(resultSet);

        Assertions.assertEquals(true,repository.checkPoApiDataInfo(filter));
        Assertions.assertEquals(false,repository.checkPoApiDataInfo(filter));

    }

    @Test
    public void testGenerateSegmentationFiltersQuery() throws JsonProcessingException {
        final String JSON_INPUT_TEMP_TABLE =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\"," +
                        "\"segmentationFilters\":[{\"segmentationTypeId\":3909,\"segmentationValues\":[8732]},{\"segmentationTypeId\":3910,\"segmentationValues\":[8733]},{\"segmentationTypeId\":3911,\"segmentationValues\":[8734]}],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_TEMP_TABLE, PoAndInventoryFilter.class);

        String segmentationFiltersQuery = "\n" +
                "INNER JOIN ( \n" +
                "\n" +
                "SELECT DISTINCT tA.asin,tA.client_account_id FROM ams.t_asin_segmentation_detail A_0 INNER JOIN ams.t_asin_segmentation_value asv ON A_0.ASIN_SEGMENTATION_VALUE_ID =asv.ID AND A_0.IS_DELETED = 'N' AND A_0.IS_ACTIVE = 'Y' AND asv.IS_DELETED = 'N' AND asv.IS_ACTIVE = 'Y' AND asv.ID IN (:segmentationValues0) INNER JOIN ams.t_asin_segmentation_type segType ON asv.ASIN_SEGMENTATION_TYPE_ID =segType.ID AND segType.IS_DELETED = 'N' AND segType.IS_ACTIVE = 'Y' AND segType.ID = :segmentationTypeId0 AND segType.BUSINESS_UNIT_ID = :businessUnitId INNER JOIN ams.t_asin tA ON A_0.asin_id =tA.ID AND D.is_active = 'Y' and tA.is_deleted = 'N'\n" +
                "\n" +
                " INNER JOIN ( \n" +
                "\n" +
                "SELECT A_1.asin_id FROM ams.t_asin_segmentation_detail A_1 INNER JOIN ams.t_asin_segmentation_value asv ON A_0.ASIN_SEGMENTATION_VALUE_ID = asv.ID AND A_1.IS_DELETED = 'N' AND A_1.IS_ACTIVE = 'Y' AND asv.IS_DELETED = 'N' AND asv.IS_ACTIVE = 'Y' AND asv.ID IN (:segmentationValues1) INNER JOIN ams.t_asin_segmentation_type segType ON asv.ASIN_SEGMENTATION_TYPE_ID = segType.ID AND segType.IS_DELETED = 'N' AND segType.IS_ACTIVE = 'Y' AND segType.ID = :segmentationTypeId1 AND segType.BUSINESS_UNIT_ID = :businessUnitId\n" +
                ") AS A_1 ON A_1.ASIN_ID = D.Id\n" +
                " INNER JOIN ( \n" +
                "\n" +
                "SELECT A_2.asin_id FROM ams.t_asin_segmentation_detail A_2 INNER JOIN ams.t_asin_segmentation_value asv ON A_0.ASIN_SEGMENTATION_VALUE_ID = asv.ID AND A_2.IS_DELETED = 'N' AND A_2.IS_ACTIVE = 'Y' AND asv.IS_DELETED = 'N' AND asv.IS_ACTIVE = 'Y' AND asv.ID IN (:segmentationValues2) INNER JOIN ams.t_asin_segmentation_type segType ON asv.ASIN_SEGMENTATION_TYPE_ID = segType.ID AND segType.IS_DELETED = 'N' AND segType.IS_ACTIVE = 'Y' AND segType.ID = :segmentationTypeId2 AND segType.BUSINESS_UNIT_ID = :businessUnitId\n" +
                ") AS A_2 ON A_2.ASIN_ID = A_1.ASIN_ID\n" +
                " ) AS SEGMENTATION_FILTERS ON SEGMENTATION_FILTERS.asin = dimAsin.asin_bk AND SEGMENTATION_FILTERS.client_account_id = dimClientAccount.clientaccount_bk\n";
        String query = repository.generateSegmentationFiltersQuery(filter.getBusinessUnitId(), filter.getSegmentationFilters());
        Assertions.assertEquals(segmentationFiltersQuery,query);

    }

    @Test
    public void testGenerateSegmentationFiltersQueryPOGraph() throws JsonProcessingException {
        final String JSON_INPUT_TEMP_TABLE =
                "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":165,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"lastOrderedOnDate\"},\"interval\":\"WEEKLY\",\"businessUnitId\":39,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-11-21T19:00:00.000Z\",\"endDate\":\"2021-02-19T19:00:00.000Z\"},\"startDate\":\"2020-11-22\",\"endDate\":\"2021-02-20\",\"groupByField\":\"Brand\",\"clientCategory\":\"PREMIUM\",\"format\":\"number\",\"formatShort\":\"shortHandNumber\"," +
                        "\"segmentationFilters\":[{\"segmentationTypeId\":3909,\"segmentationValues\":[8732]},{\"segmentationTypeId\":3910,\"segmentationValues\":[8733]},{\"segmentationTypeId\":3911,\"segmentationValues\":[8734]}],\"obsoleteAsinTypeId\":0,\"priorityAsinSegmentId\":0,\"segmentStatus\":\"SEGMENTED\",\"maxPoDate\":\"2021-02-14\",\"unitType\":\"UNITS\",\"vendorCodes\":[],\"poNumber\":\"16JJY5LS,1BZQ6ITD,1FD43ENL\",\"metrics\":[\"Accepted\",\"PO $ Rejected\",\"Priority ASIN\",\"Received\",\"Rejected PO %\",\"Submitted\",\"Unhealthy Inventory\",\"Units Shipped\"]}";
        PoAndInventoryFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_TEMP_TABLE, PoAndInventoryFilter.class);

        String segmentationFiltersQueryPOGraph = "\n" +
                "INNER JOIN ( \n" +
                "\n" +
                "SELECT A_0.asinId FROM ams.vw_asin_segmentation A_0 WHERE A_0.business_unit_id = :businessUnitId AND A_0.segmentation_type_id = :segmentationTypeId0 AND A_0.segmentation_value_id IN (:segmentationValues0)\n" +
                "\n" +
                " INTERSECT \n" +
                "\n" +
                "SELECT A_1.asinId FROM ams.vw_asin_segmentation A_1 WHERE A_1.business_unit_id = :businessUnitId AND A_1.segmentation_type_id = :segmentationTypeId1 AND A_1.segmentation_value_id IN (:segmentationValues1)\n" +
                "\n" +
                " INTERSECT \n" +
                "\n" +
                "SELECT A_2.asinId FROM ams.vw_asin_segmentation A_2 WHERE A_2.business_unit_id = :businessUnitId AND A_2.segmentation_type_id = :segmentationTypeId2 AND A_2.segmentation_value_id IN (:segmentationValues2)\n" +
                "\n" +
                " ) AS SEGMENTATION_FILTERS ON dim.asin_id = SEGMENTATION_FILTERS.asinId\n";
        String query = repository.generateSegmentationFiltersQueryPOGraph(filter.getBusinessUnitId(), filter.getSegmentationFilters());
        Assertions.assertEquals(segmentationFiltersQueryPOGraph,query);

    }

    }