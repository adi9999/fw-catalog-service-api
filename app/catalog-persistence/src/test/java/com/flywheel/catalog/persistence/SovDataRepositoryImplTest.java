package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sov.PlacementModel;
import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.model.sov.SovDataModel;
import com.flywheel.catalog.api.model.sov.UngroupedBrandsModel;
import com.flywheel.commons.filter.SovReportFilter;
import com.flywheel.commons.filter.UngroupedBrandsFilter;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.Assert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@ExtendWith(MockitoExtension.class)
public class SovDataRepositoryImplTest {

    @InjectMocks
    private SovDataRepositoryImpl repository;

    @Mock
    private JdbcTemplate redshiftTemplate;

    @Mock
    private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(repository);
    }

    private SovReportFilter getSovFilter() {
        SovReportFilter filter = new SovReportFilter();
        filter.setBusinessUnitId(1);
        List<String> keywords = new ArrayList<>();
        keywords.add("testKeyword");
        filter.setKeywords(keywords);
        List<String> placements = new ArrayList<>();
        keywords.add("testPlacement");
        filter.setBusinessUnitId(1);
        filter.setPlacement(placements);
        filter.setFrequency(2);
        filter.setStartDate("2020-12-24");
        filter.setEndDate("2021-01-06");
        filter.setPlatform("amazon.com");
        return filter;
    }

    @Test
    public void testGetWeightedBrandSovDataModels() {

        String queryLeft = "SELECT TO_CHAR(B.dateKey, 'yyyy-MM-dd')                                                                    dateKey,\n" +
                "       A.keyword,\n" +
                "       E.placement_label placement,\n" +
                "       CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                "       A.share                                                                                             sharePercentage,\n" +
                "       C.search_frequency_rank                                                                             sfr,\n" +
                "       POWER(C.search_frequency_rank, D.exponent)                                                          search_index,\n" +
                "       D.exponent\n" +
                "FROM fw.agg_sov_daily A\n" +
                "         JOIN (SELECT dayofmonth, month, year, date::DATE datekey, firstdayofweek::DATE firstdayofweek\n" +
                "               FROM vc.dim_date\n" +
                "               WHERE date_sk BETWEEN ? AND ?\n" +
                "               GROUP BY 1, 2, 3, 4, 5) B\n" +
                "              ON A.day_of_month = B.dayofmonth AND A.month = B.month AND A.year = B.year\n" +
                "         JOIN fw.search_rate_curve_lookup D ON B.datekey >= D.start_date AND B.datekey <= D.end_date            AND D.aggregation_interval = A.period_aggregation\n" +
                "         JOIN masterdata.dim_sov_placement E ON E.country = D.country AND E.placement = A.placement\n" +
                "         LEFT JOIN vc.fact_search_terms_weekly C\n" +
                "              ON C.start_date = B.firstdayofweek AND C.search_term = A.keyword AND C.interval = 'Weekly'                AND C.region = E.country AND C.department LIKE 'Amazon.%' AND C.latest_data = 1\n" +
                "WHERE A.period_aggregation = 'Daily'\n" +
                "  AND A.keyword IN (?,?)\n" +
                "  AND E.placement_label IN ()\n" +
                "  AND LOWER(A.zonename) = ?\n" +
                "  AND E.country = ?\n" +
                "  AND E.retailer_platform_id = ?\n" +
                "  AND E.isactive = TRUE\n" +
                "  AND E.is_visible = TRUE\n" +
                "  AND E.is_asin_sov = FALSE;";

        SovReportFilter filter = getSovFilter();
        List<Object> argsRight = new ArrayList<>();
        argsRight.add(20201224L);
        argsRight.add(20210106L);
        argsRight.addAll(filter.getKeywords());
        argsRight.addAll(filter.getPlacement());
        argsRight.add(filter.getPlatform().replace("amazon", StringUtils.EMPTY).toLowerCase());
        argsRight.add(filter.getCountryCode());
        argsRight.add(filter.getRetailerPlatformId());
        Object[] array = argsRight.toArray();
        Mockito.when(redshiftTemplate.queryForList(queryLeft, array)).thenReturn(preparedData());

        List<SovDataModel> list = repository.getWeightedBrandSovDataModels(filter);
        Assert.assertNotNull(list);
        Assert.assertEquals(1, list.size());
        Assert.assertEquals("candy", list.get(0).getKeyword());
        Assert.assertEquals("SP ATF", list.get(0).getPlacement());
        Assert.assertEquals("TIC TAC", list.get(0).getBrandName());

    }

    @Test
    public void testGetBrandSovDataModels() {
        String query = "SELECT TO_CHAR(dimDate.dateKey, 'yyyy-mm-dd') AS dateKey, sov.keyword, dsp.placement_label placement, " +
                "CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' " +
                "ELSE sov.brand_name END brandName, sum(sov.share) sharePercentage " +
                "FROM (SELECT DISTINCT year, month, dayofmonth, " +
                "CAST(date AS DATE) dateKey , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date WHERE date_sk BETWEEN :startDate AND :endDate) dimDate " +
                "INNER JOIN  sov ON sov.basedate = dimDate.date " +
                "INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement " +
                "AND sov.basedate = dimDate.date AND LOWER(sov.zonename) = :platform " +
                "AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE " +
                "AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId " +
                "AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Daily' GROUP BY 1, 2, 3, 4;";

        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.eq(query),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        List<SovDataModel> list = repository.getBrandSovDataModels(getSovFilter());

        Assert.assertNotNull(list);
        Assert.assertEquals(1, list.size());
        Assert.assertEquals("candy", list.get(0).getKeyword());
        Assert.assertEquals("SP ATF", list.get(0).getPlacement());
        Assert.assertEquals("TIC TAC", list.get(0).getBrandName());
    }

    @Test
    public void testGetAsinSovDataModels() {
        String query = "SELECT\n" +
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

        Mockito.when(repository.getTimeZone(1)).thenReturn("UTC");
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.eq(query),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        List<SovDataModel> list = repository.getAsinSovDataModels(getSovFilter());

        Assert.assertNotNull(list);
        Assert.assertEquals(1, list.size());
        Assert.assertEquals("candy", list.get(0).getKeyword());
        Assert.assertEquals("SP ATF", list.get(0).getPlacement());
        Assert.assertEquals("TIC TAC", list.get(0).getBrandName());
    }

    @Test
    public void testGetSfrDateRanges() {
        String query = "SELECT A.aggregation_interval,        TO_CHAR(A.start_date, 'yyyy-MM-dd') start_date,        TO_CHAR(A.data_pull_week, 'yyyy-MM-dd') data_pull_week\n" +
                "FROM (\n" +
                "         SELECT \"interval\"   aggregation_interval,\n" +
                "                start_date,\n" +
                "                data_pull_week,\n" +
                "                ROW_NUMBER()\n" +
                "                OVER (PARTITION BY aggregation_interval ORDER BY start_date DESC, data_pull_week DESC) row_num\n" +
                "         FROM vc.fact_search_terms_weekly\n" +
                "         WHERE start_date >= '{START_DATE}'\n" +
                "           AND region = ?\n" +
                "           AND department LIKE 'Amazon.%'\n" +
                "           AND latest_data = 1\n" +
                "     ) A\n" +
                "WHERE A.row_num = 1;";
        query = query.replace("{START_DATE}",
                LocalDate.now().withDayOfMonth(1).minusMonths(2L).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        Mockito.when(redshiftTemplate.queryForList(query, "UTC")).thenReturn(preparedData());
        List<SfrDateRangeModel> list = repository.getSfrDateRanges("UTC");

        Assert.assertNotNull(list);
        Assert.assertEquals(1, list.size());
    }

    @Test
    public void testGetPlacements() {
        String query = "select retailer_platform_id,country, placement_label, is_asin_sov\n" +
                "from masterdata.dim_sov_placement\n" +
                "where isactive = 1 and is_visible = 1group by placement_label, retailer_platform_id,country, is_asin_sov;";
        Mockito.when(redshiftTemplate.queryForList(query)).thenReturn(preparedData());
        List<PlacementModel> list = repository.getPlacements();

        Assert.assertNotNull(list);
        Assert.assertEquals(1, list.size());
    }

    @Test
    public void testGetUngroupedBrands() {
        UngroupedBrandsFilter filter = new UngroupedBrandsFilter();
        filter.setBrand("Kitkat");
        filter.setBusinessUnitId(1L);
        String query = "WITH CTE_BRAND AS (\n" +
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
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.eq(query),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        List<UngroupedBrandsModel> list = repository.getUngroupedBrands(filter);

        Assert.assertNotNull(list);
        Assert.assertEquals(1, list.size());
    }

    public List<Map<String, Object>> preparedData() {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("id", 1L);
        map.put("brand", "testBrand");
        map.put("asin", "testasin");
        map.put("keyword", "candy");
        map.put("placement", "SP ATF");
        map.put("brandName", "TIC TAC");
        list.add(map);
        return list;
    }
}