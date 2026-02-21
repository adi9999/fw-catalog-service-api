package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.repository.AmazonSovDataRepository;
import com.flywheel.commons.datatype.Retailer;
import com.flywheel.commons.filter.SovReportFilter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@Qualifier(Retailer.RETAILER_STRING.AMAZON)
public class AmazonSovDataRepositoryImpl extends BaseSovDataRepositoryImpl implements AmazonSovDataRepository {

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

        String startDate =
                LocalDate.now()
                        .withDayOfMonth(1)
                        .minusMonths(2L)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        MapSqlParameterSource sqlParameters = new MapSqlParameterSource();
        sqlParameters.addValue("region", region);
        sqlParameters.addValue("startDate", startDate);

        List<SfrDateRangeModel> sfrDateRangeModels =
                getRedshiftNamedJdbcTemplate()
                        .queryForList(sqlQuery, sqlParameters)
                        .stream()
                        .map(SfrDateRangeModel::fromMap)
                        .collect(Collectors.toList());

        return sfrDateRangeModels;
    }

    @Override
    protected Pair<String, SqlParameterSource> generateWeightedBrandSovQueryAndArgs(SovReportFilter filter) {
        String sqlQuery = getWeightedBrandSql(filter);

        Long startDate = getParsedDate(filter.getStartDate());
        Long endDate = getParsedDate(filter.getEndDate());

        String zoneName = filter.getPlatform().replace("amazon", StringUtils.EMPTY).toLowerCase();

        MapSqlParameterSource sqlParameters = new MapSqlParameterSource();
        sqlParameters.addValue("startDate", startDate);
        sqlParameters.addValue("endDate", endDate);
        sqlParameters.addValue("keywords", filter.getKeywords());
        sqlParameters.addValue("placements", filter.getPlacement());
        sqlParameters.addValue("zoneName", zoneName);
        sqlParameters.addValue("countryCode", filter.getCountryCode());
        sqlParameters.addValue("retailerPlatformId", filter.getRetailerPlatformId());

        return Pair.of(sqlQuery, sqlParameters);
    }

    private static final String SFR_DATE_RANGES_SQL =
            "SELECT A.aggregation_interval, " +
                    "       TO_CHAR(A.start_date, 'yyyy-MM-dd') start_date, " +
                    "       TO_CHAR(A.data_pull_week, 'yyyy-MM-dd') data_pull_week\n" +
                    "FROM (\n" +
                    "         SELECT \"interval\"   aggregation_interval,\n" +
                    "                start_date,\n" +
                    "                data_pull_week,\n" +
                    "                ROW_NUMBER()\n" +
                    "                OVER (PARTITION BY aggregation_interval ORDER BY start_date DESC, data_pull_week DESC) row_num\n" +
                    "         FROM vc.fact_search_terms_weekly\n" +
                    "         WHERE start_date >= :startDate\n" +
                    "           AND region = :region\n" +
                    "           AND department LIKE 'Amazon.%'\n" +
                    "           AND latest_data = 1\n" +
                    "     ) A\n" +
                    "WHERE A.row_num = 1;";

    private static final String WEIGHTED_BRAND_SOV_DAILY_SQL =
            "SELECT\n" +
                    "    TO_CHAR(B.dateKey, 'yyyy-MM-dd')   dateKey,\n" +
                    "    A.keyword,\n" +
                    "    E.placement_label placement,\n" +
                    "    CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                    "    A.share sharePercentage,\n" +
                    "    C.search_frequency_rank sfr,\n" +
                    "    POWER(C.search_frequency_rank, D.exponent)  search_index,\n" +
                    "    D.exponent\n" +
                    "FROM fw.agg_sov_daily A\n" +
                    "    JOIN (\n" +
                    "        SELECT dayofmonth, month, year, date::DATE datekey, firstdayofweek::DATE firstdayofweek\n" +
                    "        FROM vc.dim_date\n" +
                    "        WHERE date_sk BETWEEN :startDate AND :endDate\n" +
                    "        GROUP BY 1, 2, 3, 4, 5\n" +
                    "       ) B\n" +
                    "      ON A.day_of_month = B.dayofmonth AND A.month = B.month AND A.year = B.year\n" +
                    "    JOIN fw.search_rate_curve_lookup D\n" +
                    "        ON B.datekey >= D.start_date\n" +
                    "               AND B.datekey <= D.end_date\n" +
                    "               AND D.aggregation_interval = A.period_aggregation\n" +
                    "    JOIN masterdata.dim_sov_placement E\n" +
                    "        ON E.country = D.country\n" +
                    "               AND E.placement = A.placement\n" +
                    "    LEFT JOIN vc.fact_search_terms_weekly C\n" +
                    "        ON C.start_date = B.firstdayofweek\n" +
                    "               AND C.search_term = A.keyword\n" +
                    "               AND C.interval = 'Weekly'\n" +
                    "               AND C.region = E.country\n" +
                    "               AND C.department LIKE 'Amazon.%'\n" +
                    "               AND C.latest_data = 1\n" +
                    "WHERE A.period_aggregation = 'Daily'\n" +
                    "  AND A.keyword IN (:keywords)\n" +
                    "  AND E.placement_label IN (:placements)\n" +
                    "  AND LOWER(A.zonename) = :zoneName\n" +
                    "  AND E.country = :countryCode\n" +
                    "  AND E.retailer_platform_id = :retailerPlatformId\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";
    private static final String WEIGHTED_BRAND_SOV_WEEKLY_SQL =
            "SELECT\n" +
                    "    TO_CHAR(B.dateKey, 'yyyy-MM-dd')   dateKey,\n" +
                    "    A.keyword,\n" +
                    "    E.placement_label placement,\n" +
                    "    CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                    "    A.share sharePercentage,\n" +
                    "    C.search_frequency_rank sfr,\n" +
                    "    POWER(C.search_frequency_rank, D.exponent)  search_index,\n" +
                    "    D.exponent\n" +
                    "FROM fw.agg_sov_daily A\n" +
                    "         JOIN (\n" +
                    "                SELECT weekofyear, year, firstdayofweek::DATE datekey\n" +
                    "                FROM vc.dim_date\n" +
                    "                WHERE date_sk BETWEEN :startDate AND :endDate\n" +
                    "                GROUP BY 1, 2, 3\n" +
                    "               ) B\n" +
                    "              ON A.week = B.weekofyear AND A.year = B.year\n" +
                    "         JOIN fw.search_rate_curve_lookup D\n" +
                    "             ON B.datekey >= D.start_date\n" +
                    "                    AND B.datekey <= D.end_date\n" +
                    "                    AND D.aggregation_interval = A.period_aggregation\n" +
                    "         JOIN masterdata.dim_sov_placement E\n" +
                    "             ON E.country = D.country\n" +
                    "                    AND E.placement = A.placement\n" +
                    "         LEFT JOIN vc.fact_search_terms_weekly C\n" +
                    "             ON C.start_date = B.datekey\n" +
                    "                    AND C.search_term = A.keyword\n" +
                    "                    AND C.interval = A.period_aggregation\n" +
                    "                    AND C.region = E.country AND C.department LIKE 'Amazon.%'\n" +
                    "                    AND C.latest_data = 1\n" +
                    "WHERE A.period_aggregation = 'Weekly'\n" +
                    "  AND A.keyword IN (:keywords)\n" +
                    "  AND E.placement_label IN (:placements)\n" +
                    "  AND LOWER(A.zonename) = :zoneName\n" +
                    "  AND E.country = :countryCode\n" +
                    "  AND E.retailer_platform_id = :retailerPlatformId\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";
    private static final String WEIGHTED_BRAND_SOV_MONTHLY_SQL =
            "SELECT \n" +
                    "    TO_CHAR(B.dateKey, 'yyyy-MM-dd')   dateKey,\n" +
                    "    A.keyword,\n" +
                    "    E.placement_label placement,\n" +
                    "    CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                    "    A.share sharePercentage,\n" +
                    "    C.search_frequency_rank sfr,\n" +
                    "    POWER(C.search_frequency_rank, D.exponent)  search_index,\n" +
                    "    D.exponent\n" +
                    "FROM fw.agg_sov_daily A\n" +
                    "         JOIN (\n" +
                    "                SELECT month, year, firstdayofmonth::DATE datekey\n" +
                    "                FROM vc.dim_date\n" +
                    "                WHERE date_sk BETWEEN :startDate AND :endDate\n" +
                    "                GROUP BY 1, 2, 3\n" +
                    "               ) B\n" +
                    "              ON A.month = B.month AND A.year = B.year\n" +
                    "         JOIN fw.search_rate_curve_lookup D \n" +
                    "             ON B.datekey >= D.start_date \n" +
                    "                    AND B.datekey <= D.end_date \n" +
                    "                    AND D.aggregation_interval = A.period_aggregation\n" +
                    "         JOIN masterdata.dim_sov_placement E \n" +
                    "             ON E.country = D.country \n" +
                    "                    AND E.placement = A.placement\n" +
                    "         LEFT JOIN vc.fact_search_terms_weekly C\n" +
                    "              ON C.start_date = B.datekey \n" +
                    "                     AND C.search_term = A.keyword \n" +
                    "                     AND C.interval = A.period_aggregation \n" +
                    "                     AND C.region = E.country AND C.department LIKE 'Amazon.%' \n" +
                    "                     AND C.latest_data = 1\n" +
                    "WHERE A.period_aggregation = 'Monthly'\n" +
                    "  AND A.keyword IN (:keywords)\n" +
                    "  AND E.placement_label IN (:placements)\n" +
                    "  AND LOWER(A.zonename) = :zoneName\n" +
                    "  AND E.country = :countryCode\n" +
                    "  AND E.retailer_platform_id = :retailerPlatformId\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";

}
