package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sov.*;
import com.flywheel.catalog.api.repository.SovDataRepository;
import com.flywheel.commons.filter.SovReportFilter;

import com.flywheel.commons.filter.UngroupedBrandsFilter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import java.time.format.DateTimeFormatter;

/**
 * @author akhawar
 */

@Repository
public class SovDataRepositoryImpl  implements SovDataRepository {

    @Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftTemplate;

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;

    private final static Logger LOGGER = LoggerFactory.getLogger(SovDataRepositoryImpl.class);

    private static final String RETAILER_AMAZON = "AMAZON";

    private static final String RETAILER_WALMART = "WALMART";

    private static final String RETAILER_TARGET = "TARGET";

    private static final String PLATFORM_WALMART = "walmart.com";

    private static final String PLATFORM_TARGET = "target.com";

    private static final String FULFILLMENT_TYPE_ALL = "All";

    private static final String SOV_LAYER = "fw.agg_sov_daily";
    private static final String WALMART_SOV_LAYER = "fw.agg_walmart_opd_sov_daily";
    private static final String WALMART_ALL_SOV_LAYER = "fw.agg_walmart_all_sov_daily";
    private static final String TARGET_SOV_LAYER = "fw.agg_target_sov_daily";

    private static final String DATE_FORMAT = "yyyy-M-dd HH:mm:ss";
    private static final String DATE_FORMAT_ASIN_SHARE = "yyyy-MM-dd";

    final static String ASIN_SHARE_HOURLY_QUERY = "WITH CTE_DEPT AS\n" +
            "     (\n" +
            "              SELECT\n" +
            "                       department\n" +
            "              FROM\n" +
            "                       vc.fact_search_terms_weekly\n" +
            "              WHERE\n" +
            "                       department LIKE 'Amazon.%%'\n" +
            "              GROUP BY\n" +
            "                       department\n" +
            "     )\n" +
            "   , CTE_FILTER AS\n" +
            "     (\n" +
            "              SELECT\n" +
            "                       countryTable.code \"country\"\n" +
            "                     , keywordTable.KEYWORD AS keyword_x\n" +
            "                     , CASE\n" +
            "                                WHEN countryTable.code = 'US'\n" +
            "                                         THEN '.Com'\n" +
            "                                WHEN countryTable.code = 'CA'\n" +
            "                                         THEN '.Ca'\n" +
            "                                WHEN countryTable.code = 'DE'\n" +
            "                                         THEN '.De'\n" +
            "                                WHEN countryTable.code = 'UK'\n" +
            "                                         THEN '.Co.uk'\n" +
            "                                WHEN countryTable.code = 'FR'\n" +
            "                                         THEN '.Fr'\n" +
            "                                WHEN countryTable.code = 'IT'\n" +
            "                                         THEN '.it'\n" +
            "                                WHEN countryTable.code = 'JP'\n" +
            "                                         THEN '.co.jp'\n" +
            "                                WHEN countryTable.code = 'ES'\n" +
            "                                         THEN '.Es'\n" +
            "                                WHEN countryTable.code = 'MX'\n" +
            "                                         THEN '.com.mx'\n" +
            "                                WHEN countryTable.code = 'NL'\n" +
            "                                         THEN '.Nl'\n" +
            "                                WHEN countryTable.code = 'IN'\n" +
            "                                         THEN '.in'\n" +
            "                                WHEN countryTable.code = 'AU'\n" +
            "                                         THEN '.com.au'\n" +
            "                                WHEN countryTable.code = 'AE'\n" +
            "                                         THEN '.ae'\n" +
            "                                WHEN countryTable.code = 'SE'\n" +
            "                                         THEN '.se'\n" +
            "                                WHEN countryTable.code = 'BR'\n" +
            "                                         THEN '.com.br'\n" +
            "                       END AS zonename\n" +
            "              FROM\n" +
            "                       ams.t_keyword keywordTable\n" +
            "                       JOIN\n" +
            "                                ams.t_business_unit businessUnitTable\n" +
            "                                ON\n" +
            "                                         keywordTable.business_unit_id = businessUnitTable.id\n" +
            "                                         AND businessUnitTable.is_deleted   = 'N'\n" +
            "                       JOIN\n" +
            "                                ams.t_client_country clientCountryTable\n" +
            "                                ON\n" +
            "                                         businessUnitTable.client_country_id = clientCountryTable.id\n" +
            "                                         AND clientCountryTable.is_deleted   = 'N'\n" +
            "                       JOIN\n" +
            "                                ams.t_client clientTable\n" +
            "                                ON\n" +
            "                                         clientCountryTable.client_id     = clientTable.id\n" +
            "                                         AND clientTable.is_deleted = 'N'\n" +
            "                       JOIN\n" +
            "                                ams.t_country countryTable\n" +
            "                                ON\n" +
            "                                         clientCountryTable.country_id     = countryTable.id\n" +
            "                                         AND countryTable.is_deleted = 'N'\n" +
            "              WHERE\n" +
            "                       businessUnitTable.id = :businessUnitId\n" + //busniess unit id
            "              GROUP BY\n" +
            "                       countryTable.code\n" +
            "                     , keyword_x\n" +
            "                     , zonename\n" +
            "     )\n" +
            "   , CTE_SOV AS\n" +
            "     (\n" +
            "                SELECT \n" +
            "                           fwsov.keyword AS keyword\n" +
            "                         , placement\n" +
            "                         , CASE\n" +
            "                                      WHEN cteFilter.\"country\" = 'US'\n" +
            "                                                 THEN date(timezoneTable.us)\n" +
            "                                      WHEN cteFilter.\"country\" = 'CA'\n" +
            "                                                 THEN date(timezoneTable.ca)\n" +
            "                                      WHEN cteFilter.\"country\" = 'DE'\n" +
            "                                                 THEN date(timezoneTable.de)\n" +
            "                                      WHEN cteFilter.\"country\" = 'UK'\n" +
            "                                                 THEN date(timezoneTable.uk)\n" +
            "                                      WHEN cteFilter.\"country\" = 'FR'\n" +
            "                                                 THEN date(timezoneTable.fr)\n" +
            "                                      WHEN cteFilter.\"country\" = 'IT'\n" +
            "                                                 THEN date(timezoneTable.it)\n" +
            "                                      WHEN cteFilter.\"country\" = 'JP'\n" +
            "                                                 THEN date(timezoneTable.jp)\n" +
            "                                      WHEN cteFilter.\"country\" = 'ES'\n" +
            "                                                 THEN date(timezoneTable.es)\n" +
            "                                      WHEN cteFilter.\"country\" = 'MX'\n" +
            "                                                 THEN date(timezoneTable.mx)\n" +
            "                                      WHEN cteFilter.\"country\" = 'NL'\n" +
            "                                                 THEN date(timezoneTable.nl)\n" +
            "                                      WHEN cteFilter.\"country\" = 'IN'\n" +
            "                                                 THEN date(timezoneTable.\"in\")\n" +
            "                                      WHEN cteFilter.\"country\" = 'AU'\n" +
            "                                                 THEN date(timezoneTable.au)\n" +
            "                           END AS \"date\"\n" +
            "                         , CASE\n" +
            "                                      WHEN cteFilter.\"country\" = 'US'\n" +
            "                                                 THEN extract(hour from timezoneTable.us)\n" +
            "                                      WHEN cteFilter.\"country\" = 'CA'\n" +
            "                                                 THEN extract(hour from timezoneTable.ca)\n" +
            "                                      WHEN cteFilter.\"country\" = 'DE'\n" +
            "                                                 THEN extract(hour from timezoneTable.de)\n" +
            "                                      WHEN cteFilter.\"country\" = 'UK'\n" +
            "                                                 THEN extract(hour from timezoneTable.uk)\n" +
            "                                      WHEN cteFilter.\"country\" = 'FR'\n" +
            "                                                 THEN extract(hour from timezoneTable.fr)\n" +
            "                                      WHEN cteFilter.\"country\" = 'IT'\n" +
            "                                                 THEN extract(hour from timezoneTable.it)\n" +
            "                                      WHEN cteFilter.\"country\" = 'JP'\n" +
            "                                                 THEN extract(hour from timezoneTable.jp)\n" +
            "                                      WHEN cteFilter.\"country\" = 'ES'\n" +
            "                                                 THEN extract(hour from timezoneTable.es)\n" +
            "                                      WHEN cteFilter.\"country\" = 'MX'\n" +
            "                                                 THEN extract(hour from timezoneTable.mx)\n" +
            "                                      WHEN cteFilter.\"country\" = 'NL'\n" +
            "                                                 THEN extract(hour from timezoneTable.nl)\n" +
            "                                      WHEN cteFilter.\"country\" = 'IN'\n" +
            "                                                 THEN extract(hour from timezoneTable.\"in\")\n" +
            "                                      WHEN cteFilter.\"country\" = 'AU'\n" +
            "                                                 THEN extract(hour from timezoneTable.au)\n" +
            "                           END AS hour\n" +
            "                         , cteFilter.\"country\"\n" +
            "                         , fwsov.asin\n" +
            "                         , sum(fwsov.keyword_count)          as keyword_count_sum\n" +
            "                         , sum(fwsov.asin_sku_count)         as asin_sku_count_sum\n" +
            "                         , ROUND(asin_sku_count_sum * 1.0 / keyword_count_sum, 2) as share\n" +
            "                FROM\n" +
            "                           fw.agg_sov_asin_daily fwsov\n" +
            "                           JOIN\n" +
            "                                      vc.dim_timezone timezoneTable\n" +
            "                                      ON\n" +
            "                                                 timezoneTable.utc_date     = fwsov.basedate\n" +
            "                                                 AND timezoneTable.utc_hour = fwsov.hour\n" +
            "                           JOIN\n" +
            "                                      cte_filter cteFilter\n" +
            "                                      ON\n" +
            "                                                 cteFilter.keyword_x    = fwsov.keyword\n" +
            "                                                 AND cteFilter.zonename = fwsov.zonename\n" +
            "                WHERE\n" +
            "                           fwsov.period_aggregation = 'Hourly'\n" +
            "                           AND placement         IN (:placements)\n" + // placement
            "                           AND fwsov.keyword IN (:keywords)\n" + //keywords
            "                           %s\n" +  // brands
            "                           AND \"date\" >= :startDate\n" +
            "                           AND \"date\" <= :endDate\n" +
            "                 GROUP BY\n" +
            "                           fwsov.keyword\n" +
            "                         , fwsov.basedate\n" +
            "                         , placement\n" +
            "                         , fwsov.asin\n" +
            "                         , cteFilter.\"country\"" +
            "                         , timezoneTable.us,timezoneTable.ca,timezoneTable.de,timezoneTable.uk,timezoneTable.fr,timezoneTable.it,timezoneTable.jp,timezoneTable.es,timezoneTable.mx,timezoneTable.nl,timezoneTable.\"in\",timezoneTable.au"+
            "     )\n" +
            "   , CTE_SearchTerm AS\n" +
            "     (\n" +
            "            SELECT\n" +
            "                   region\n" +
            "                 , search_term AS search_term_x\n" +
            "                 , start_date\n" +
            "                 , search_frequency_rank\n" +
            "            FROM\n" +
            "                   vc.fact_search_terms_weekly\n" +
            "            WHERE\n" +
            "                   \"interval\" = 'Weekly'\n" +
            "                   AND department IN\n" +
            "                   (\n" +
            "                          SELECT\n" +
            "                                 department\n" +
            "                          FROM\n" +
            "                                 cte_dept\n" +
            "                   )\n" +
            "                   and start_date = TRUNC(DATE_TRUNC('week', CURRENT_DATE) - 8)\n" +
            "     )\n" +
            "SELECT\n" +
            "         TO_CHAR(cteSovFilter.DATE, 'yyyy-mm-dd') as dateKey\n" +
            "\t\t, cteSovFilter.hour\n" +
            "        , cteSovFilter.keyword\n" +
            "        , cteSovFilter.placement\n" +
            "        , cteSearchTerm.search_frequency_rank\n" +
            "        , cteSovFilter.asin\n" +
            "        , cteSovFilter.share\n" +
            "        , cteSovFilter.keyword_count_sum\n" +
            "        , cteSovFilter.asin_sku_count_sum\n" +
            "FROM\n" +
            "          CTE_SOV cteSovFilter\n" +
            "          LEFT JOIN\n" +
            "                    CTE_SearchTerm cteSearchTerm\n" +
            "                    ON\n" +
            "                              cteSovFilter.keyword       = search_term_x\n" +
            "                              AND cteSovFilter.\"country\" = cteSearchTerm.region\n" +
            "                              AND cteSovFilter.DATE      = cteSearchTerm.start_date\n" +
            "          %s\n" +  // asins
            ";";

    final static String ASIN_SHARE_QUERY = "WITH CTE_DEPT AS\n" +
            "     (\n" +
            "              SELECT\n" +
            "                       department\n" +
            "              FROM\n" +
            "                       vc.fact_search_terms_weekly\n" +
            "              WHERE\n" +
            "                       department LIKE 'Amazon.%%'\n" +
            "              GROUP BY\n" +
            "                       department\n" +
            "     )\n" +
            "   , CTE_FILTER AS\n" +
            "     (\n" +
            "              SELECT\n" +
            "                       countryTable.code \"country\"\n" +
            "                     , keywordTable.KEYWORD AS keyword_x\n" +
            "                     , CASE\n" +
            "                                WHEN countryTable.code = 'US'\n" +
            "                                         THEN '.Com'\n" +
            "                                WHEN countryTable.code = 'CA'\n" +
            "                                         THEN '.Ca'\n" +
            "                                WHEN countryTable.code = 'DE'\n" +
            "                                         THEN '.De'\n" +
            "                                WHEN countryTable.code = 'UK'\n" +
            "                                         THEN '.Co.uk'\n" +
            "                                WHEN countryTable.code = 'FR'\n" +
            "                                         THEN '.Fr'\n" +
            "                                WHEN countryTable.code = 'IT'\n" +
            "                                         THEN '.it'\n" +
            "                                WHEN countryTable.code = 'JP'\n" +
            "                                         THEN '.co.jp'\n" +
            "                                WHEN countryTable.code = 'ES'\n" +
            "                                         THEN '.Es'\n" +
            "                                WHEN countryTable.code = 'MX'\n" +
            "                                         THEN '.com.mx'\n" +
            "                                WHEN countryTable.code = 'NL'\n" +
            "                                         THEN '.Nl'\n" +
            "                                WHEN countryTable.code = 'IN'\n" +
            "                                         THEN '.in'\n" +
            "                                WHEN countryTable.code = 'AU'\n" +
            "                                         THEN '.com.au'\n" +
            "                                WHEN countryTable.code = 'AE'\n" +
            "                                         THEN '.ae'\n" +
            "                                WHEN countryTable.code = 'SE'\n" +
            "                                         THEN '.se'\n" +
            "                                WHEN countryTable.code = 'BR'\n" +
            "                                         THEN '.com.br'\n" +
            "                       END AS zonename\n" +
            "              FROM\n" +
            "                       ams.t_keyword keywordTable\n" +
            "                       JOIN\n" +
            "                                ams.t_business_unit businessUnitTable\n" +
            "                                ON\n" +
            "                                         keywordTable.business_unit_id = businessUnitTable.id\n" +
            "                                         AND businessUnitTable.is_deleted   = 'N'\n" +
            "                       JOIN\n" +
            "                                ams.t_client_country clientCountryTable\n" +
            "                                ON\n" +
            "                                         businessUnitTable.client_country_id = clientCountryTable.id\n" +
            "                                         AND clientCountryTable.is_deleted   = 'N'\n" +
            "                       JOIN\n" +
            "                                ams.t_client clientTable\n" +
            "                                ON\n" +
            "                                         clientCountryTable.client_id     = clientTable.id\n" +
            "                                         AND clientTable.is_deleted = 'N'\n" +
            "                       JOIN\n" +
            "                                ams.t_country countryTable\n" +
            "                                ON\n" +
            "                                         clientCountryTable.country_id     = countryTable.id\n" +
            "                                         AND countryTable.is_deleted = 'N'\n" +
            "              WHERE\n" +
            "                       businessUnitTable.id = :businessUnitId \n" + // business unit id
            "              GROUP BY\n" +
            "                       countryTable.code\n" +
            "                     , keyword_x\n" +
            "                     , zonename\n" +
            "     )\n" +
            "   , CTE_SOV AS\n" +
            "     (\n" +
            "                SELECT  \n" +
            "                           fwsov.basedate AS DATE\n" +
            "                         , fwsov.keyword  AS keyword\n" +
            "                         , placement\n" +
            "                         , cteFilter.\"country\"\n" +
            "                         , fwsov.asin\n" +
            "                         , sum(fwsov.keyword_count)          as keyword_count_sum\n" +
            "                         , sum(fwsov.asin_sku_count)         as asin_sku_count_sum\n" +
            "                         , ROUND(asin_sku_count_sum * 1.0 / keyword_count_sum, 2) as share\n" +
            "                FROM\n" +
            "                           fw.agg_sov_asin_daily fwsov\n" +
            "                           JOIN\n" +
            "                                      cte_filter cteFilter\n" +
            "                                      ON\n" +
            "                                                 cteFilter.keyword_x    = fwsov.keyword\n" +
            "                                                 AND cteFilter.zonename = fwsov.zonename\n" +
            "                WHERE\n" +
            "                           fwsov.period_aggregation = '%s'\n" +  // period aggregation
            "                           AND placement         IN (:placements)\n" +  // placement
            "                           AND fwsov.keyword IN (:keywords)\n" + //keywords
            "                           %s\n" +  // brands
            "                           AND fwsov.basedate >= :startDate\n" + //startdate
            "                           AND fwsov.basedate <= :endDate\n" + //enddate
            "                 GROUP BY\n" +
            "                           fwsov.keyword\n" +
            "                         , fwsov.basedate\n" +
            "                         , placement\n" +
            "                         , fwsov.asin\n" +
            "                         , cteFilter.\"country\"" +
            "     )\n" +
            "   , CTE_SearchTerm AS\n" +
            "     (\n" +
            "            SELECT\n" +
            "                   region\n" +
            "                 , search_term AS search_term_x\n" +
            "                 , start_date\n" +
            "                 , search_frequency_rank\n" +
            "            FROM\n" +
            "                   vc.fact_search_terms_weekly\n" +
            "            WHERE\n" +
            "                   \"interval\" = 'Weekly'\n" +
            "                   AND department IN\n" +
            "                   (\n" +
            "                          SELECT\n" +
            "                                 department\n" +
            "                          FROM\n" +
            "                                 cte_dept\n" +
            "                   )\n" +
            "                   AND start_date >= :startDate\n" + //start date
            "                   AND start_date <= :endDate\n" + // end date
            "     )\n" +
            "SELECT  TO_CHAR(cteSovFilter.DATE, 'yyyy-mm-dd') as dateKey\n" +
            "        , cteSovFilter.keyword\n" +
            "        , cteSovFilter.placement\n" +
            "        , cterSearchTermFilter.search_frequency_rank\n" +
            "        , cteSovFilter.asin\n" +
            "        , cteSovFilter.share\n" +
            "        , cteSovFilter.keyword_count_sum\n" +
            "        , cteSovFilter.asin_sku_count_sum\n" +
            "FROM\n" +
            "          CTE_SOV cteSovFilter\n" +
            "          LEFT JOIN\n" +
            "                    CTE_SearchTerm cterSearchTermFilter\n" +
            "                    ON\n" +
            "                              cteSovFilter.keyword       = search_term_x\n" +
            "                              AND cteSovFilter.\"country\" = cterSearchTermFilter.region\n" +
            "                              AND cteSovFilter.DATE      = cterSearchTermFilter.start_date\n" +
            "      %s "; //asins


    @Override
    public List<SovDataModel> getWeightedBrandSovDataModels(final SovReportFilter filter) {

        final var queryAndArgs = generateWeightedBrandSovSql(filter);
        final var results = redshiftTemplate.queryForList(queryAndArgs.getLeft(), queryAndArgs.getRight());

        final List<SovDataModel> sovDataModels = new ArrayList<>();

        results.forEach(row -> sovDataModels.add(SovDataModel.build(row)));

        return sovDataModels;
    }

    @Override
    public List<SovDataModel> getBrandSovDataModels(final SovReportFilter filter) {

        LOGGER.debug("getBrandSovDataModels({})", filter);

        filter.setPlacement(filter.getPlacement().stream()
                .filter(x -> !x.equals("Organic Rank")).collect(Collectors.toList()));

        final Pair<String, MapSqlParameterSource> queryWithParams = generateBrandSovQueryByFilter((SovReportFilter) filter.normalize());

        final String query = queryWithParams.getLeft();

        final MapSqlParameterSource params = queryWithParams.getRight();

        List<Map<String, Object>> rows = redshiftNamedParameterJdbcTemplate.queryForList(query, params);

        LOGGER.debug("getBrandSovDataModels redshiftTemplate.queryForList returning {}", rows.size());

        final List<SovDataModel> dataModels = new ArrayList<>();

        rows.forEach(row -> dataModels.add(SovDataModel.build(row)));

        LOGGER.debug("getBrandSovDataModels returning {} elements", dataModels.size());

        return dataModels;
    }

    @Override
    public List<SovDataModel> getAsinSovDataModels(final SovReportFilter filter) {

        LOGGER.debug("getAsinSovDataModels({})", filter);

        final Pair<String, MapSqlParameterSource> queryWithParams = generateAsinSovQueryByFilter((SovReportFilter) filter.normalize());

        final String query = queryWithParams.getLeft();

        final MapSqlParameterSource params = queryWithParams.getRight();

        List<Map<String, Object>> rows = redshiftNamedParameterJdbcTemplate.queryForList(query, params);

        LOGGER.debug("getAsinSovDataModels redshiftTemplate.queryForList returned {} rows", rows.size());

        final List<SovDataModel> dataModels = new ArrayList<>();

        rows.forEach(row -> dataModels.add(SovDataModel.build(row)));

        LOGGER.debug("getAsinSovDataModels returning {} elements", dataModels.size());

        return dataModels;
    }

    @Override
    public List<SovDataModel> getAsinSovDataModelsWithAsinShare(final SovReportFilter filter) {

        LOGGER.debug("getAsinSovDataModels({})", filter);

        final Pair<String, MapSqlParameterSource> queryWithParams = generateAsinSovQueryByFilterWithAsinShare((SovReportFilter) filter.normalize());

        final String query = queryWithParams.getLeft();

        final MapSqlParameterSource params = queryWithParams.getRight();

        List<Map<String, Object>> rows = redshiftNamedParameterJdbcTemplate.queryForList(query, params);

        LOGGER.debug("getAsinSovDataModels redshiftTemplate.queryForList returned {} rows", rows.size());

        final List<SovDataModel> dataModels = new ArrayList<>();

        rows.forEach(row -> dataModels.add(SovDataModel.build(row)));

        LOGGER.debug("getAsinSovDataModels returning {} elements", dataModels.size());

        return dataModels;
    }

    @Override
    public List<SfrDateRangeModel> getSfrDateRanges(final String region) {
        //restrict to 2 months of data for timely execution.
        final String query = GET_SFR_DATE_RANGES_QUERY.replace("{START_DATE}",
                LocalDate.now().withDayOfMonth(1).minusMonths(2L).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        return redshiftTemplate.queryForList(query, region).stream().map(SfrDateRangeModel::fromMap)
                .collect(Collectors.toList());
    }

    @Override
    public List<PlacementModel> getPlacements() {
        String query = generatePlacementsQuery();
        List<Map<String, Object>> rows = redshiftTemplate.queryForList(query);
        List<PlacementModel> dataModels = new ArrayList<>();

        rows.forEach(row -> dataModels.add(PlacementModel.build(row)));
        return dataModels;
    }

    @Override
    public List<UngroupedBrandsModel> getUngroupedBrands(UngroupedBrandsFilter filter) {
        Pair<String, MapSqlParameterSource> queryWithParams = generateUngroupedBrandsQuery(filter.getBusinessUnitId(),filter.getBrand());

        final String query = queryWithParams.getLeft();

        final MapSqlParameterSource params = queryWithParams.getRight();

        List<Map<String, Object>> rows = redshiftNamedParameterJdbcTemplate.queryForList(query, params);

        List<UngroupedBrandsModel> dataModels = new ArrayList<>();

        rows.forEach(row -> dataModels.add(UngroupedBrandsModel.build(row)));
        return dataModels;
    }


    public Pair<String, MapSqlParameterSource> generateAsinSovQueryByFilter(SovReportFilter filter) {

        LOGGER.debug("generateAsinSovQueryByFilter({})", filter);

        final String HOURLY_QUERY = "SELECT\n" +
                "        TO_CHAR(result.converted_ts, 'yyyy-MM-dd')              AS dateKey ,\n" +
                "        CAST(EXTRACT(HOUR FROM result.converted_ts) AS INTEGER) AS hour    ,\n" +
                "        result.time_zone                                                   ,\n" +
                "        result.keyword                                                     ,\n" +
                "        result.placement                                                   ,\n" +
                "        result.brandName                                                   ,\n" +
                "        result.asin                                               AS asin  ,\n" +
                "        %s title                                      ,\n" +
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
                "                        sov.%s                                                                                                         asin ,\n" +
                "                        sov.organic_rank rank\n" +
                "                FROM\n" +
                "                        %s sov\n" +
                "                INNER JOIN\n" +
                "                        masterdata.dim_sov_placement dsp\n" +
                "                ON\n" +
                "                        sov.placement = dsp.placement\n" +
                "%s" +
                "%s" +
                "%s" +
                "%s" +
                "                AND     LOWER(sov.zonename) = :platform\n" +
                "                AND     LOWER(dsp.placement_label) IN (:placements)\n" +
                "                AND     dsp.isactive             = TRUE\n" +
                "                AND     dsp.country              = :countryCode\n" +
                "                AND     dsp.retailer_platform_id = :retailerPlatformId\n" +
                "                AND     sov.keyword IN (:keywords)\n" +
                "%s" +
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
                "%s" +
                "WHERE\n" +
                "        result.converted_ts BETWEEN :hourlyStartDateTime AND     :hourlyEndDateTime \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5 ,\n" +
                "        6 ,\n" +
                "        7;" ;
        final String DAILY_QUERY = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.%s   asin                                                                                                                 ,\n" +
                "        %s    title                                                                                                 ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        %s sov\n" +
                "%s" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "%s" +
                "%s" +
                "%s" +
                "%s" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "%s" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";

        final String WEEKLY_QUERY = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.%s   asin                                                                                                                 ,\n" +
                "        %s    title                                                                                               ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        %s sov\n" +
                "%s" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "%s" +
                "%s" +
                "%s" +
                "%s" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "%s" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";
        final String MONTHLY_QUERY = "SELECT\n" +
                "        TO_CHAR(sov.basedate, 'yyyy-MM-dd')              AS dateKey                   ,\n" +
                "        sov.keyword                   ,\n" +
                "        dsp.placement_label                                                                                            placement ,\n" +
                "        CASE WHEN sov.brand_name IS NULL OR      TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName ,\n" +
                "        sov.%s   asin                                                                                                                 ,\n" +
                "        %s    title                                                                                          ,\n" +
                "        AVG(sov.organic_rank) rank\n" +
                "FROM\n" +
                "        %s sov\n" +
                "%s" +
                "INNER JOIN\n" +
                "        masterdata.dim_sov_placement dsp\n" +
                "ON\n" +
                "        sov.placement = dsp.placement\n" +
                "%s" +
                "%s" +
                "%s" +
                "%s" +
                "AND     LOWER(sov.zonename) = :platform \n" +
                "AND     LOWER(dsp.placement_label) IN (:placements) \n" +
                "AND     dsp.isactive             = TRUE\n" +
                "AND     dsp.country              = :countryCode  \n" +
                "AND     dsp.retailer_platform_id = :retailerPlatformId  \n" +
                "AND     sov.keyword IN (:keywords) \n" +
                "%s" +
                "AND     sov.basedate BETWEEN :startDate AND     :endDate   \n" +
                "GROUP BY\n" +
                "        1 ,\n" +
                "        2 ,\n" +
                "        3 ,\n" +
                "        4 ,\n" +
                "        5;";

        String startDate = LocalDate.parse(filter.getStartDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String endDate = LocalDate.parse(filter.getEndDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        String startDateTime = String.format("%s 00:00:00.000000", filter.getStartDate());
        String endDateTime = String.format("%s 23:59:59.000000", filter.getEndDate());

        String hourlyStartDateTime = String.format("%s 00:00:00", filter.getStartDate());
        String hourlyEndDateTime = String.format("%s 23:59:59", filter.getEndDate());

        DateTimeFormatter format = DateTimeFormatter.ofPattern(DATE_FORMAT);

        LocalDateTime localStartDateTime = LocalDateTime.parse(hourlyStartDateTime,format);
        LocalDateTime localEndDateTime = LocalDateTime.parse(hourlyEndDateTime, format);

        ZoneId countryZoneId = ZoneId.of(getTimeZone(filter.getBusinessUnitId()));

        ZonedDateTime UTCStartDateTime = localStartDateTime.atZone(countryZoneId);
        ZonedDateTime UTCEndDateTime = localEndDateTime.atZone(countryZoneId);

        ZonedDateTime zonedStartDateTime = UTCStartDateTime.withZoneSameInstant(ZoneOffset.UTC);
        ZonedDateTime zonedEndDateTime = UTCEndDateTime.withZoneSameInstant(ZoneOffset.UTC);

        String zonedStartDateTimeF = String.format("%s.000000", format.format(zonedStartDateTime));
        String zonedEndDateTimeF = String.format("%s.000000", format.format(zonedEndDateTime));

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        String brandFilter = StringUtils.EMPTY;
        if (filter.getBrands() != null && !filter.getBrands().isEmpty()) {
            brandFilter = "                AND sov.brand_name similar to :brands\n";
            parameters.addValue("brands", String.join("|",filter.getBrands()));
        }

        if (filter.getRetailerName() == null || filter.getRetailerName().isEmpty())
            filter.setRetailerName("");

        String asinColumn = filter.getRetailerName().equals("Walmart") ? "sku" : "asin";
        String asinJoin = filter.getRetailerName().equals("Walmart") ? ""
                : String.format("LEFT JOIN ams.t_asin ta ON ta.asin = %s.asin\n", filter.getFrequency().equals(1) ? "result" : "sov");

        String asinFilter = StringUtils.EMPTY;
        if (filter.getAsins() != null && !filter.getAsins().isEmpty()) {
            asinFilter = String.format("                AND     sov.%s", asinColumn) + " IN (:asins)\n";
            parameters.addValue("asins", new HashSet<String>(filter.getAsins()));
        }

        String titleColumn = filter.getRetailerName().equals("Walmart") ? "''" : "MAX(ta.asin_title)";

        String sovTable = filter.getRetailerName().equals("Walmart") ? "fw.agg_sov_walmart_sku_%s" : "fw.agg_sov_asin_daily";

        String periodClause = filter.getRetailerName().equals("Walmart") ? "" : "                AND     sov.period_aggregation = '%s'\n";
        String fulfillmentClause = filter.getRetailerName().equals("Walmart")
                ? String.format("                AND     %s\n",
                    filter.getFulFillmentType().equals("All")
                            ? "(sov.fulfillment_type is null or sov.fulfillment_type = '' or sov.fulfillment_type = 'all')"
                            : "sov.fulfillment_type = :fulFillmentType" )
                : "";
        String zipcodeClause = filter.getRetailerName().equals("Walmart")
                ? "                AND     sov.zip_code = :zipCode\n" : "";
        String query = null;

        switch (filter.getFrequency()) {
            //Case for Hourly frequency
            case 1:
                periodClause = !periodClause.equals("") ? String.format(periodClause, "Hourly") : "";
                sovTable = !sovTable.equals("fw.agg_sov_asin_daily") ? String.format(sovTable, "hourly") : sovTable;
                asinJoin = String.format(asinJoin, "result");

                query = String.format(HOURLY_QUERY, titleColumn, asinColumn, sovTable,
                        brandFilter, asinFilter, fulfillmentClause, zipcodeClause, periodClause, asinJoin);
                break;

            //Case for Daily frequency
            case 2:
                periodClause = !periodClause.equals("") ? String.format(periodClause, "Daily") : "";
                sovTable = !sovTable.equals("fw.agg_sov_asin_daily") ? String.format(sovTable, "daily") : sovTable;

                query = String.format(DAILY_QUERY, asinColumn, titleColumn, sovTable,
                        asinJoin, brandFilter, asinFilter, fulfillmentClause, zipcodeClause, periodClause);
                break;

            //Case for Weekly frequency
            case 3:
                periodClause =  !periodClause.equals("") ? String.format(periodClause, "Weekly") : "";
                sovTable = !sovTable.equals("fw.agg_sov_asin_daily") ? String.format(sovTable, "weekly") : sovTable;

                query = String.format(WEEKLY_QUERY, asinColumn, titleColumn, sovTable,
                        asinJoin, brandFilter, asinFilter, fulfillmentClause, zipcodeClause, periodClause);
                break;

            //Case for Monthly frequency
            case 4:
                periodClause = !periodClause.equals("") ? String.format(periodClause, "Monthly") : "";
                sovTable = !sovTable.equals("fw.agg_sov_asin_daily") ? String.format(sovTable, "monthly") : sovTable;

                query = String.format(MONTHLY_QUERY, asinColumn, titleColumn, sovTable,
                        asinJoin, brandFilter, asinFilter, fulfillmentClause, zipcodeClause, periodClause);
                break;
        }

        LOGGER.debug("generateAsinSovQueryByFilter returning [{}]", query);

        parameters.addValue("startDate", startDate);
        parameters.addValue("endDate", endDate);
        parameters.addValue("platform", filter.getRetailerName().equals("Walmart") ? "walmart" + filter.getPlatform() : filter.getPlatform());
        parameters.addValue("countryCode", filter.getCountryCode());
        parameters.addValue("retailerPlatformId", filter.getRetailerPlatformId());
        parameters.addValue("businessUnitId", filter.getBusinessUnitId());
        parameters.addValue("zipCode", filter.getZipCode());
        parameters.addValue("retailerPlatform", filter.getRetailerPlatform());
        parameters.addValue("placements", new HashSet<String>(filter.getPlacement()).stream().map(String::toLowerCase).collect(Collectors.toSet()));
        parameters.addValue("keywords", new HashSet<String>(filter.getKeywords()));
        parameters.addValue("hourlyStartDateTime", hourlyStartDateTime);
        parameters.addValue("hourlyEndDateTime", hourlyEndDateTime);
        parameters.addValue("fulFillmentType", filter.getFulFillmentType());

        return Pair.of(query,parameters);
    }


    public static  Pair<String, MapSqlParameterSource> generateAsinSovQueryByFilterWithAsinShare(SovReportFilter filter) {

        LOGGER.debug("generateAsinSovQueryByFilter({})", filter);

        String placements = filter.getPlacement().stream().map(x -> String.format("'%s'", x.replaceAll("'", "''"))).
                collect(Collectors.joining(","));

        String keywords = filter.getKeywords().stream().map(x -> String.format("'%s'", x)).
                collect(Collectors.joining(","));
        String brandFilter = filter.getBrands() != null && !filter.getBrands().isEmpty() ? String.format("AND lower(fwsov.brand_name) IN (%s)",
                filter.getBrands().stream().map(x -> String.format("'%s'", x.toLowerCase().replaceAll("'", "''"))).collect(Collectors.joining(","))) : StringUtils.EMPTY;
        String asinFilter = filter.getAsins() != null && !filter.getAsins().isEmpty() ? String.format("where cteSovFilter.asin IN (%s)",
                filter.getAsins().stream().map(x -> String.format("'%s'", x)).collect(Collectors.joining(","))) : StringUtils.EMPTY;

        String query = null;

        switch (filter.getFrequency()) {
            //Case for Hourly frequency
            case 1:
                query = String.format(ASIN_SHARE_HOURLY_QUERY, brandFilter, asinFilter);
                break;

            //Case for Daily frequency
            case 2:
                query = String.format(ASIN_SHARE_QUERY, "Daily", brandFilter, asinFilter);
                break;

            //Case for Weekly frequency
            case 3:
                query = String.format(ASIN_SHARE_QUERY, "Weekly", brandFilter, asinFilter);
                 break;

            //Case for Monthly frequency
            case 4:
                query = String.format(ASIN_SHARE_QUERY, "Monthly", brandFilter, asinFilter);
                break;
        }

        LOGGER.debug("generateAsinSovQueryByFilter returning [{}]", query);


        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("placements", new HashSet<String>(filter.getPlacement()));
        parameters.addValue("keywords", new HashSet<String>(filter.getKeywords()));
        parameters.addValue("brands", new HashSet<String>(filter.getBrands()));
        parameters.addValue("asins", new HashSet<String>(filter.getAsins()));
        parameters.addValue("businessUnitId", filter.getBusinessUnitId());
        parameters.addValue("startDate", filter.getStartDate());
        parameters.addValue("endDate", filter.getEndDate());

        return Pair.of(query,parameters);    }

    public Pair<String, MapSqlParameterSource> generateBrandSovQueryByFilter(SovReportFilter filter) {

        //String tableName = RETAILER_AMAZON.equalsIgnoreCase(filter.getRetailer()) ? "fw.agg_sov_daily" : "fw.agg_walmart_sov_daily";

        MapSqlParameterSource parameters = new MapSqlParameterSource();

        String tableName = StringUtils.EMPTY;

        String dateColumn = "basedate";
        //tableName = RETAILER_AMAZON.equalsIgnoreCase(filter.getRetaciler()) ? "fw.agg_sov_daily" : RETAILER_WALMART.equalsIgnoreCase(filter.getRetailer()) && PLATFORM_WALMART.equalsIgnoreCase(filter.getPlatform()) ?"fw.agg_walmart_sov_daily":"fw.agg_walmart_opd_sov_daily";

        if (RETAILER_AMAZON.equalsIgnoreCase(filter.getRetailer()))
        {
            tableName = SOV_LAYER;
        }
        else if( RETAILER_WALMART.equalsIgnoreCase(filter.getRetailer()))
        {
            if(filter.getFulFillmentType().equalsIgnoreCase(FULFILLMENT_TYPE_ALL)) {
                tableName = WALMART_ALL_SOV_LAYER;
                dateColumn = "base_date";
            }
            else {
                tableName = WALMART_SOV_LAYER;
                dateColumn = "base_date";
            }
        }
        else if(RETAILER_TARGET.equalsIgnoreCase(filter.getRetailer())) {
            tableName = TARGET_SOV_LAYER;
            if(PLATFORM_TARGET.equalsIgnoreCase(filter.getRetailerPlatform()))
            {
                filter.setPlatform(PLATFORM_TARGET);
            }
        }

        String zipCodeFilter = StringUtils.EMPTY;
        String fulFillmentTypeFilter = StringUtils.EMPTY;
        if(tableName.equalsIgnoreCase(WALMART_SOV_LAYER) || tableName.equalsIgnoreCase(WALMART_ALL_SOV_LAYER)) {
            zipCodeFilter = " AND sov.zip_code = :zipCode ";
            parameters.addValue("zipCode", filter.getZipCode());
        }
        if(tableName.equalsIgnoreCase(WALMART_SOV_LAYER)) {
            fulFillmentTypeFilter = " AND sov.fulfillment_type = :fulFillmentType ";
            parameters.addValue("fulFillmentType", filter.getFulFillmentType());
        }

        //We should not set platform here. it should already be passing correctly from front end
        if (RETAILER_WALMART.equalsIgnoreCase(filter.getRetailer())) {
            if(PLATFORM_WALMART.equalsIgnoreCase(filter.getRetailerPlatform()))
            {
                filter.setPlatform(PLATFORM_WALMART);
            }
        }


        final String HOURLY_QUERY = "SELECT TO_CHAR(result.converted_ts, 'yyyy-MM-dd') AS dateKey, CAST(EXTRACT(HOUR FROM result.converted_ts) AS INTEGER) as hour, result.time_zone, result.keyword, result.placement, result.brandName, SUM(result.sharePercentage) sharePercentage FROM ( SELECT TO_TIMESTAMP(TO_CHAR(dimDate.dateKey, 'yyyy-MM-dd') || ' ' || hour, 'yyyy-MM-dd HH:MI:SS') converted_ts, countryFilter.time_zone, sov.keyword, dsp.placement_label placement, CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName, sov.share sharePercentage FROM (SELECT DISTINCT year, month, dayofmonth, CAST(date AS DATE) dateKey , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date) dimDate INNER JOIN %s sov ON sov.%s = dimDate.date INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement AND sov.%s = dimDate.date AND LOWER(sov.zonename) = :platform AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Hourly'%s%s INNER JOIN (SELECT DISTINCT countryTable.time_zone FROM ams.t_business_unit businessUnitTable INNER JOIN ams.t_client_country clientCountryTable ON businessUnitTable.client_country_id = clientCountryTable.id INNER JOIN ams.t_country countryTable ON clientCountryTable.country_id = countryTable.id WHERE businessUnitTable.id = :businessUnitId) countryFilter ON 1 = 1 ) result where result.converted_ts BETWEEN :startDate AND :endDate GROUP BY 1, 2, 3, 4, 5, 6;";
        final String DAILY_QUERY = "SELECT TO_CHAR(dimDate.dateKey, 'yyyy-mm-dd') AS dateKey, sov.keyword, dsp.placement_label placement, CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName, sum(sov.share) sharePercentage FROM (SELECT DISTINCT year, month, dayofmonth, CAST(date AS DATE) dateKey , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date WHERE date_sk BETWEEN :startDate AND :endDate) dimDate INNER JOIN %s sov ON sov.%s = dimDate.date INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement AND sov.%s = dimDate.date AND LOWER(sov.zonename) = :platform AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Daily'%s%s GROUP BY 1, 2, 3, 4;";
        final String WEEKLY_QUERY = "SELECT TO_CHAR(dimDate.firstDayOfWeek, 'yyyy-mm-dd') AS dateKey, sov.keyword, dsp.placement_label placement, CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName, sum(sov.share) sharePercentage FROM (SELECT DISTINCT year, weekofyear, CAST(firstdayofweek AS DATE) AS firstDayOfWeek , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date WHERE date_sk BETWEEN :startDate AND :endDate) dimDate INNER JOIN %s sov ON sov.%s = dimDate.date INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement  AND sov.%s = dimDate.date AND LOWER(sov.zonename) = :platform AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Weekly'%s%s GROUP BY 1, 2, 3, 4;";
        final String MONTHLY_QUERY = "SELECT TO_CHAR(dimDate.firstdayofmonth, 'yyyy-mm-dd') AS dateKey, sov.keyword, dsp.placement_label placement, CASE WHEN sov.brand_name IS NULL OR TRIM(sov.brand_name) = '' THEN 'Other Brands' ELSE sov.brand_name END brandName, sum(sov.share) sharePercentage FROM (SELECT DISTINCT year, month, CAST(firstdayofmonth AS DATE) AS firstDayOfMonth , SUBSTRING(date, 1, 10) AS date FROM vc.dim_date WHERE date_sk BETWEEN :startDate AND :endDate) dimDate INNER JOIN %s sov ON sov.%s = dimDate.date INNER JOIN masterdata.dim_sov_placement dsp ON sov.placement = dsp.placement  AND sov.%s = dimDate.date AND LOWER(sov.zonename) = :platform AND LOWER(dsp.placement_label) IN (:placements) AND dsp.isactive = TRUE AND dsp.country = :countryCode AND dsp.retailer_platform_id = :retailerPlatformId AND sov.keyword IN (:keywords) AND sov.period_aggregation = 'Monthly'%s%s GROUP BY 1, 2, 3, 4;";

        String startDate = "", endDate = "";

        if(filter.getFrequency()==1) {
            startDate = LocalDate.parse(filter.getStartDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                    format(DateTimeFormatter.ofPattern("yyyy-MM-dd 00:00:00"));
            endDate = LocalDate.parse(filter.getEndDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                    format(DateTimeFormatter.ofPattern("yyyy-MM-dd 23:59:59"));
        }
        else{
            startDate = LocalDate.parse(filter.getStartDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                    format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            endDate = LocalDate.parse(filter.getEndDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                    format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        }

        String query = null;

        switch (filter.getFrequency()) {
            //Case for Hourly frequency
            case 1:
                query = String.format(HOURLY_QUERY, tableName, dateColumn, dateColumn, zipCodeFilter, fulFillmentTypeFilter);
                break;

            //Case for Daily frequency
            case 2:
                query = String.format(DAILY_QUERY, tableName, dateColumn, dateColumn, zipCodeFilter, fulFillmentTypeFilter);
                break;

            //Case for Weekly frequency
            case 3:
                query = String.format(WEEKLY_QUERY, tableName, dateColumn, dateColumn, zipCodeFilter, fulFillmentTypeFilter);
                break;

            //Case for Monthly frequency
            case 4:
                query = String.format(MONTHLY_QUERY, tableName, dateColumn, dateColumn, zipCodeFilter, fulFillmentTypeFilter);
                break;
        }

        parameters.addValue("startDate", startDate);
        parameters.addValue("endDate", endDate);
        parameters.addValue("platform", filter.getPlatform());
        parameters.addValue("countryCode", filter.getCountryCode());
        parameters.addValue("retailerPlatformId", filter.getRetailerPlatformId());
        parameters.addValue("businessUnitId", filter.getBusinessUnitId());
        parameters.addValue("retailerPlatform", filter.getRetailerPlatform());
        parameters.addValue("placements", new HashSet<String>(filter.getPlacement()).stream().map(String::toLowerCase).collect(Collectors.toSet()));
        parameters.addValue("keywords", new HashSet<String>(filter.getKeywords()));

        return Pair.of(query,parameters);
    }

    public Pair<String, Object[]> generateWeightedBrandSovSql(final SovReportFilter filter) {

        final String keywordsSql = String.join(",", Collections.nCopies(filter.getKeywords().size(), "?"));
        final String placementsSql = String.join(",", Collections.nCopies(filter.getPlacement().size(), "?"));

        String query;

        switch (filter.getFrequency()) {
            case 2:
                query = WEIGHTED_BRAND_SOV_DAILY_SQL.replace("<KEYWORDS>", keywordsSql)
                        .replace("<PLACEMENTS>", placementsSql);
                break;
            case 3:
                query = WEIGHTED_BRAND_SOV_WEEKLY_SQL.replace("<KEYWORDS>", keywordsSql)
                        .replace("<PLACEMENTS>", placementsSql);
                break;
            case 4:
                query = WEIGHTED_BRAND_SOV_MONTHLY_SQL.replace("<KEYWORDS>", keywordsSql)
                        .replace("<PLACEMENTS>", placementsSql);
                break;
            default:
                throw new IllegalArgumentException();
        }

        final long startDate = Long.parseLong(LocalDate.parse(filter.getStartDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                format(DateTimeFormatter.ofPattern("yyyyMMdd")));

        final long endDate = Long.parseLong(LocalDate.parse(filter.getEndDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")).
                format(DateTimeFormatter.ofPattern("yyyyMMdd")));

        final List<Object> args = new ArrayList<>();
        args.add(startDate);
        args.add(endDate);
        args.addAll(filter.getKeywords());
        args.addAll(filter.getPlacement());
        args.add(filter.getPlatform().replace("amazon", StringUtils.EMPTY).toLowerCase());
        args.add(filter.getCountryCode());
        args.add(filter.getRetailerPlatformId());

        return Pair.of(query, args.toArray());
    }

    private static final String WEIGHTED_BRAND_SOV_DAILY_SQL =
            "SELECT TO_CHAR(B.dateKey, 'yyyy-MM-dd')                                                                    dateKey,\n" +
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
                    "         JOIN fw.search_rate_curve_lookup D ON B.datekey >= D.start_date AND B.datekey <= D.end_date " +
                    "           AND D.aggregation_interval = A.period_aggregation\n" +
                    "         JOIN masterdata.dim_sov_placement E ON E.country = D.country AND E.placement = A.placement\n" +
                    "         LEFT JOIN vc.fact_search_terms_weekly C\n" +
                    "              ON C.start_date = B.firstdayofweek AND C.search_term = A.keyword AND C.interval = 'Weekly' " +
                    "               AND C.region = E.country AND C.department LIKE 'Amazon.%' AND C.latest_data = 1\n" +
                    "WHERE A.period_aggregation = 'Daily'\n" +
                    "  AND A.keyword IN (<KEYWORDS>)\n" +
                    "  AND E.placement_label IN (<PLACEMENTS>)\n" +
                    "  AND LOWER(A.zonename) = ?\n" +
                    "  AND E.country = ?\n" +
                    "  AND E.retailer_platform_id = ?\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";

    private static final String WEIGHTED_BRAND_SOV_MONTHLY_SQL =
            "SELECT TO_CHAR(B.dateKey, 'yyyy-MM-dd') dateKey,\n" +
                    "       A.keyword,\n" +
                    "       E.placement_label placement,\n" +
                    "       CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                    "       A.share sharePercentage,\n" +
                    "       C.search_frequency_rank                                                                             sfr,\n" +
                    "       POWER(C.search_frequency_rank, D.exponent)                                                          search_index,\n" +
                    "       D.exponent\n" +
                    "FROM fw.agg_sov_daily A\n" +
                    "         JOIN (SELECT month, year, firstdayofmonth::DATE datekey\n" +
                    "               FROM vc.dim_date\n" +
                    "               WHERE date_sk BETWEEN ? AND ?\n" +
                    "               GROUP BY 1, 2, 3) B\n" +
                    "              ON A.month = B.month AND A.year = B.year\n" +
                    "         JOIN fw.search_rate_curve_lookup D ON B.datekey >= D.start_date AND B.datekey <= D.end_date AND " +
                    "           D.aggregation_interval = A.period_aggregation\n" +
                    "         JOIN masterdata.dim_sov_placement E ON E.country = D.country AND E.placement = A.placement\n" +
                    "         LEFT JOIN vc.fact_search_terms_weekly C\n" +
                    "              ON C.start_date = B.datekey AND C.search_term = A.keyword AND C.interval = A.period_aggregation AND\n" +
                    "               C.region = E.country AND C.department LIKE 'Amazon.%' AND C.latest_data = 1\n" +
                    "WHERE A.period_aggregation = 'Monthly'\n" +
                    "  AND A.keyword IN (<KEYWORDS>)\n" +
                    "  AND E.placement_label IN (<PLACEMENTS>)\n" +
                    "  AND LOWER(A.zonename) = ?\n" +
                    "  AND E.country = ?\n" +
                    "  AND E.retailer_platform_id = ?\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";

    private static final String WEIGHTED_BRAND_SOV_WEEKLY_SQL =
            "SELECT TO_CHAR(B.dateKey, 'yyyy-MM-dd')                                                                    dateKey,\n" +
                    "       A.keyword,\n" +
                    "       E.placement_label placement,\n" +
                    "       CASE WHEN A.brand_name IS NULL OR TRIM(A.brand_name) = '' THEN 'Other Brands' ELSE A.brand_name END brandName,\n" +
                    "       A.share                                                                                             sharePercentage,\n" +
                    "       C.search_frequency_rank                                                                             sfr,\n" +
                    "       POWER(C.search_frequency_rank, D.exponent)                                                          search_index,\n" +
                    "       D.exponent\n" +
                    "FROM fw.agg_sov_daily A\n" +
                    "         JOIN (SELECT weekofyear, year, firstdayofweek::DATE datekey\n" +
                    "               FROM vc.dim_date\n" +
                    "               WHERE date_sk BETWEEN ? AND ?\n" +
                    "               GROUP BY 1, 2, 3) B\n" +
                    "              ON A.week = B.weekofyear AND A.year = B.year\n" +
                    "         JOIN fw.search_rate_curve_lookup D ON B.datekey >= D.start_date AND B.datekey <= D.end_date AND " +
                    "           D.aggregation_interval = A.period_aggregation\n" +
                    "         JOIN masterdata.dim_sov_placement E ON E.country = D.country AND E.placement = A.placement\n" +
                    "         LEFT JOIN vc.fact_search_terms_weekly C\n" +
                    "              ON C.start_date = B.datekey AND C.search_term = A.keyword AND C.interval = A.period_aggregation AND\n" +
                    "               C.region = E.country AND C.department LIKE 'Amazon.%' AND C.latest_data = 1\n" +
                    "WHERE A.period_aggregation = 'Weekly'\n" +
                    "  AND A.keyword IN (<KEYWORDS>)\n" +
                    "  AND E.placement_label IN (<PLACEMENTS>)\n" +
                    "  AND LOWER(A.zonename) = ?\n" +
                    "  AND E.country = ?\n" +
                    "  AND E.retailer_platform_id = ?\n" +
                    "  AND E.isactive = TRUE\n" +
                    "  AND E.is_visible = TRUE\n" +
                    "  AND E.is_asin_sov = FALSE;";

    private static final String GET_SFR_DATE_RANGES_QUERY =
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
                    "         WHERE start_date >= '{START_DATE}'\n" +
                    "           AND region = ?\n" +
                    "           AND department LIKE 'Amazon.%'\n" +
                    "           AND latest_data = 1\n" +
                    "     ) A\n" +
                    "WHERE A.row_num = 1;";

    public String generatePlacementsQuery(){
        String query = "select retailer_platform_id,country, placement_label, is_asin_sov\n" +
                "from masterdata.dim_sov_placement\n" +
                "where isactive = 1 and is_visible = 1" +
                "group by placement_label, retailer_platform_id,country, is_asin_sov;";
        return query;
    }

    public Pair<String, MapSqlParameterSource> generateUngroupedBrandsQuery(Long businessUnitId, String brand){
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
                "group by country, DSBC.id, DSBC.brand;"
                ;

        StringBuilder brands = new StringBuilder().append("%").append(brand).append("%");

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("businessUnitId", businessUnitId);
        parameters.addValue("brands", brands.toString());

        return Pair.of(query,parameters);
    }

    public String getTimeZone(int buId) {
        String query = "SELECT DISTINCT countryTable.time_zone FROM ams.t_business_unit businessUnitTable INNER JOIN ams.t_client_country clientCountryTable ON businessUnitTable.client_country_id = clientCountryTable.id INNER JOIN ams.t_country countryTable ON clientCountryTable.country_id = countryTable.id WHERE businessUnitTable.id = " + buId;
        return redshiftTemplate.queryForObject(query,String.class);

    }

    private String constructQueryString(String query, MapSqlParameterSource parameters) {
        for (String paramName : parameters.getValues().keySet()) {
            Object paramValue = parameters.getValue(paramName);
            String replacement;

            if (paramValue instanceof HashSet) {
                // Convert the HashSet to a comma-separated string
                HashSet<String> set = (HashSet<String>) paramValue;
                replacement = set.stream()
                        .map(s -> "'" + s + "'")  // Quote each string
                        .collect(Collectors.joining(", "));
            } else if (paramValue instanceof String) {
                // Quote the string
                replacement = "'" + paramValue + "'";
            } else {
                // For other types, call toString
                replacement = paramValue.toString();
            }

            // Replace the placeholder with the actual value
            query = query.replace(":" + paramName, replacement);
        }
        return query;
    }

}