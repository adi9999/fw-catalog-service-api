package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.repository.WalmartSovDataRepository;
import com.flywheel.commons.datatype.Retailer;
import com.flywheel.commons.filter.SovReportFilter;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@Qualifier(Retailer.RETAILER_STRING.WALMART)
public class WalmartSovDataRepositoryImpl extends BaseSovDataRepositoryImpl implements WalmartSovDataRepository {

    @Override
    public String getWeightedBrandDailyQuery() {
        return WEIGHTED_BRAND_SOV_DAILY_SQL;
    }

    @Override
    public String getWeightedBrandWeeklyQuery() {
        return WEIGHTED_BRAND_SOV_WEEKLY_SQL;
    }

    @Override
    public String getWeightedBrandMonthlyQuery() {
        return WEIGHTED_BRAND_SOV_MONTHLY_SQL;
    }

    @Override
    public String getSfrDateRangesQuery() {
        return SFR_DATE_RANGES_SQL;
    }

    @Override
    public List<SfrDateRangeModel> getSfrDateRanges(String region) {
        String sqlQuery = getSfrDateRangesQuery();

        List<SfrDateRangeModel> sfrDateRangeModels =
                getRedshiftJdbcTemplate()
                        .queryForList(sqlQuery)
                        .stream()
                        .map(SfrDateRangeModel::fromMap)
                        .collect(Collectors.toList());

        return sfrDateRangeModels;
    }

    @Override
    protected Pair<String, SqlParameterSource> generateWeightedBrandSovQueryAndArgs(SovReportFilter filter) {

        Long startDate = getParsedDate(filter.getStartDate());
        Long endDate = getParsedDate(filter.getEndDate());

        String zoneName = filter.getPlatform().toLowerCase();

        MapSqlParameterSource sqlParameters = new MapSqlParameterSource();
        sqlParameters.addValue("startDate", startDate);
        sqlParameters.addValue("endDate", endDate);
        sqlParameters.addValue("keywords", filter.getKeywords());
        sqlParameters.addValue("zipCode", filter.getZipCode());
        sqlParameters.addValue("placements", filter.getPlacement());
        sqlParameters.addValue("zoneName", zoneName);
        sqlParameters.addValue("countryCode", filter.getCountryCode());
        sqlParameters.addValue("retailerPlatformId", filter.getRetailerPlatformId());

        String sqlQuery = generateWeightedBrandSqlQuery(filter, sqlParameters);

        return Pair.of(sqlQuery, sqlParameters);
    }

    private String generateWeightedBrandSqlQuery(SovReportFilter filter, MapSqlParameterSource sqlParameters) {
        String sqlQuery = getWeightedBrandSql(filter);

        if ("All".equals(filter.getFulFillmentType())) {
            sqlQuery = sqlQuery.replace("<FULFILLMENT_TYPE_WHERE_CONDITION>", "");
        } else {
            sqlQuery =
                    sqlQuery.replace("<FULFILLMENT_TYPE_WHERE_CONDITION>",
                            "AND A.fulfillment_type = :fulfillmentType");
            sqlParameters.addValue("fulfillmentType", filter.getFulFillmentType());
        }

        return sqlQuery;
    }

    private static final String SFR_DATE_RANGES_SQL =
            "SELECT\n" +
                    "    'Daily'  aggregation_interval,\n" +
                    "    TO_CHAR(start_date, 'yyyy-MM-dd') start_date,\n" +
                    "    TO_CHAR(start_date, 'yyyy-MM-dd') data_pull_week\n" +
                    "FROM\n" +
                    "    walmart.fact_search_terms\n" +
                    "ORDER BY start_date DESC\n" +
                    "LIMIT 1;";
    private static final String WEIGHTED_BRAND_SOV_DAILY_SQL =
            "SELECT\n" +
                    "    TO_CHAR(B.dateKey, 'yyyy-MM-dd')    dateKey,\n" +
                    "    A.keyword   keyword,\n" +
                    "    E.placement_label placement,\n" +
                    "    CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                    "    A.share sharePercentage,\n" +
                    "    CAST(C.keyword_rank AS BIGINT)  sfr,\n" +
                    "    POWER(C.keyword_rank, D.exponent)   search_index,\n" +
                    "    D.exponent  exponent\n" +
                    "FROM\n" +
                    "    fw.agg_walmart_opd_sov_daily A\n" +
                    "        JOIN (\n" +
                    "                SELECT dayofmonth, month, year, date::DATE datekey, firstdayofweek::DATE firstdayofweek\n" +
                    "                FROM vc.dim_date\n" +
                    "                WHERE date_sk BETWEEN :startDate AND :endDate\n" +
                    "                GROUP BY 1, 2, 3, 4, 5\n" +
                    "            ) B ON A.day_of_month = B.dayofmonth AND A.month = B.month AND A.year = B.year\n" +
                    "        JOIN fw.search_rate_curve_lookup D\n" +
                    "            ON B.datekey >= D.start_date\n" +
                    "                   AND B.datekey <= D.end_date\n" +
                    "                   AND D.aggregation_interval = A.period_aggregation\n" +
                    "        JOIN masterdata.dim_sov_placement E\n" +
                    "            ON E.country = D.country\n" +
                    "                   AND E.placement = A.placement\n" +
                    "        LEFT JOIN walmart.fact_search_terms C\n" +
                    "            ON C.start_date = B.firstdayofweek\n" +
                    "                   AND C.search_keyword = A.keyword\n" +
                    "WHERE A.period_aggregation = 'Daily'\n" +
                    "  AND A.keyword IN (:keywords)\n" +
                    "  AND A.zip_code = :zipCode\n" +
                    "  <FULFILLMENT_TYPE_WHERE_CONDITION>\n" +
                    "  AND E.placement_label IN (:placements)\n" +
                    "  AND LOWER(A.zonename) = :zoneName\n" +
                    "  AND E.country = :countryCode\n" +
                    "  AND E.retailer_platform_id = :retailerPlatformId\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";
    private static final String WEIGHTED_BRAND_SOV_WEEKLY_SQL =
            "SELECT\n" +
                    "    TO_CHAR(B.dateKey, 'yyyy-MM-dd')    dateKey,\n" +
                    "    A.keyword   keyword,\n" +
                    "    E.placement_label placement,\n" +
                    "    CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                    "    A.share sharePercentage,\n" +
                    "    CAST(C.keyword_rank AS BIGINT) sfr,\n" +
                    "    POWER(C.keyword_rank, D.exponent)  search_index,\n" +
                    "    D.exponent  exponent\n" +
                    "FROM\n" +
                    "    fw.agg_walmart_opd_sov_daily A\n" +
                    "        JOIN (\n" +
                    "                SELECT weekofyear, year, firstdayofweek::DATE datekey\n" +
                    "                FROM vc.dim_date\n" +
                    "                WHERE date_sk BETWEEN :startDate AND :endDate\n" +
                    "                GROUP BY 1, 2, 3\n" +
                    "            ) B ON A.week = B.weekofyear AND A.year = B.year\n" +
                    "        JOIN fw.search_rate_curve_lookup D\n" +
                    "            ON B.datekey >= D.start_date\n" +
                    "                   AND B.datekey <= D.end_date\n" +
                    "                   AND D.aggregation_interval = A.period_aggregation\n" +
                    "        JOIN masterdata.dim_sov_placement E\n" +
                    "            ON E.country = D.country\n" +
                    "                   AND E.placement = A.placement\n" +
                    "        LEFT JOIN walmart.fact_search_terms C\n" +
                    "            ON C.start_date = B.datekey\n" +
                    "                   AND C.search_keyword = A.keyword\n" +
                    "WHERE A.period_aggregation = 'Weekly'\n" +
                    "  AND A.keyword IN (:keywords)\n" +
                    "  AND A.zip_code = :zipCode\n" +
                    "  <FULFILLMENT_TYPE_WHERE_CONDITION>\n" +
                    "  AND E.placement_label IN (:placements)\n" +
                    "  AND LOWER(A.zonename) = :zoneName\n" +
                    "  AND E.country = :countryCode\n" +
                    "  AND E.retailer_platform_id = :retailerPlatformId\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";
    private static final String WEIGHTED_BRAND_SOV_MONTHLY_SQL =
            "SELECT\n" +
                    "    TO_CHAR(B.dateKey, 'yyyy-MM-dd')    dateKey,\n" +
                    "    A.keyword   keyword,\n" +
                    "    E.placement_label   placement,\n" +
                    "    CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                    "    A.share sharePercentage,\n" +
                    "    CAST(C.keyword_rank AS BIGINT) sfr,\n" +
                    "    POWER(C.keyword_rank, D.exponent)  search_index,\n" +
                    "    D.exponent  exponent\n" +
                    "FROM\n" +
                    "    fw.agg_walmart_opd_sov_daily A\n" +
                    "        JOIN (\n" +
                    "                SELECT month, year, firstdayofmonth::DATE datekey\n" +
                    "                FROM vc.dim_date\n" +
                    "                WHERE date_sk BETWEEN :startDate AND :endDate\n" +
                    "                GROUP BY 1, 2, 3\n" +
                    "            ) B ON \tA.month = B.month AND A.year = B.year\n" +
                    "        JOIN fw.search_rate_curve_lookup D\n" +
                    "            ON B.datekey >= D.start_date\n" +
                    "                   AND B.datekey <= D.end_date\n" +
                    "                   AND D.aggregation_interval = A.period_aggregation\n" +
                    "        JOIN masterdata.dim_sov_placement E\n" +
                    "            ON E.country = D.country\n" +
                    "                   AND E.placement = A.placement\n" +
                    "        LEFT JOIN walmart.fact_search_terms C\n" +
                    "            ON C.start_date = B.datekey\n" +
                    "                   AND C.search_keyword = A.keyword\n" +
                    "WHERE A.period_aggregation = 'Monthly'\n" +
                    "  AND A.keyword IN (:keywords)\n" +
                    "  AND A.zip_code = :zipCode\n" +
                    "  <FULFILLMENT_TYPE_WHERE_CONDITION>\n" +
                    "  AND E.placement_label IN (:placements)\n" +
                    "  AND LOWER(A.zonename) = :zoneName\n" +
                    "  AND E.country = :countryCode\n" +
                    "  AND E.retailer_platform_id = :retailerPlatformId\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";
}
