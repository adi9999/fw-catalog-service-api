package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmTotalModel;
import com.flywheel.commons.filter.ProfitabilityNetPPMFilter;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.Assert;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class ProfitabilityNetPPMRepositoryImplTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @InjectMocks
    ProfitabilityNetPPMRepositoryImpl profitabilityNetPPMRepository;

    @Mock
    private NamedParameterJdbcTemplate redshiftTemplate;

    @BeforeMethod
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(profitabilityNetPPMRepository);
    }

    @Test
    public void TestGenerateAllDataQuery() throws JsonProcessingException {

        String EXPECTED_QUERY_OUTPUT = "WITH\n" +
                "        segmentated_asin AS\n" +
                "        (\n" +
                "                SELECT\n" +
                "                        bu.businessunit_bk            ,\n" +
                "                        lca.link_clientaccount_asin_sk,\n" +
                "                        ca.clientaccount_bk           ,\n" +
                "                        asn.asin_bk                   ,\n" +
                "                        dim.asin_id                   ,\n" +
                "                        fwcustomasinmetadata7         ,\n" +
                "                        tca.name\n" +
                "                FROM\n" +
                "                        fw.populate_asin_segmentation_daily dim\n" +
                "                JOIN\n" +
                "                        vc.dim_businessunit bu\n" +
                "                ON\n" +
                "                        bu.businessunit_bk = dim.business_unit_id\n" +
                "                AND     bu.isactive        = true\n" +
                "                JOIN\n" +
                "                        vc.dim_clientaccount ca\n" +
                "                ON\n" +
                "                        ca.clientaccount_bk = dim.client_account_id\n" +
                "                AND     ca.isactive         = true\n" +
                "                JOIN\n" +
                "                        ams.t_client_account tca\n" +
                "                ON\n" +
                "                        ca.clientaccount_bk = tca.id\n" +
                "                AND     ca.isactive         = true\n" +
                "                JOIN\n" +
                "                        vc.dim_asin asn\n" +
                "                ON\n" +
                "                        asn.asin_bk  = dim.asin\n" +
                "                AND     asn.isactive = true\n" +
                "                JOIN\n" +
                "                        vc.link_clientaccount_asin lca\n" +
                "                ON\n" +
                "                        ca.clientaccount_sk = lca.clientaccount_sk\n" +
                "                AND     asn.asin_sk         = lca.asin_sk\n" +
                "                AND     lca.isactive        = true  JOIN ams.t_product_details TPD ON TPD.asin_id = dim.asin_id \n" +
                "INNER JOIN ( \n" +
                "\n" +
                "SELECT A_0.asinId FROM ams.vw_asin_segmentation A_0 WHERE A_0.business_unit_id = :businessUnitId AND A_0.segmentation_type_id = :segmentationTypeId0 AND A_0.segmentation_value_id IN (:segmentationValues0)\n" +
                "\n" +
                " INTERSECT \n" +
                "\n" +
                "SELECT A_1.asinId FROM ams.vw_asin_segmentation A_1 WHERE A_1.business_unit_id = :businessUnitId AND A_1.segmentation_type_id = :segmentationTypeId1 AND A_1.segmentation_value_id IN (:segmentationValues1)\n" +
                "\n" +
                " ) AS SEGMENTATION_FILTERS ON dim.asin_id = SEGMENTATION_FILTERS.asinId\n" +
                " \n" +
                "                WHERE\n" +
                "                        business_unit_id            = :businessUnitId   AND LOWER(TPD.profitability) IN (:profitability)   AND dim.asin_id IN (:asinIds) \n" +
                "        )\n" +
                "        ,\n" +
                "        sales_metrics AS\n" +
                "        (\n" +
                "                SELECT\n" +
                "                        COALESCE(ordered_revenue.link_clientaccount_asin_sk,shipped_cogs.link_clientaccount_asin_sk) AS link_clientaccount_asin_sk   ,\n" +
                "                        COALESCE(ordered_revenue.date_sk,shipped_cogs.date_sk)                                       AS date_sk                      ,\n" +
                "                        shippedunits                                                                                 AS shipped_units                ,\n" +
                "                        ROUND(orderedrevenue / NULLIF(ordered_revenue.orderedunits, 0), 2)                           AS avg_sales_price              ,\n" +
                "                        ROUND(shippedcogs    / NULLIF(shippedunits, 0), 2)                                           AS cost                         ,\n" +
                "                        orderedrevenue                                                                                                               ,\n" +
                "                        shippedcogs                                                                                                                  ,\n" +
                "                        ordered_revenue.orderedunits                                                                                                 ,\n" +
                "                        ordered_revenue.clientaccount_sk                                                                                             ,\n" +
                "                        ordered_revenue.asin_sk                                                                                                      ,\n" +
                "                        s.businessunit_bk  AS business_unit_id                                                                                       ,\n" +
                "                        s.clientaccount_bk AS client_account_id                                                                                      ,\n" +
                "                        s.asin_bk          AS asin                                                                                                   ,\n" +
                "                        s.asin_id                                                                                                                    ,\n" +
                "                        COALESCE(shipped_cogs.sellingprogramname,ordered_revenue.sellingprogramname, clientaccount_sk, asin_sk) AS sellingprogramname,\n" +
                "                        shipped_cogs.net_pure_product_margin                                                                                         ,\n" +
                "                        fwcustomasinmetadata7                                                                                                        ,\n" +
                "                        s.name\n" +
                "                FROM\n" +
                "                        (\n" +
                "                                SELECT\n" +
                "                                        link_clientaccount_asin_sk,\n" +
                "                                        asin_sk                   ,\n" +
                "                                        date_sk                   ,\n" +
                "                                        orderedrevenue            ,\n" +
                "                                        orderedunits              ,\n" +
                "                                        sellingprogramname        ,\n" +
                "                                        clientaccount_sk\n" +
                "                                FROM\n" +
                "                                        vc.fact_arap_api_salesdiagnostic_orderedrevenue_monthly\n" +
                "                                WHERE\n" +
                "                                        iscurrent = TRUE\n" +
                "                                AND     date_sk BETWEEN :startDate AND :endDate\n" +
                "                                AND     sellingprogramname = :sellingProgramName ) AS ordered_revenue\n" +
                "                FULL JOIN\n" +
                "                        (\n" +
                "                                SELECT\n" +
                "                                        link_clientaccount_asin_sk,\n" +
                "                                        date_sk                   ,\n" +
                "                                        shippedcogs               ,\n" +
                "                                        shippedunits              ,\n" +
                "                                        sellingprogramname        ,\n" +
                "                                        net_pure_product_margin\n" +
                "                                FROM\n" +
                "                                        vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly\n" +
                "                                WHERE\n" +
                "                                        distributorview = :distributorView \n" +
                "                                AND     date_sk BETWEEN :startDate AND :endDate\n" +
                "                                AND     sellingprogramname = :sellingProgramName\n" +
                "                                AND     iscurrent          = TRUE ) AS shipped_cogs\n" +
                "                ON\n" +
                "                        shipped_cogs.link_clientaccount_asin_sk=ordered_revenue.link_clientaccount_asin_sk\n" +
                "                AND     shipped_cogs.sellingprogramname        =ordered_revenue.sellingprogramname\n" +
                "                AND     shipped_cogs.date_sk                   =ordered_revenue.date_sk\n" +
                "                JOIN\n" +
                "                        segmentated_asin s\n" +
                "                ON\n" +
                "                        s.link_clientaccount_asin_sk=COALESCE(ordered_revenue.link_clientaccount_asin_sk,shipped_cogs.link_clientaccount_asin_sk)\n" +
                "        )\n" +
                "        ,\n" +
                "        segmentation AS\n" +
                "        (\n" +
                "                SELECT\n" +
                "                        asinid                                                                                                       ,\n" +
                "                        MAX(CASE WHEN segmentation_name='DEFAULT BRAND SEGMENT' THEN segmentation_value ELSE NULL END) AS brand      ,\n" +
                "                        MAX(CASE WHEN segmentation_name='fwcustomasinmetadata2' THEN segmentation_value ELSE NULL END) AS SubCategory,\n" +
                "                        MAX(CASE WHEN segmentation_name='fwcustomasinmetadata3' THEN segmentation_value ELSE NULL END) AS Segment    ,\n" +
                "                        vas.business_unit_id\n" +
                "                FROM\n" +
                "                        ams.vw_asin_segmentation vas\n" +
                "                WHERE\n" +
                "                        segmentation_name IN ('DEFAULT BRAND SEGMENT',\n" +
                "                                              'fwcustomasinmetadata2',\n" +
                "                                              'fwcustomasinmetadata3')\n" +
                "                GROUP BY\n" +
                "                        asinid,\n" +
                "                        vas.business_unit_id\n" +
                "        )\n" +
                "SELECT DISTINCT\n" +
                "        t_asin.asin                                                                                                 ,\n" +
                "        brand                                                                                                       ,\n" +
                "        name              vc_account                                                                                ,\n" +
                "        t_asin.asin_title product_title                                                                             ,\n" +
                "        subcategory                                                                                                 ,\n" +
                "        segment                                                                                                     ,\n" +
                "        ROUND(SUM(orderedrevenue) / NULLIF(SUM(orderedunits), 0), 2)                            avg_sales_price1    ,\n" +
                "        ROUND(SUM(shippedcogs)    / NULLIF(SUM(shipped_units), 0), 2)                           cost1               ,\n" +
                "        ROUND(avg_sales_price1    - cost1, 2)                                                   ppu1                ,\n" +
                "        ROUND(cost1               * net_ppm_base_percentage, 2)                                 base1               ,\n" +
                "        ROUND(cost1               * net_ppm_freight_percentage, 2)                              freight1            ,\n" +
                "        ROUND(cost1               * net_ppm_da_percentage, 2)                                   da1                 ,\n" +
                "        ROUND(ISNULL(ppu1, 0)     + ISNULL(base1, 0) + ISNULL(freight1, 0) + ISNULL(da1, 0), 2) net_ppu1            ,\n" +
                "        SUM(shipped_units)                                                                      shipped_units1      ,\n" +
                "        ROUND(shipped_units1 * net_ppu1, 2)                                                     net_ppu_gross_profit,\n" +
                "        ROUND(net_ppu1       / NULLIF(avg_sales_price1, 0) * 100, 2)                            net_ppm             ,\n" +
                "        ROUND(AVG(net_pure_product_margin * 100), 2) net_ppm_amz \n" +
                "FROM\n" +
                "        sales_metrics\n" +
                "JOIN\n" +
                "        ams.t_asin\n" +
                "ON\n" +
                "        t_asin.id = sales_metrics.asin_id\n" +
                "LEFT JOIN\n" +
                "        segmentation\n" +
                "ON\n" +
                "        segmentation.asinid          = sales_metrics.asin_id\n" +
                "AND     segmentation.business_unit_id=sales_metrics.business_unit_id\n" +
                "LEFT JOIN\n" +
                "        ams.t_profitability_business_unit_value\n" +
                "ON\n" +
                "        t_profitability_business_unit_value.business_unit_id = sales_metrics.business_unit_id\n" +
                "GROUP BY\n" +
                "        t_asin.asin               ,\n" +
                "        brand                     ,\n" +
                "        name                      ,\n" +
                "        t_asin.asin_title         ,\n" +
                "        subcategory               ,\n" +
                "        segment                   ,\n" +
                "        net_ppm_base_percentage   ,\n" +
                "        net_ppm_freight_percentage,\n" +
                "        net_ppm_da_percentage;";

        String JSON_GENERATE_EXPORT_QUERY_FILTER = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"current\",\"orderAscending\":false},\"interval\":\"MONTHLY\",\"comparisonType\":\"YOY\",\"businessUnitId\":26,\"clientCategory\":\"PREMIUM\",\"clientAccountType\":\"VENDOR\",\"isClientsRequired\":false,\"maxMonthlyDate\":\"2021-12-01\",\"dateRange\":{\"label\":\"Last 6 Months\",\"startDate\":\"2021-06-30T19:00:00.000Z\",\"endDate\":\"2021-12-30T19:00:00.000Z\"},\"startDate\":\"2021-07-01\",\"endDate\":\"2021-12-31\",\"segmentationFilters\":[{\"segmentationTypeId\":4019,\"segmentationValues\":[8842]},{\"segmentationTypeId\":3051,\"segmentationValues\":[\"7901\"]},{\"segmentationTypeId\":3053,\"segmentationValues\":[\"7900\",\"25889\",\"57180\"]}],\"obsoleteAsinTypeId\":4019,\"priorityAsinSegmentId\":7846,\"metricLabel\":\"Shipped COGS\",\"format\":\"currency\",\"formatShort\":\"shortHandCurrency\",\"isLastWeekOrMonth\":false,\"requiresProfitability\":true,\"selectedFilters\":\" Distributor View: Manufacturing - COGS, Units, Revenue: Shipped COGS - Profitability: High - Include all products: YES - Category: Liquid - SubCategory: Liquid Soap - ASINs: B000J07BRQ - 3M\",\"distributorView\":\"Manufacturing\",\"reportingMetric\":\"SHIPPED_COGS\",\"profitability\":[\"High\"],\"asinIds\":[\"314850\"]}";

        ProfitabilityNetPPMFilter filter = OBJECT_MAPPER.readValue(String.format(JSON_GENERATE_EXPORT_QUERY_FILTER,"MONTHLY"), ProfitabilityNetPPMFilter.class);

        ProfitabilityNetPPMRepositoryImpl profitabilityNetPPMRepository = new ProfitabilityNetPPMRepositoryImpl();

        var query = profitabilityNetPPMRepository.generateAllDataQuery(filter);

        Assert.assertEquals(String.format(EXPECTED_QUERY_OUTPUT, "monthly"), query.getLeft());

        filter = OBJECT_MAPPER.readValue(String.format(JSON_GENERATE_EXPORT_QUERY_FILTER,"WEEKLY"), ProfitabilityNetPPMFilter.class);
        query = profitabilityNetPPMRepository.generateAllDataQuery(filter);
        Assert.assertEquals(String.format(EXPECTED_QUERY_OUTPUT, "weekly"), query.getLeft());

        filter = OBJECT_MAPPER.readValue(String.format(JSON_GENERATE_EXPORT_QUERY_FILTER,"DAILY"), ProfitabilityNetPPMFilter.class);
        query = profitabilityNetPPMRepository.generateAllDataQuery(filter);
        Assert.assertEquals(String.format(EXPECTED_QUERY_OUTPUT, "daily"), query.getLeft());
    }

    @Test
    public void TestGenerateAllDataMethod() throws JsonProcessingException {

        String JSON_GENERATE_EXPORT_QUERY_FILTER = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"current\",\"orderAscending\":false},\"interval\":\"WEEKLY\",\"comparisonType\":\"YOY\",\"businessUnitId\":26,\"clientCategory\":\"PREMIUM\",\"clientAccountType\":\"VENDOR\",\"isClientsRequired\":false,\"maxMonthlyDate\":\"2021-12-01\",\"dateRange\":{\"label\":\"Last 6 Months\",\"startDate\":\"2021-06-30T19:00:00.000Z\",\"endDate\":\"2021-12-30T19:00:00.000Z\"},\"startDate\":\"2021-07-01\",\"endDate\":\"2021-01-04\",\"segmentationFilters\":[{\"segmentationTypeId\":4019,\"segmentationValues\":[8842]},{\"segmentationTypeId\":3051,\"segmentationValues\":[\"7901\"]},{\"segmentationTypeId\":3053,\"segmentationValues\":[\"7900\",\"25889\",\"57180\"]}],\"obsoleteAsinTypeId\":4019,\"priorityAsinSegmentId\":7846,\"metricLabel\":\"Shipped COGS\",\"format\":\"currency\",\"formatShort\":\"shortHandCurrency\",\"isLastWeekOrMonth\":false,\"requiresProfitability\":true,\"selectedFilters\":\" Distributor View: Manufacturing - COGS, Units, Revenue: Shipped COGS - Profitability: High - Include all products: YES - Category: Liquid - SubCategory: Liquid Soap - ASINs: B000J07BRQ - 3M\",\"distributorView\":\"Manufacturing\",\"reportingMetric\":\"SHIPPED_COGS\",\"profitability\":[\"High\"],\"asinIds\":[\"314850\"]}";
        List<ProfitabilityNetPpmModel> expectedList = new ArrayList<>();
        ProfitabilityNetPPMFilter filter = OBJECT_MAPPER.readValue(JSON_GENERATE_EXPORT_QUERY_FILTER, ProfitabilityNetPPMFilter.class);

        List<Map<String, Object>> rows= new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        map.put("NET", "PPM");
        rows.add(map);

        when(redshiftTemplate.queryForList(anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(rows);
        rows.forEach(row -> expectedList.add(ProfitabilityNetPpmModel.build(row)));

        List<ProfitabilityNetPpmModel> actual = profitabilityNetPPMRepository.findAll(filter);


        Assert.assertNotNull(actual);
        Assert.assertEquals(expectedList.size(),actual.size());

    }

    @Test
    public void TestGetTotalRowDataMethod() throws JsonProcessingException {

        String JSON_GENERATE_EXPORT_QUERY_FILTER = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAttribute\":\"current\",\"orderAscending\":false},\"retailerPlatform\":\"Amazon Retail\",\"interval\":\"%s\",\"comparisonType\":\"YOY\",\"businessUnitId\":26,\"clientCategory\":\"PREMIUM\",\"clientAccountType\":\"VENDOR\",\"isClientsRequired\":false,\"maxMonthlyDate\":\"2021-12-01\",\"dateRange\":{\"label\":\"Last 6 Months\",\"startDate\":\"2021-06-30T19:00:00.000Z\",\"endDate\":\"2021-12-30T19:00:00.000Z\"},\"startDate\":\"2021-07-01\",\"endDate\":\"2021-01-04\",\"segmentationFilters\":[{\"segmentationTypeId\":4019,\"segmentationValues\":[8842]},{\"segmentationTypeId\":3051,\"segmentationValues\":[\"7901\"]},{\"segmentationTypeId\":3053,\"segmentationValues\":[\"7900\",\"25889\",\"57180\"]}],\"obsoleteAsinTypeId\":4019,\"priorityAsinSegmentId\":7846,\"metricLabel\":\"Shipped COGS\",\"format\":\"currency\",\"formatShort\":\"shortHandCurrency\",\"isLastWeekOrMonth\":false,\"requiresProfitability\":true,\"selectedFilters\":\" Distributor View: Manufacturing - COGS, Units, Revenue: Shipped COGS - Profitability: High - Include all products: YES - Category: Liquid - SubCategory: Liquid Soap - ASINs: B000J07BRQ - 3M\",\"distributorView\":\"Manufacturing\",\"reportingMetric\":\"SHIPPED_COGS\",\"profitability\":[\"High\"],\"asinIds\":[\"314850\"]}";
        ProfitabilityNetPpmTotalModel expectedModel = new ProfitabilityNetPpmTotalModel();
        expectedModel.setTotalCost(2D);
        ProfitabilityNetPPMFilter filter = OBJECT_MAPPER.readValue(String.format(JSON_GENERATE_EXPORT_QUERY_FILTER, "WEEKLY"), ProfitabilityNetPPMFilter.class);

        List<Map<String, Object>> rows= new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        map.put("totalCost", new BigDecimal("2"));
        rows.add(map);
        when(redshiftTemplate.queryForList(anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(rows);

        ProfitabilityNetPpmTotalModel actual = profitabilityNetPPMRepository.getTotalRowData(filter);
        Assert.assertNotNull(actual);
        Assert.assertEquals(expectedModel.getTotalCost(),actual.getTotalCost());

        filter = OBJECT_MAPPER.readValue(String.format(JSON_GENERATE_EXPORT_QUERY_FILTER, "MONTHLY"), ProfitabilityNetPPMFilter.class);
        actual = profitabilityNetPPMRepository.getTotalRowData(filter);
        Assert.assertNotNull(actual);
        Assert.assertEquals(expectedModel.getTotalCost(),actual.getTotalCost());

        filter = OBJECT_MAPPER.readValue(String.format(JSON_GENERATE_EXPORT_QUERY_FILTER, "DAILY"), ProfitabilityNetPPMFilter.class);
        actual = profitabilityNetPPMRepository.getTotalRowData(filter);
        Assert.assertNotNull(actual);
        Assert.assertEquals(expectedModel.getTotalCost(),actual.getTotalCost());

    }

}
