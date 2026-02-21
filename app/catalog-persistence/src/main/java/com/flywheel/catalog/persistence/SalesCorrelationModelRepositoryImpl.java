package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelValueModel;
import com.flywheel.catalog.api.repository.SalesCorrelationModelRepository;
import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.datatype.ClientAccountType;
import com.flywheel.commons.filter.SalesCorrelationModelFilter;
import com.flywheel.commons.filter.TypeValueFilter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Connor McCarthy
 */

@Repository
public class SalesCorrelationModelRepositoryImpl implements SalesCorrelationModelRepository {
    private final String DEFAULT_OBSOLETE_ASIN_SEGMENT = "DEFAULT OBSOLETE ASIN SEGMENT";

    @Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftJdbcTemplate;

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;


    @Override
    public List<SalesCorrelationModelValueModel> getSalesMetrics(SalesCorrelationModelFilter filter, String tempTableName) {
        Pair<String, Object[]> queryParamsPair = getSalesQuery(filter, tempTableName);

        return redshiftJdbcTemplate.queryForList(queryParamsPair.getLeft(), queryParamsPair.getRight())
                .stream().map(SalesCorrelationModelValueModel::build)
                .collect(Collectors.toList());
    }

    @Override
    public Double getErrorRate(SalesCorrelationModelFilter filter){
        String query= "select clientaccount_bk, ROUND(avg(error_percentage),2) AS error_pct\n" +
                "from fw.agg_sales_correlation\n" +
                "where filter_type = 'Clientaccount' \n" +
                "group by clientaccount_bk having " +
                "clientaccount_bk = :clientAccountId";

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("clientAccountId", filter.getClientAccountIds().get(0));

        Map result =  namedParameterJdbcTemplate.queryForList(query, params).get(0);

               return  ((BigDecimal) result.getOrDefault("error_pct", null)).doubleValue();

    }

    @Override
    public List<SalesCorrelationModelValueModel> getSalesByClientAccount(SalesCorrelationModelFilter filter, String tempTableName) {
        String query = "select SCMData.clientaccount_bk as                         ClientAccountId, " +
                "       sum(shippedRev.shippedRevenue * exchange_rate) Shippedrevenue  " +
                " from " + tempTableName + " SCMData " +
                "         left join vc.fact_arap_api_salesdiagnostic_shippedrevenue_monthly shippedRev " +
                "                   on shippedRev.link_clientaccount_asin_sk = SCMData.link_clientaccount_asin_sk " +
                "                       and shippedRev.distributorview = :distributorView " +
                "                       and shippedRev.iscurrent = true " +
                "                       and shippedRev.date_sk between :startDate and :endDate " +
                "group by SCMData.clientaccount_bk;";

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("startDate", filter.getStartDate().replace("-", ""));
        params.addValue("endDate", filter.getEndDate().replace("-", ""));
        params.addValue("distributorView", filter.getDistributorView());

        return namedParameterJdbcTemplate.query(query, params, new BeanPropertyRowMapper<>(SalesCorrelationModelValueModel.class));
    }

    @Override
    public List<SalesCorrelationModelValueModel> getGlanceViewMetrics(SalesCorrelationModelFilter filter, String tempTableName) {
        String query = " SELECT mm.date_sk  as date, sum(mm.glanceViews) glanceViews, 'Current' as Period " +
                " FROM " + tempTableName + " SCMData " +
                "         JOIN vc.fact_arap_api_trafficdiagnostic_monthly mm " +
                "              ON mm.link_clientaccount_asin_sk = SCMData.link_clientaccount_asin_sk " +
               // "         join vc.dim_date date on date.date_sk = mm.date_sk " +
                " WHERE mm.date_sk BETWEEN :startDate AND :endDate " +
                "  and mm.iscurrent = True" +
                " GROUP BY mm.date_sk" +
                " UNION ALL " +
                " SELECT mm.date_sk as date, sum(mm.glanceViews) glanceViews, 'Previous' as Period " +
                " FROM " + tempTableName + " SCMData " +
                "         JOIN vc.fact_arap_api_trafficdiagnostic_monthly mm " +
                "              ON mm.link_clientaccount_asin_sk = SCMData.link_clientaccount_asin_sk " +
                //"         join vc.dim_date date on date.date_sk = mm.date_sk " +
                " WHERE mm.date_sk BETWEEN :previousStartDate AND :previousEndDate " +
                " and mm.iscurrent = True " +
                " GROUP BY mm.date_sk ";

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("startDate", filter.getStartDate().replace("-", ""));
        params.addValue("endDate", filter.getEndDate().replace("-", ""));
        params.addValue("previousStartDate", filter.getPreviousPeriodStartDate().replace("-", ""));
        params.addValue("previousEndDate", filter.getPreviousPeriodEndDate().replace("-", ""));

        return namedParameterJdbcTemplate.query(query, params,
                new BeanPropertyRowMapper<>(SalesCorrelationModelValueModel.class));
    }

    @Override
    public List<SalesCorrelationModelValueModel> getSponsoredProductSpendMetrics(SalesCorrelationModelFilter filter, String aggBUIds, String tempTableName) {

        String query = "SELECT date.date,\n" +
                "       SUM(pm.spend * exchange_rate) spend,\n" +
                "       'Current' AS                  Period\n" +
                "FROM (\n" +
                "         SELECT DISTINCT tmp.asin_bk,\n" +
                "                         tmp.clientid,\n" +
                "                         tmp.countryid,\n" +
                "                         tmp.exchange_rate\n" +
                "         FROM "+tempTableName+" tmp) tmp\n" +
                "         JOIN\n" +
                "     ams.productads_mtly pm\n" +
                "     ON\n" +
                "             pm.asin = tmp.asin_bk\n" +
                "             AND pm.clientid = tmp.clientid\n" +
                "             AND pm.countryid = tmp.countryid\n" +
                "         JOIN\n" +
                "     vc.dim_date date\n" +
                "     ON\n" +
                "         CAST(date.date AS DATE) = pm.formatted_date\n" +
                "WHERE pm.datekey BETWEEN :startDate and :endDate\n" +
                "GROUP BY date;";

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("startDate", filter.getStartDate().replace("-", ""));
        params.addValue("endDate", filter.getEndDate().replace("-", ""));

        return namedParameterJdbcTemplate.query(query, params,
                new BeanPropertyRowMapper<>(SalesCorrelationModelValueModel.class));
    }

    @Override
    public List<SalesCorrelationModelValueModel> getSalesCorrelationModelProducts(String tempTableName, String startDate, String endDate, String currencyCode, List<Long> clientAccountIds) {
        String query = "SELECT\n" +
                "          result.asin\n" +
                "        , tA.product_image AS productImage\n" +
                "        , pd.profitability\n" +
                "        , priority.segmentation_value    AS PriorityAsin\n" +
                "        , result.features                   AS MostImpactedBy\n" +
                "        , Sum(ads.spend * exchange_rate) AS Spend\n" +
                "        , tA.asin_title                  AS productTitle\n" +
                "FROM " + tempTableName + " SCMData\n" +
                "JOIN        (\n" +
                "                             select\n" +
                "                                      asin\n" +
                "                                    , LISTAGG(features, ',') as features\n" +
                "                             from\n" +
                "                                      (\n" +
                "                                                   SELECT\n" +
                "                                                                filter_value AS Asin\n" +
                "                                                              , normalized_score\n" +
                "                                                              , features\n" +
                "                                                              , Row_number() OVER ( partition BY filter_value ORDER BY\n" +
                "                                                                                   normalized_score DESC) AS rn\n" +
                "                                                   FROM\n" +
                "                                                                fw.agg_sales_correlation\n" +
                "                                                   WHERE\n" +
                "                                                                filter_type = 'asin'\n" +
                "                                                                and clientaccount_bk in (:clientAccountIds)\n" +
                 "                                                   group by\n" +
                "                                                                filter_value\n" +
                "                                                              , normalized_score\n" +
                "                                                              , features\n" +
                "                                      )\n" +
                "                             where\n" +
                "                                      rn in (1, 2, 3)\n" +
                "                             group by\n" +
                "                                      asin\n" +
                "                    )\n" +
                "                    result\n" +
                "                    ON\n" +
                "                              result.asin = SCMData.asin_bk\n" +
                "          LEFT JOIN\n" +
                "                    ams.productads_mtly ads\n" +
                "                    ON\n" +
                "                              ads.asin = SCMData.asin_bk\n" +
                "                              and ads.datekey between :startDate and :endDate\n" +
                "          LEFT JOIN\n" +
                "                    ams.vw_asin_segmentation priority\n" +
                "                    ON\n" +
                "                              priority.asin                   = result.asin\n" +
                "                              AND priority.segmentation_label = 'Priority ASIN'\n" +
                "          LEFT JOIN\n" +
                "                    ams.t_product_details pd\n" +
                "                    ON\n" +
                "                              pd.asin_id = SCMData.asin_id\n" +
                "          LEFT JOIN\n" +
                "                    ams.t_asin tA\n" +
                "                    ON\n" +
                "                              tA.id = SCMData.asin_id\n" +
                "GROUP BY\n" +
                "          result.asin\n" +
                "        , tA.product_image\n" +
                "        , pd.profitability\n" +
                "        , priority.segmentation_value\n" +
                "        , result.features\n" +
                "        , tA.asin_title\n" +
                "        , tA.product_image\n" +
                ";";

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("startDate", startDate.replace("-", ""));
        params.addValue("endDate", endDate.replace("-", ""));
        params.addValue("currencyCode", currencyCode);
        params.addValue("clientAccountIds", clientAccountIds);


        return namedParameterJdbcTemplate.query(query, params,
                new BeanPropertyRowMapper<>(SalesCorrelationModelValueModel.class));
    }

    public String getSalesCorrelationModelProductsQuery(String tempTableName, String startDate, String endDate, String currencyCode) {
        String query = "SELECT scm.filter_value               AS asin,\n" +
                "       tA.product_image             AS productImage,\n" +
                "       pd.profitability,\n" +
                "       priority.segmentation_value    AS PriorityAsin,\n" +
                "       sub.features                   AS MostImpactedBy,\n" +
                "       Sum(ads.spend * exchange_rate) AS Spend,\n" +
                "       tA.asin_title AS productTitle " +
                "FROM   "+tempTableName+" SCMData\n" +
                "           JOIN fw.agg_sales_correlation scm\n" +
                "                ON SCMData.asin_bk = scm.filter_value\n" +
                "                    AND filter_type = 'asin'\n" +
                "           JOIN\n" +
                "\n" +
                "       (select asin,LISTAGG(features, ',') as features from (SELECT filter_value AS Asin,\n" +
                "                               normalized_score, \n" +
                "                               features, \n" +
                "                               Row_number() \n" +
                "                               OVER ( \n" +
                "                                   partition BY filter_value \n" +
                "                                   ORDER BY normalized_score DESC) AS rn \n" +
                "                        FROM   fw.agg_sales_correlation \n" +
                "                        WHERE  filter_type = 'asin') where rn in (1,2,3) group by asin) sub\n" +
                "       ON sub.asin = scm.filter_value\n" +
                "           LEFT JOIN ams.productads_mtly ads\n" +
                "                     ON ads.asin = SCMData.asin_bk\n" +
                "                and ads.datekey between %s and %s " +
                "           LEFT JOIN ams.vw_asin_segmentation priority\n" +
                "                     ON priority.asin = scm.filter_value\n" +
                "                         AND priority.segmentation_label = 'Priority ASIN'\n" +
                "           LEFT JOIN ams.t_product_details pd\n" +
                "                     ON pd.asin_id = SCMData.asin_id\n" +
                "           LEFT JOIN ams.t_asin tA\n" +
                "                     ON tA.id = SCMData.asin_id\n" +
                "GROUP  BY scm.filter_value,\n" +
                "          tA.product_image,\n" +
                "          pd.profitability,\n" +
                "          priority.segmentation_value,\n" +
                "          sub.features,tA.asin_title, tA.product_image;";

        return String.format(query, startDate.replace("-", ""), endDate.replace("-", ""));
    }

    @Override
    public String generateTempTable(SalesCorrelationModelFilter filter, String aggBUIds) {
        String tempTableName = String.format("#tempSalesCorrelationModel_%s", UUID.randomUUID().toString().replace("-", StringUtils.EMPTY));

        String tempTableQuery = getTempTableQuery(filter, tempTableName);

        redshiftJdbcTemplate.execute(tempTableQuery);

        return tempTableName;
    }

    @Override
    public void dropTempTable(String tableName) {
        redshiftJdbcTemplate.execute("DROP TABLE IF EXISTS " + tableName + ";");
    }

    @Override
    public List<SalesCorrelationModelValueModel> getSalesCorrelationModelEvents(SalesCorrelationModelFilter filter, String table, String aggBuIds) {
        String query = "select ca.clientaccount_bk clientAccountId,   " +
                "       scm.features  mostImpactedBy,   " +
                "       sme.event_name eventName, sme.event_description eventDescription," +
                "       sum(normalized_score) score   " +
                "from fw.agg_sales_correlation scm   " +
                " right join fw.scm_model_events sme on sme.features = scm.features" +
                "         join vc.dim_clientaccount ca on ca.clientaccount_bk = scm.clientaccount_bk   " +
                "         join vc.link_businessunit_clientaccount lca on lca.clientaccount_sk = ca.clientaccount_sk   " +
                "         join vc.dim_businessunit bu on bu.businessunit_sk = lca.businessunit_sk   " +
                "where bu.businessunit_bk in (:businessunitIds)   " +
                (filter.getClientAccountIds() != null ? " and ca.clientaccount_bk in (:clientAccountIds) " : "") +
                "  and scm.filter_type = 'Clientaccount'   " +
                "group by ca.clientaccount_bk, scm.features, sme.event_name, sme.event_description ";

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("businessunitIds", new HashSet<String>(Arrays.asList(aggBuIds.split(","))));


        if (filter.getClientAccountIds() != null)
            params.addValue("clientAccountIds", new HashSet<Long>(filter.getClientAccountIds()));

        return namedParameterJdbcTemplate.query(query, params,
                new BeanPropertyRowMapper<>(SalesCorrelationModelValueModel.class));
    }

    public String getTempTableQuery(SalesCorrelationModelFilter filter, String tempTableName)
    {

        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinTypeId() != null ? requiresSegmentationFilters &&
                filter.getSegmentationFilters().stream().anyMatch(x ->
                        x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())) ? Boolean.FALSE : Boolean.TRUE : Boolean.FALSE;
        boolean requiresClientAccountFilter = filter.getClientAccountIds() != null;

        String obsoleteAsinOmissionSql = " AND dim.fwcustomasinmetadata7 IS NULL";

        String profitabilityJoin = filter.getRequiresProfitability() ? " JOIN ams.T_PRODUCT_DETAILS AS TPD ON dim.asin_id = TPD.ASIN_ID" : StringUtils.EMPTY;

        String profitabilityFilter = filter.getRequiresProfitability() ? String.format(" AND LOWER(TPD.profitability) IN (%s) ",StringUtils.join(filter.getProfitability().stream().map(x -> String.format("'%s'", x.toLowerCase())).collect(Collectors.toList()), ",")) : StringUtils.EMPTY;

        String tempTableQuery = "DROP TABLE IF EXISTS " + tempTableName + "; CREATE TABLE " + tempTableName + " ( businessunit_bk INTEGER ENCODE DELTA, link_clientaccount_asin_sk CHAR(32) ENCODE ZSTD, clientaccount_bk INTEGER ENCODE DELTA, asin_bk CHAR(32) ENCODE ZSTD, asin_id BIGINT ENCODE DELTA, countryplatform VARCHAR(150) ENCODE ZSTD, brand VARCHAR(450) ENCODE ZSTD, category VARCHAR(450) ENCODE ZSTD, exchange_rate NUMERIC(10,5) ENCODE az64, clientid INTEGER ENCODE DELTA, countryid INTEGER ENCODE DELTA ) DISTSTYLE ALL INTERLEAVED SORTKEY (link_clientaccount_asin_sk, asin_bk); INSERT INTO " + tempTableName + " SELECT bu.businessunit_bk, lca.link_clientaccount_asin_sk, ca.clientaccount_bk, asn.asin_bk, dim.asin_id, dimCountry.countryplatform, asb.segmentation_value AS Brand, asmc.segmentation_value AS Category, exchange_rate, client.id, cc.country_id FROM fw.populate_asin_segmentation_daily dim JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin%s JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk AND asn.asin_sk = lca.asin_sk %s JOIN vc.dim_country AS dimCountry ON dimCountry.country_sk = bu.country_sk AND ca.country_sk = dimCountry.country_sk  join vc.dim_country country on country.countryPlatform = dimCountry.countryplatform JOIN vc.dim_client AS dimClient ON bu.client_sk = dimClient.client_sk AND dimClient.isactive = TRUE AND ca.client_sk = bu.client_sk AND ca.country_sk = bu.country_sk JOIN ams.t_client AS client ON dimClient.client_bk = client.id AND client.is_active = 'Y' AND client.is_deleted = 'N' JOIN ams.t_client_account AS tca ON tca.id = ca.clientaccount_bk AND ca.isactive = true JOIN ams.t_client_country AS cc ON cc.id = tca.client_country_id AND cc.is_deleted = 'N' join (SELECT base_currency CURRENCY, MAX(day) MAX_DATE  FROM fw.currency_exchange_rates GROUP BY base_currency) MAX_DATE_EXCHANGE ON MAX_DATE_EXCHANGE.CURRENCY = COUNTRY.currency_code join fw.currency_exchange_rates EXCHANGE on EXCHANGE.base_currency = COUNTRY.currency_code and EXCHANGE.day = MAX_DATE_EXCHANGE.MAX_DATE and EXCHANGE.target_currency = '%s'  left join ams.vw_asin_segmentation asb on asb.asinid = dim.asin_id and asb.segmentation_label = 'Brand' left join ams.vw_asin_segmentation asmc on asmc.asinid = dim.asin_id and asmc.segmentation_label = 'Category' WHERE asn.isactive = TRUE AND ca.isactive = TRUE AND bu.isactive = TRUE AND lca.isactive = TRUE AND bu.businessunit_bk = %d%s%s%s%s; ANALYZE " + tempTableName + ";";

        if(requiresSegmentationFilters && filter.getObsoleteAsinTypeId() != null) {

            filter.setSegmentationFilters(filter.getSegmentationFilters().stream().
                    filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())).collect(Collectors.toList()));

            requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        }

        tempTableQuery = String.format(tempTableQuery,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId(), filter.getSegmentationFilters()) : StringUtils.EMPTY,
                filter.getCurrencyCode(), filter.getBusinessUnitId(),
                requiresAsinFilter ? String.format(" AND dim.asin_id IN (%s)", filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","))) : StringUtils.EMPTY,
                requiresClientAccountFilter ? String.format(" AND ca.clientaccount_bk IN (%s)", StringUtils.join(filter.getClientAccountIds(), ",")) : StringUtils.EMPTY,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY,
                profitabilityFilter);

        return tempTableQuery;
    }
    private Pair<String, Object[]> getSalesQuery(SalesCorrelationModelFilter filter, String tempTableName) {
        final String ARAP_QUERY_MONTHLY = "SELECT cogs.date_sk as date, " +
                " SCMData.asin_bk                           as Asin, " +
                "       'Current'                      as Period, " +
                "       sum(shippedRev.shippedRevenue * exchange_rate) as Sales, " +
                "       sum(oreredRev.orderedrevenue * exchange_rate) as orderedrevenue, " +
                "       Sum(shippedRev.shippedUnits)   as RevenueShippedUnits, " +
                "       sum(cogs.shippedUnits)         as ShippedUnits, " +
                "       Sum(oreredRev.orderedunits)   as OrderedUnits, " +
                "       brand, " +
                "       category " +
                "from " + tempTableName + " SCMData " +
                "         join vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly cogs " +
                "              on cogs.iscurrent = true and cogs.link_clientaccount_asin_sk = SCMData.link_clientaccount_asin_sk" +
                //  "         JOIN vc.dim_date AS dimDate ON cogs.date_sk = dimDate.date_sk " +
                "         left join vc.fact_arap_api_salesdiagnostic_shippedrevenue_monthly shippedRev " +
                "                   on shippedRev.date_sk = cogs.date_sk and shippedRev.iscurrent = true and shippedRev.link_clientaccount_asin_sk = cogs.link_clientaccount_asin_sk and " +
                "                      shippedRev.sellingprogramname = cogs.sellingprogramname and " +
                "                      shippedRev.distributorview = cogs.distributorview " +
                "         LEFT JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_monthly oreredRev " +
                "                   ON oreredRev.date_sk = cogs.date_sk and oreredRev.iscurrent = true and oreredRev.link_clientaccount_asin_sk = cogs.link_clientaccount_asin_sk and " +
                "                      oreredRev.sellingprogramname = cogs.sellingprogramname " +
                "where cogs.distributorview = ? " +
                "and cogs.sellingprogramname = ? " +
                "  AND cogs.date_sk BETWEEN ? and ? " +
                "group by cogs.date_sk, SCMData.asin_bk, brand, category " +
                "union all " +
                "SELECT cogs.date_sk as date, " +
                " SCMData.asin_bk         as Asin, " +
                "       'Previous'                     as Period, " +
                "       sum(shippedRev.shippedRevenue * exchange_rate) as Sales, " +
                "       sum(oreredRev.orderedrevenue  * exchange_rate) as orderedrevenue, " +
                "       Sum(shippedRev.shippedUnits)   as RevenueShippedUnits, " +
                "       sum(cogs.shippedUnits)         as ShippedUnits, " +
                "       Sum(oreredRev.orderedunits)   as OrderedUnits, " +
                "       Brand, " +
                "       Category " +
                "from " + tempTableName + " SCMData " +
                "         join vc.fact_arap_api_salesdiagnostic_shippedcogs_monthly cogs " +
                "              on cogs.iscurrent = true and cogs.link_clientaccount_asin_sk = SCMData.link_clientaccount_asin_sk" +
               // "         JOIN vc.dim_date AS dimDate ON cogs.date_sk = dimDate.date_sk " +
                "         left join vc.fact_arap_api_salesdiagnostic_shippedrevenue_monthly shippedRev " +
                "                   on shippedRev.date_sk = cogs.date_sk and shippedRev.iscurrent = true and shippedRev.link_clientaccount_asin_sk = cogs.link_clientaccount_asin_sk and " +
                "                      shippedRev.sellingprogramname = cogs.sellingprogramname and " +
                "                      shippedRev.distributorview = cogs.distributorview " +
                "         LEFT JOIN vc.fact_arap_api_salesdiagnostic_orderedrevenue_monthly oreredRev " +
                "                   ON oreredRev.date_sk = cogs.date_sk and oreredRev.iscurrent = true and oreredRev.link_clientaccount_asin_sk = cogs.link_clientaccount_asin_sk and " +
                "                      oreredRev.sellingprogramname = cogs.sellingprogramname " +
                "where cogs.distributorview = ? " +
                "and cogs.sellingprogramname = ? " +
                " AND cogs.date_sk BETWEEN ? and ? " +
                "group by cogs.date_sk, SCMData.asin_bk, brand, category";

        final String SELLER_CENTRAL_MONTHLY =
                "select cogs.date_sk                                         as Date, " +
                        "       SCMData.asin_bk                                as asin, " +
                        "       'Current'                                 as Period, " +
                        "       sum(sales.shippedRevenue * exchange_rate) as Sales, " +
                        "       Sum(sales.shippedUnits)                   as RevenueShippedUnits, " +
                        "       0                                         as OrderedUnits, " +
                        "       0                                         as ShippedUnits, " +
                        "       brand, " +
                        "       category " +
                        "from vc.fact_salesdiagnostic_sellercentral_monthly sales " +
                        "         join " + tempTableName + " SCMData" +
                        "              on SCMData.link_clientaccount_asin_sk = sales.link_clientaccount_asin_sk " +
                       // "         join vc.dim_date date on date.date_sk = sales.date_sk " +
                        "where sales.distributorview = ? " +
                        "  and date.date_sk between ? AND ? " +
                        "  and sales.isCurrent = TRUE " +
                        "group by cogs.date_sk, SCMData.asin_bk, brand, category " +
                        "union all " +
                        "select cogs.date_sk                                as Date, " +
                        "       SCMData.asin_bk                                as asin, " +
                        "       'Previous'                                as Period, " +
                        "       sum(sales.shippedRevenue * exchange_rate) as Sales, " +
                        "       0                                         as OrderedUnits, " +
                        "       0                                         as ShippedUnits, " +
                        "       Sum(sales.shippedUnits)                   as RevenueShippedUnits, " +
                        "       brand, " +
                        "       category " +
                        " from vc.fact_salesdiagnostic_sellercentral_monthly sales " +
                        "         join " + tempTableName + " SCMData " +
                        "              on SCMData.link_clientaccount_asin_sk = sales.link_clientaccount_asin_sk " +
                    //    "         join vc.dim_date date on date.date_sk = sales.date_sk " +
                        "where sales.distributorview = ? " +
                        "  and date.date_sk between ? AND ? " +
                        "  and sales.isCurrent = TRUE " +
                        "group by cogs.date_sk, SCMData.asin_bk, brand, category";

        String query = "";
        switch (ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase())) {
            case VENDOR:
                if (ClientAccountCategory.valueOf(filter.getClientCategory()).equals(ClientAccountCategory.PREMIUM)) {
                    query = ARAP_QUERY_MONTHLY;
                }
                break;

            case SELLER:
                query = SELLER_CENTRAL_MONTHLY;
                break;
            case BOTH:
                if (ClientAccountCategory.valueOf(filter.getClientCategory()).equals(ClientAccountCategory.PREMIUM)
                        || ClientAccountCategory.valueOf(filter.getClientCategory()).equals(ClientAccountType.BOTH)) {
                    StringJoiner bothQuery = new StringJoiner(" UNION ALL ");
                    bothQuery.add(ARAP_QUERY_MONTHLY);
                    bothQuery.add(SELLER_CENTRAL_MONTHLY);
                    query = bothQuery.toString();
                }
                break;
        }


        Object[] params = null;
        String sellingProgramName = "AMAZON_RETAIL";
        if(filter.getRetailerPlatform()!=null) {
            sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";
        }

        if (ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase()).equals(ClientAccountType.BOTH)) {
            params = new Object[14];
            params[0] = filter.getDistributorView();
            params[1] = sellingProgramName;
            params[2] = filter.getStartDate().replace("-", "");
            params[3] = filter.getEndDate().replace("-", "");
            params[4] = filter.getDistributorView();
            params[5] = sellingProgramName;
            params[6] = filter.getPreviousPeriodStartDate().replace("-", "");
            params[7] = filter.getPreviousPeriodEndDate().replace("-", "");
            params[8] = filter.getDistributorView();
            params[9] = filter.getStartDate().replace("-", "");
            params[10] = filter.getEndDate().replace("-", "");
            params[11] = filter.getDistributorView();
            params[12] = filter.getPreviousPeriodStartDate().replace("-", "");
            params[13] = filter.getPreviousPeriodEndDate().replace("-", "");
        }
        if (ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase()).equals(ClientAccountType.VENDOR)) {
            params = new Object[8];
            params[0] = filter.getDistributorView();
            params[1] = sellingProgramName;
            params[2] = filter.getStartDate().replace("-", "");
            params[3] = filter.getEndDate().replace("-", "");
            params[4] = filter.getDistributorView();
            params[5] = sellingProgramName;
            params[6] = filter.getPreviousPeriodStartDate().replace("-", "");
            params[7] = filter.getPreviousPeriodEndDate().replace("-", "");
        }

        if (ClientAccountType.valueOf(filter.getClientAccountType().toUpperCase()).equals(ClientAccountType.SELLER)) {
            params = new Object[6];
            params[0] = filter.getDistributorView();
            params[1] = filter.getStartDate().replace("-", "");
            params[2] = filter.getEndDate().replace("-", "");
            params[3] = filter.getDistributorView();
            params[4] = filter.getPreviousPeriodStartDate().replace("-", "");
            params[5] = filter.getPreviousPeriodEndDate().replace("-", "");
        }

        return Pair.of(query, params);
    }

    private String generateSegmentationFiltersQuery(Long businessUnitId,
                                                    List<TypeValueFilter> segmentationFilters) {

        final String SEGMENTATION_FILTER_QUERY = "\nSELECT A_%d.asinId FROM ams.vw_asin_segmentation A_%d WHERE A_%d.business_unit_id = %d AND A_%d.segmentation_type_id = %d AND A_%d.segmentation_value_id IN (%s)\n";

        int index = 0;
        StringBuilder stringBuilder = new StringBuilder();


        stringBuilder.append(String.format(SEGMENTATION_FILTER_QUERY,
                index,
                index,
                index,
                businessUnitId,
                index,
                segmentationFilters.get(index).getSegmentationTypeId(),
                index,
                StringUtils.join(segmentationFilters.get(index).getSegmentationValues(), ",")));

        index++;
        for (; index < segmentationFilters.size(); index++) {

            stringBuilder.append("\n INTERSECT \n");
            stringBuilder.append(String.format(SEGMENTATION_FILTER_QUERY,
                    index,
                    index,
                    index,
                    businessUnitId,
                    index,
                    segmentationFilters.get(index).getSegmentationTypeId(),
                    index,
                    StringUtils.join(segmentationFilters.get(index).getSegmentationValues(), ",")));
        }

        return String.format(
                "\nINNER JOIN ( \n%s\n ) AS SEGMENTATION_FILTERS ON dim.asin_id = SEGMENTATION_FILTERS.asinId\n",
                stringBuilder.toString());
    }
}