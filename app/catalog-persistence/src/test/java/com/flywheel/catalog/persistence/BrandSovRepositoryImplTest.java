package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.filter.*;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Ignore;
import org.testng.annotations.Test;



public class BrandSovRepositoryImplTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Test
    public void testBrandSov() throws JsonProcessingException {

        final String JSON_INPUT_BRAND_SOV_DAILY =
                "{\"frequency\":\"2\",\"asinSov\":false,\"brandSov\":true,\"dateRange\":{\"label\":\"Last 14 Days\",\"startDate\":\"2020-12-18T19:00:00.000Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2020-12-19\",\"endDate\":\"2021-01-01\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"SP ATF\",\"Organic\"],\"keywords\":[\"chocolate\"],\"showMediaMetrics\":false,\"showYoYChange\":false}";

        final String JSON_INPUT_BRAND_SOV_WEEKLY =
                "{\"frequency\":\"3\",\"asinSov\":false,\"brandSov\":true,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-10-03T19:00:00.000Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2020-10-04\",\"endDate\":\"2021-01-02\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"SP ATF\",\"Organic\"],\"keywords\":[\"chocolate\"],\"showMediaMetrics\":false,\"showYoYChange\":false}";

        final String JSON_INPUT_BRAND_SOV_MONTHLY =
                "{\"frequency\":\"4\",\"asinSov\":false,\"brandSov\":true,\"dateRange\":{\"label\":\"Last 6 Months\",\"startDate\":\"2020-07-31T19:00:00.000Z\",\"endDate\":\"2021-01-01T18:59:59.999Z\"},\"startDate\":\"2020-08-01\",\"endDate\":\"2021-01-01\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"SP ATF\",\"Organic\"],\"keywords\":[\"chocolate\"],\"showMediaMetrics\":false,\"showYoYChange\":false}";

        final String JSON_INPUT_BRAND_SOV_HOURLY =
                "{\"frequency\":\"1\",\"asinSov\":false,\"brandSov\":true,\"dateRange\":{\"label\":\"Custom Range\",\"startDate\":\"2020-12-28T09:58:29.257Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2020-12-28\",\"endDate\":\"2021-01-01\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"SP ATF\",\"Organic\"],\"keywords\":[\"chocolate\"],\"showMediaMetrics\":false,\"showYoYChange\":false}";

        final String EXPECTED_OUTPUT_BRAND_SOV_DAILY = "SELECT TO_CHAR(dimDate.dateKey, 'yyyy-mm-dd') AS dateKey, sov.keyword, dsp.placement_label placement, CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName, sum(sov.share) sharePercentage FROM (SELECT DISTINCT year, month, dayofmonth, CAST(date AS DATE) dateKey , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date WHERE date_sk BETWEEN :startDate AND :endDate) dimDate INNER JOIN fw.agg_sov_daily sov ON sov.basedate = dimDate.date INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement AND sov.basedate = dimDate.date AND LOWER(sov.zonename) = :platform AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Daily' GROUP BY 1, 2, 3, 4;";

        final String EXPECTED_OUTPUT_BRAND_SOV_WEEKLY = "SELECT TO_CHAR(dimDate.firstDayOfWeek, 'yyyy-mm-dd') AS dateKey, sov.keyword, dsp.placement_label placement, CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName, sum(sov.share) sharePercentage FROM (SELECT DISTINCT year, weekofyear, CAST(firstdayofweek AS DATE) AS firstDayOfWeek , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date WHERE date_sk BETWEEN :startDate AND :endDate) dimDate INNER JOIN fw.agg_sov_daily sov ON sov.basedate = dimDate.date INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement  AND sov.basedate = dimDate.date AND LOWER(sov.zonename) = :platform AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Weekly' GROUP BY 1, 2, 3, 4;";

        final String EXPECTED_OUTPUT_BRAND_SOV_MONTHLY = "SELECT TO_CHAR(dimDate.firstdayofmonth, 'yyyy-mm-dd') AS dateKey, sov.keyword, dsp.placement_label placement, CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName, sum(sov.share) sharePercentage FROM (SELECT DISTINCT year, month, CAST(firstdayofmonth AS DATE) AS firstDayOfMonth , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date WHERE date_sk BETWEEN :startDate AND :endDate) dimDate INNER JOIN fw.agg_sov_daily sov ON sov.basedate = dimDate.date INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement  AND sov.basedate = dimDate.date AND LOWER(sov.zonename) = :platform AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Monthly' GROUP BY 1, 2, 3, 4;";

        final String EXPECTED_OUTPUT_BRAND_SOV_HOURLY = "SELECT TO_CHAR(result.converted_ts, 'yyyy-MM-dd') AS dateKey, CAST(EXTRACT(HOUR FROM result.converted_ts) AS INTEGER) as hour, result.time_zone, result.keyword, result.placement, result.brandName, SUM(result.sharePercentage) sharePercentage FROM ( SELECT TO_TIMESTAMP(TO_CHAR(dimDate.dateKey, 'yyyy-MM-dd') || ' ' || hour, 'yyyy-MM-dd HH:MI:SS') converted_ts, countryFilter.time_zone, sov.keyword, dsp.placement_label placement, CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName, sov.share sharePercentage FROM (SELECT DISTINCT year, month, dayofmonth, CAST(date AS DATE) dateKey , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date) dimDate INNER JOIN fw.agg_sov_daily sov ON sov.basedate = dimDate.date INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement AND sov.basedate = dimDate.date AND LOWER(sov.zonename) = :platform AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Hourly' INNER JOIN (SELECT DISTINCT countryTable.time_zone FROM ams.t_business_unit businessUnitTable INNER JOIN ams.t_client_country clientCountryTable ON businessUnitTable.client_country_id = clientCountryTable.id INNER JOIN ams.t_country countryTable ON clientCountryTable.country_id = countryTable.id WHERE businessUnitTable.id = :businessUnitId) countryFilter ON 1 = 1 ) result where result.converted_ts BETWEEN :startDate AND :endDate GROUP BY 1, 2, 3, 4, 5, 6;";
        
        SovDataRepositoryImpl sovDataRepository = new SovDataRepositoryImpl();

        // For Daily

        SovReportFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_BRAND_SOV_DAILY, SovReportFilter.class);

        String query = sovDataRepository.generateBrandSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_BRAND_SOV_DAILY, query);

        // For Weekly

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_BRAND_SOV_WEEKLY, SovReportFilter.class);

        query = sovDataRepository.generateBrandSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_BRAND_SOV_WEEKLY, query);

        // For Monthly

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_BRAND_SOV_MONTHLY, SovReportFilter.class);

        query = sovDataRepository.generateBrandSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_BRAND_SOV_MONTHLY, query);

        // For Hourly

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_BRAND_SOV_HOURLY, SovReportFilter.class);

        query = sovDataRepository.generateBrandSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_BRAND_SOV_HOURLY, query);
    }

    @Test
    public void testAsinSov() throws JsonProcessingException {

        final String JSON_INPUT_ASIN_SOV_DAILY =
                "{\"frequency\":\"2\",\"asinSov\":true,\"brandSov\":false,\"dateRange\":{\"label\":\"Last 14 Days\",\"startDate\":\"2020-12-18T19:00:00.000Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2020-12-19\",\"endDate\":\"2021-01-01\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"Organic Rank\"],\"keywords\":[\"chocolate\"]}";

        final String JSON_INPUT_ASIN_SOV_WEEKLY =
                "{\"frequency\":\"3\",\"asinSov\":true,\"brandSov\":false,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-10-03T19:00:00.000Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2020-10-04\",\"endDate\":\"2021-01-02\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"Organic Rank\"],\"keywords\":[\"chocolate\"]}";

        final String JSON_INPUT_ASIN_SOV_MONTHLY =
                "{\"frequency\":\"4\",\"asinSov\":true,\"brandSov\":false,\"dateRange\":{\"label\":\"Last Month\",\"startDate\":\"2020-12-31T19:00:00.000Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2021-01-01\",\"endDate\":\"2021-01-31\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"Organic Rank\"],\"keywords\":[\"chocolate\"]}";

        final String JSON_INPUT_ASIN_SOV_HOURLY =
                "{\"frequency\":\"1\",\"asinSov\":true,\"brandSov\":false,\"dateRange\":{\"label\":\"Custom Range\",\"startDate\":\"2020-12-28T09:58:29.257Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2021-04-13\",\"endDate\":\"2021-05-01\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"Organic Rank\"],\"keywords\":[\"chocolate\"]}";

        final String JSON_INPUT_ASIN_SOV_DAILY_WITH_ASIN_FILTER =
                "{\"frequency\":\"2\",\"asinSov\":true,\"brandSov\":false,\"dateRange\":{\"label\":\"Last 14 Days\",\"startDate\":\"2020-12-18T19:00:00.000Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2020-12-19\",\"endDate\":\"2021-01-01\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"Organic Rank\"],\"keywords\":[\"chocolate\"],\"asins\":[\"B07PN9TFM5\"]}";

        final String JSON_INPUT_ASIN_SOV_WEEKLY_WITH_ASIN_FILTER =
                "{\"frequency\":\"3\",\"asinSov\":true,\"brandSov\":false,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-10-03T19:00:00.000Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2020-10-04\",\"endDate\":\"2021-01-02\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"Organic Rank\"],\"keywords\":[\"chocolate\"],\"asins\":[\"B07PN9TFM5\"]}";

        final String JSON_INPUT_ASIN_SOV_MONTHLY_WITH_ASIN_FILTER =
                "{\"frequency\":\"4\",\"asinSov\":true,\"brandSov\":false,\"dateRange\":{\"label\":\"Last 6 Months\",\"startDate\":\"2020-07-31T19:00:00.000Z\",\"endDate\":\"2021-01-01T18:59:59.999Z\"},\"startDate\":\"2020-08-01\",\"endDate\":\"2021-01-01\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"retailerPlatformId\":\"1\",\"placement\":[\"Organic Rank\"],\"keywords\":[\"chocolate\"],\"asins\":[\"B07PN9TFM5\"]}";

        final String JSON_INPUT_ASIN_SOV_HOURLY_WITH_ASIN_FILTER =
                "{\"frequency\":\"1\",\"asinSov\":true,\"brandSov\":false,\"dateRange\":{\"label\":\"Custom Range\",\"startDate\":\"2020-12-28T10:45:22.016Z\",\"endDate\":\"2020-12-31T19:00:00.000Z\"},\"startDate\":\"2020-12-28\",\"endDate\":\"2021-01-01\",\"platform\":\"amazon.com\",\"businessUnitId\":39,\"countryCode\":\"US\",\"retailer\":\"Amazon\",\"placement\":[\"Organic Rank\"],\"keywords\":[\"chocolate\"],\"asins\":[\"B07PN9TFM5\"]}";

        final String EXPECTED_OUTPUT_ASIN_SOV_DAILY = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.asin   asin                                                                                                                 ,\n" +
                "        MAX(ta.asin_title)    title                                                                                                 ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        fw.agg_sov_asin_daily sov\n" +
                "LEFT JOIN ams.t_asin ta ON ta.asin = sov.asin\n" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "                AND     sov.period_aggregation = 'Daily'\n" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";
        final String EXPECTED_OUTPUT_ASIN_SOV_WEEKLY = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.asin   asin                                                                                                                 ,\n" +
                "        MAX(ta.asin_title)    title                                                                                               ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        fw.agg_sov_asin_daily sov\n" +
                "LEFT JOIN ams.t_asin ta ON ta.asin = sov.asin\n" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "                AND     sov.period_aggregation = 'Weekly'\n" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";
        final String EXPECTED_OUTPUT_ASIN_SOV_MONTHLY = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.asin   asin                                                                                                                 ,\n" +
                "        MAX(ta.asin_title)    title                                                                                          ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        fw.agg_sov_asin_daily sov\n" +
                "LEFT JOIN ams.t_asin ta ON ta.asin = sov.asin\n" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "                AND     sov.period_aggregation = 'Monthly'\n" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";
        final String EXPECTED_OUTPUT_ASIN_SOV_HOURLY = "SELECT\n" +
                "        TO_CHAR(result.converted_ts, 'yyyy-MM-dd')              AS dateKey ,\n" +
                "        CAST(EXTRACT(HOUR FROM result.converted_ts) AS INTEGER) AS hour    ,\n" +
                "        result.time_zone                                                   ,\n" +
                "        result.keyword                                                     ,\n" +
                "        result.placement                                                   ,\n" +
                "        result.brandName                                                   ,\n" +
                "        result.asin                                               AS asin  ,\n" +
                "        MAX(ta.asin_title) title                                      ,\n" +
                "        AVG(result.rank)        rank\n" +
                "FROM\n" +
                "        (\n" +
                "                SELECT\n" +
                "                        TO_TIMESTAMP(sov.basedate\n" +
                "                                || ' '\n" +
                "                                || hour, 'yyyy-MM-dd HH:MI:SS') converted_ts ,\n" +
                "                        timeFilter.time_zone                                                      ,\n" +
                "                        sov.keyword                                                      ,\n" +
                "                        dsp.placement_label                                                                                            placement ,\n" +
                "                        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "                        sov.asin                                                                                                         asin ,\n" +
                "                        sov.organic_rank rank\n" +
                "                FROM\n" +
                "                        fw.agg_sov_asin_daily sov\n" +
                "                INNER JOIN\n" +
                "                        masterdata.dim_sov_placement dsp\n" +
                "                ON\n" +
                "                        sov.placement = dsp.placement\n" +
                "                AND     LOWER(sov.zonename) = :platform\n" +
                "                AND     LOWER(dsp.placement_label) IN (:placements)\n" +
                "                AND     dsp.isactive             = TRUE\n" +
                "                AND     dsp.country              = :countryCode\n" +
                "                AND     dsp.retailer_platform_id = :retailerPlatformId\n" +
                "                AND     sov.keyword IN (:keywords)\n" +
                "                AND     sov.period_aggregation = 'Hourly'\n" +
                "                INNER JOIN\n" +
                "                        (\n" +
                "                                SELECT DISTINCT\n" +
                "                                        countryTable.time_zone\n" +
                "                                FROM\n" +
                "                                        ams.t_business_unit businessUnitTable\n" +
                "                                INNER JOIN\n" +
                "                                        ams.t_client_country clientCountryTable\n" +
                "                                ON\n" +
                "                                        businessUnitTable.client_country_id = clientCountryTable.id\n" +
                "                                INNER JOIN\n" +
                "                                        ams.t_country countryTable\n" +
                "                                ON\n" +
                "                                        clientCountryTable.country_id = countryTable.id\n" +
                "                                WHERE\n" +
                "                                        businessUnitTable.id = :businessUnitId  ) timeFilter\n" +
                "                ON\n" +
                "                        1 = 1 ) result\n" +
                "LEFT JOIN ams.t_asin ta ON ta.asin = result.asin\n" +
                "WHERE\n" +
                "        result.converted_ts BETWEEN :hourlyStartDateTime AND     :hourlyEndDateTime \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5 ,\n" +
                "        6 ,\n" +
                "        7;";
        final String EXPECTED_OUTPUT_ASIN_SOV_DAILY_WITH_ASIN_FILTER = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.asin   asin                                                                                                                 ,\n" +
                "        MAX(ta.asin_title)    title                                                                                                 ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        fw.agg_sov_asin_daily sov\n" +
                "LEFT JOIN ams.t_asin ta ON ta.asin = sov.asin\n" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "                AND     sov.asin IN (:asins)\n" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "                AND     sov.period_aggregation = 'Daily'\n" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";
        final String EXPECTED_OUTPUT_ASIN_SOV_WEEKLY_WITH_ASIN_FILTER = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.asin   asin                                                                                                                 ,\n" +
                "        MAX(ta.asin_title)    title                                                                                               ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        fw.agg_sov_asin_daily sov\n" +
                "LEFT JOIN ams.t_asin ta ON ta.asin = sov.asin\n" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "                AND     sov.asin IN (:asins)\n" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "                AND     sov.period_aggregation = 'Weekly'\n" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";
        final String EXPECTED_OUTPUT_ASIN_SOV_MONTHLY_WITH_ASIN_FILTER = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.asin   asin                                                                                                                 ,\n" +
                "        MAX(ta.asin_title)    title                                                                                          ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        fw.agg_sov_asin_daily sov\n" +
                "LEFT JOIN ams.t_asin ta ON ta.asin = sov.asin\n" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "                AND     sov.asin IN (:asins)\n" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "                AND     sov.period_aggregation = 'Monthly'\n" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";
        final String EXPECTED_OUTPUT_ASIN_SOV_HOURLY_WITH_ASIN_FILTER = "SELECT\n" +
                "        TO_CHAR(result.converted_ts, 'yyyy-MM-dd')              AS dateKey ,\n" +
                "        CAST(EXTRACT(HOUR FROM result.converted_ts) AS INTEGER) AS hour    ,\n" +
                "        result.time_zone                                                   ,\n" +
                "        result.keyword                                                     ,\n" +
                "        result.placement                                                   ,\n" +
                "        result.brandName                                                   ,\n" +
                "        result.asin                                               AS asin  ,\n" +
                "        MAX(ta.asin_title) title                                      ,\n" +
                "        AVG(result.rank)        rank\n" +
                "FROM\n" +
                "        (\n" +
                "                SELECT\n" +
                "                        TO_TIMESTAMP(sov.basedate\n" +
                "                                || ' '\n" +
                "                                || hour, 'yyyy-MM-dd HH:MI:SS') converted_ts ,\n" +
                "                        timeFilter.time_zone                                                      ,\n" +
                "                        sov.keyword                                                      ,\n" +
                "                        dsp.placement_label                                                                                            placement ,\n" +
                "                        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "                        sov.asin                                                                                                         asin ,\n" +
                "                        sov.organic_rank rank\n" +
                "                FROM\n" +
                "                        fw.agg_sov_asin_daily sov\n" +
                "                INNER JOIN\n" +
                "                        masterdata.dim_sov_placement dsp\n" +
                "                ON\n" +
                "                        sov.placement = dsp.placement\n" +
                "                AND     sov.asin IN (:asins)\n" +
                "                AND     LOWER(sov.zonename) = :platform\n" +
                "                AND     LOWER(dsp.placement_label) IN (:placements)\n" +
                "                AND     dsp.isactive             = TRUE\n" +
                "                AND     dsp.country              = :countryCode\n" +
                "                AND     dsp.retailer_platform_id = :retailerPlatformId\n" +
                "                AND     sov.keyword IN (:keywords)\n" +
                "                AND     sov.period_aggregation = 'Hourly'\n" +
                "                INNER JOIN\n" +
                "                        (\n" +
                "                                SELECT DISTINCT\n" +
                "                                        countryTable.time_zone\n" +
                "                                FROM\n" +
                "                                        ams.t_business_unit businessUnitTable\n" +
                "                                INNER JOIN\n" +
                "                                        ams.t_client_country clientCountryTable\n" +
                "                                ON\n" +
                "                                        businessUnitTable.client_country_id = clientCountryTable.id\n" +
                "                                INNER JOIN\n" +
                "                                        ams.t_country countryTable\n" +
                "                                ON\n" +
                "                                        clientCountryTable.country_id = countryTable.id\n" +
                "                                WHERE\n" +
                "                                        businessUnitTable.id = :businessUnitId  ) timeFilter\n" +
                "                ON\n" +
                "                        1 = 1 ) result\n" +
                "LEFT JOIN ams.t_asin ta ON ta.asin = result.asin\n" +
                "WHERE\n" +
                "        result.converted_ts BETWEEN :hourlyStartDateTime AND     :hourlyEndDateTime \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5 ,\n" +
                "        6 ,\n" +
                "        7;";
        SovDataRepositoryImpl sovDataRepository = new SovDataRepositoryImpl();
        // mock the timezone retrieval so that no conneciton to Redshift is requiured.
        sovDataRepository = Mockito.spy(sovDataRepository);
        Mockito.doReturn("US/Pacific").when(sovDataRepository).getTimeZone(Mockito.anyInt());

        // mock the timezone retrieval query result
        sovDataRepository = Mockito.spy(sovDataRepository);
        Mockito.doReturn("US/Pacific").when(sovDataRepository).getTimeZone(Mockito.anyInt());

        // mock the timezone retrieval query result
        sovDataRepository = Mockito.spy(sovDataRepository);
        Mockito.doReturn("US/Pacific").when(sovDataRepository).getTimeZone(Mockito.anyInt());

        // For Daily

        SovReportFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_SOV_DAILY, SovReportFilter.class);

        String query = sovDataRepository.generateAsinSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_ASIN_SOV_DAILY, query);

        // For Weekly

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_SOV_WEEKLY, SovReportFilter.class);

        query = sovDataRepository.generateAsinSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_ASIN_SOV_WEEKLY, query);

        // For Monthly

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_SOV_MONTHLY, SovReportFilter.class);

        query = sovDataRepository.generateAsinSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_ASIN_SOV_MONTHLY, query);

        // For Hourly

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_SOV_HOURLY, SovReportFilter.class);

        query = sovDataRepository.generateAsinSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_ASIN_SOV_HOURLY, query);


        // For Daily With Asin Filter

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_SOV_DAILY_WITH_ASIN_FILTER, SovReportFilter.class);

        query = sovDataRepository.generateAsinSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_ASIN_SOV_DAILY_WITH_ASIN_FILTER, query);

        // For Weekly With Asin Filter

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_SOV_WEEKLY_WITH_ASIN_FILTER, SovReportFilter.class);

        query = sovDataRepository.generateAsinSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_ASIN_SOV_WEEKLY_WITH_ASIN_FILTER, query);

        // For Monthly With Asin Filter

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_SOV_MONTHLY_WITH_ASIN_FILTER, SovReportFilter.class);

        query = sovDataRepository.generateAsinSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_ASIN_SOV_MONTHLY_WITH_ASIN_FILTER, query);

        // For Hourly With Asin Filter

        filter = OBJECT_MAPPER.readValue(JSON_INPUT_ASIN_SOV_HOURLY_WITH_ASIN_FILTER, SovReportFilter.class);

        query = sovDataRepository.generateAsinSovQueryByFilter(filter).getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_ASIN_SOV_HOURLY_WITH_ASIN_FILTER, query);
    }
    @Test
    public void testPlacements() throws JsonProcessingException{

        final String EXPECTED_OUTPUT_BRAND_SOV_PLACEMENTS = "select retailer_platform_id,country, placement_label, is_asin_sov\n" +
                "from masterdata.dim_sov_placement\n" +
                "where isactive = 1 and is_visible = 1group by placement_label, retailer_platform_id,country, is_asin_sov;";
        SovDataRepositoryImpl sovDataRepository = new SovDataRepositoryImpl();

        String query = sovDataRepository.generatePlacementsQuery();

        Assert.assertEquals(EXPECTED_OUTPUT_BRAND_SOV_PLACEMENTS, query);

    }

    @Test
    public void testUngroupedBrands() throws JsonProcessingException{

        final String EXPECTED_OUTPUT_UNGROUPED_BRANDS = "WITH CTE_BRAND AS (\n" +
                "    select dim_sov_brand_country_id FROM ams.T_SEARCH_QUERY_BRAND_GROUP TSQBG\n" +
                "                inner join ams.T_BRAND_GROUP_DETAIL TBGD on TSQBG.id = TBGD.search_query_brand_group_id\n" +
                "    where business_unit_id = :businessUnitId\n" +
                ")\n" +
                "select DSBC.id,DSBC.brand from masterdata.DIM_SOV_BRAND_COUNTRY DSBC\n" +
                "                inner join ams.T_COUNTRY TC on TC.code = DSBC.country\n" +
                "                inner join ams.T_CLIENT_COUNTRY TCC on TC.id = TCC.country_id\n" +
                "                inner join ams.T_BUSINESS_UNIT TBU on TBU.client_country_id = TCC.id\n" +
                "                left join CTE_BRAND on CTE_BRAND.dim_sov_brand_country_id = DSBC.id\n" +
                "                and CTE_BRAND.dim_sov_brand_country_id is null\n" +
                "                where DSBC.brand ilike :brands\n" +
                "                and TBU.id = :businessUnitId\n" +
                "                and TBU.is_deleted = 'N'\n" +
                "                and TCC.is_deleted = 'N'\n" +
                "                and TC.is_deleted = 'N'\n" +
                "                and TC.is_active = 'Y'\n" +
                "                and DSBC.isactive = true\n" +
                "group by country, DSBC.id, DSBC.brand;";
        SovDataRepositoryImpl sovDataRepository = new SovDataRepositoryImpl();

        String query = sovDataRepository.generateUngroupedBrandsQuery(1L,"Nutri").getLeft();

        Assert.assertEquals(EXPECTED_OUTPUT_UNGROUPED_BRANDS, query);

    }

}