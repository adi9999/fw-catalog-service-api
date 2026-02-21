package com.flywheel.catalog.persistence;


import com.flywheel.catalog.api.model.homepagedashboard.HomepageDashboardModel;
import com.flywheel.catalog.api.repository.HomepageDashboardRepository;
import com.flywheel.commons.datatype.ClientAccountType;
import com.flywheel.commons.filter.HomepageDashboardFilter;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.model.MonthlyTargetResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class HomepageDashboardRepositoryImpl implements HomepageDashboardRepository {

    @Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftTemplate;

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;

    @Override
    public HomepageDashboardModel getHomepageDashboardData(HomepageDashboardFilter filter, String currency) {

        var sqlParamPair =  getHomepageDashboardQuery(filter,currency);
        HomepageDashboardModel homepageDashboardModel = new HomepageDashboardModel();

        List<Map<String, Object>> rows = redshiftNamedParameterJdbcTemplate.queryForList(sqlParamPair.getLeft(),sqlParamPair.getRight());

        for (Map<String, Object> row : rows) {
            homepageDashboardModel = homepageDashboardModel.build(row);
        }

        return homepageDashboardModel;
    }

    private Pair<String, MapSqlParameterSource> getHomepageDashboardQuery(HomepageDashboardFilter filter, String currency) {

            String query = "";
            boolean requiresClientAccountFilter = filter.getClientAccountIds() != null && filter.getClientAccountIds().get(0) != -1;
            String selectAttributes = "";
            String previousMonthSelectAttributes = "";
            String lastYearSelectAttributes = "";
            String latestMonthSelectAttributes = "";

            if(filter.getClientAccountType().equals(ClientAccountType.VENDOR)) {
                selectAttributes = "sum(home.orderedrevenue * exchange_rate) as orderedrevenue, sum(home.glance_views) as glanceviews," +
                        " sum(home.ordered_units::numeric(18,2)) / NULLIF(sum(home.glance_views::numeric(18,2)), 0) * 100 as conversion," +
                        " ROUND(((1 - CAST(SUM(home.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(home.quantity_submitted), 0) AS NUMERIC)) * 100),2) AS cut_rate, sum(home.wos) as wos";
                previousMonthSelectAttributes = "sum(home.orderedrevenue * exchange_rate) as pm_orderedrevenue, sum(home.glance_views) as pm_glanceviews," +
                        " sum(home.ordered_units::numeric(18,2)) / NULLIF(pm_glanceviews::numeric(18,2), 0) * 100 as pm_conversion";
                lastYearSelectAttributes = "sum(home.orderedrevenue * exchange_rate) as ly_orderedrevenue, sum(home.glance_views) as ly_glanceviews," +
                        " sum(home.ordered_units::numeric(18,2)) / NULLIF(ly_glanceviews::numeric(18,2), 0) * 100 as ly_conversion";
                latestMonthSelectAttributes = "sum(home.orderedrevenue * exchange_rate) as lm_orderedrevenue, sum(home.glance_views) as lm_glanceviews," +
                        " sum(home.ordered_units::numeric(18,2)) / NULLIF(lm_glanceviews::numeric(18,2), 0) * 100 as lm_conversion";

            } else if(filter.getClientAccountType().equals(ClientAccountType.SELLER)) {
                selectAttributes = "sum(home.shipped_revenue * exchange_rate) as ordered_product_sales, " +
                        "ROUND((CAST(SUM(home.total_order_items) AS NUMERIC) / CAST(NULLIF(SUM(home.total_sessions), 0) AS NUMERIC)),2) * 100 as conversion_rate," +
                        "sum(home.total_pageviews) as total_pageviews, avg(home.buy_box_percentage) as buy_box_percentage";
                previousMonthSelectAttributes = "sum(home.shipped_revenue * exchange_rate) as pm_ordered_product_sales, " +
                        "ROUND((CAST(SUM(home.total_order_items) AS NUMERIC) / CAST(NULLIF(SUM(home.total_sessions), 0) AS NUMERIC)),2) * 100 as pm_conversion_rate," +
                        "sum(home.total_pageviews) as pm_total_pageviews";
                lastYearSelectAttributes = "sum(home.shipped_revenue * exchange_rate) as ly_ordered_product_sales, " +
                        "ROUND((CAST(SUM(home.total_order_items) AS NUMERIC) / CAST(NULLIF(SUM(home.total_sessions), 0) AS NUMERIC)),2) * 100 as ly_conversion_rate," +
                        "sum(home.total_pageviews) as ly_total_pageviews";
                latestMonthSelectAttributes = "sum(home.shipped_revenue * exchange_rate) as lm_ordered_product_sales, " +
                        "ROUND((CAST(SUM(home.total_order_items) AS NUMERIC) / CAST(NULLIF(SUM(home.total_sessions), 0) AS NUMERIC)),2) * 100 as lm_conversion_rate," +
                        "sum(home.total_pageviews) as lm_total_pageviews";
            }

            MapSqlParameterSource params = new MapSqlParameterSource();

            if(requiresClientAccountFilter)
                params.addValue("clientAccounts",new HashSet<Long>(filter.getClientAccountIds()));
            params.addValue("businessUnit", filter.getBusinessUnitId());
            params.addValue("currency", currency);
            params.addValue("clientAccountType", filter.getClientAccountType().toString());
            params.addValue("startDate", filter.getStartDate().replace("-",""));
            params.addValue("endDate", filter.getEndDate().replace("-",""));
            params.addValue("previousMonthStartDate", filter.getPreviousMonthStartDate());
            params.addValue("previousMonthEndDate", filter.getPreviousMonthEndDate());
            params.addValue("latestMonthStartDate", filter.getLatestMonthStartDate());
            params.addValue("latestMonthEndDate", filter.getLatestMonthEndDate());
            params.addValue("lastYearStartDate", filter.getLastYearStartDate());
            params.addValue("lastYearEndDate", filter.getLastYearEndDate());

             query = String.format(HOME_PAGE_DASHBOARD_QUERY,
                     selectAttributes, EXCHANGE_QUERY,
                     requiresClientAccountFilter ? "and client_account_id IN (:clientAccounts)" : StringUtils.EMPTY,
                     previousMonthSelectAttributes,  EXCHANGE_QUERY,
                     requiresClientAccountFilter ? "and client_account_id IN (:clientAccounts)" : StringUtils.EMPTY,
                     latestMonthSelectAttributes,  EXCHANGE_QUERY,
                     requiresClientAccountFilter ? "and client_account_id IN (:clientAccounts)" : StringUtils.EMPTY,
                     lastYearSelectAttributes,  EXCHANGE_QUERY,
                     requiresClientAccountFilter ? "and client_account_id IN (:clientAccounts)" : StringUtils.EMPTY);
            return Pair.of(query,params);
    }

    //TODO: doing a CRUD operation on Redshift directly - needs mitigation
    @Override
    public Boolean saveMonthlyTarget(MonthlyTargetRequest monthlyTargetRequest) {
        String query = "SELECT * from ams.t_monthly_target_business_unit_value where business_unit_id=?";
        List<Map<String,Object>> monthlyTargets = redshiftTemplate.queryForList(query,monthlyTargetRequest.getBusinessUnitId());
        int row = 0;
        if(monthlyTargets.isEmpty()) {
            query = "insert into ams.t_monthly_target_business_unit_value (business_unit_id,monthly_target) values (?,?)";
            row = redshiftTemplate.update(query, monthlyTargetRequest.getBusinessUnitId(), monthlyTargetRequest.getMonthlyTarget());
        }
        else {
            query = "update ams.t_monthly_target_business_unit_value set monthly_target=? where business_unit_id=?";
            row = redshiftTemplate.update(query,  monthlyTargetRequest.getMonthlyTarget(), monthlyTargetRequest.getBusinessUnitId());
        }
        return row>0;
    }

    @Override
    public MonthlyTargetResponse getMonthlyTarget(Long businessUnitId, String currencyCode) {
        String query = GET_MONTHLY_TARGET_QUERY;
        List<Map<String,Object>> monthlyTargets = redshiftTemplate.queryForList(query,currencyCode,businessUnitId);

        MonthlyTargetResponse monthlyTargetResponse = new MonthlyTargetResponse();
        monthlyTargetResponse.setMonthlyTarget(monthlyTargets.isEmpty() ? BigDecimal.ZERO : (BigDecimal) monthlyTargets.get(0).get("monthly_target"));

        return monthlyTargetResponse;
    }
    private static final String GET_MONTHLY_TARGET_QUERY =  "select (monthly_target * exchange_rate) monthly_target from ams.t_monthly_target_business_unit_value mt  join\n" +
                "             vc.dim_businessunit bu on\n" +
                "                 mt.business_unit_id = bu.businessunit_bk  join\n" +
                "             vc.dim_country country\n" +
                "                                ON country.country_sk = bu.country_sk\n" +
                "                           JOIN (SELECT base_currency CURRENCY, \n" +
                "                                        Max(day)      MAX_DATE \n" +
                "                                 FROM   fw.currency_exchange_rates where isactive=true \n" +
                "                                 GROUP  BY base_currency) MAX_DATE_EXCHANGE \n" +
                "                                ON MAX_DATE_EXCHANGE.currency = COUNTRY.currency_code \n" +
                "                           JOIN fw.currency_exchange_rates EXCHANGE \n" +
                "                                ON EXCHANGE.base_currency = COUNTRY.currency_code \n" +
                "                                    AND EXCHANGE.day = MAX_DATE_EXCHANGE.max_date \n" +
                "                                    AND EXCHANGE.target_currency = ? \n" +
                "                                    AND EXCHANGE.isactive=true" +
                "                                    where business_unit_id=?";

    private static final String EXCHANGE_QUERY = "join   vc.dim_businessunit bu on\n" +
            "                                 home.business_unit_id = bu.businessunit_bk  join\n" +
            "                             vc.dim_country country\n" +
            "                                                ON country.country_sk = bu.country_sk\n" +
            "                                           JOIN (SELECT base_currency CURRENCY,\n" +
            "                                                        Max(day)      MAX_DATE\n" +
            "                                                 FROM   fw.currency_exchange_rates where isactive=true\n" +
            "                                                 GROUP  BY base_currency) MAX_DATE_EXCHANGE\n" +
            "                                                ON MAX_DATE_EXCHANGE.currency = COUNTRY.currency_code\n" +
            "                                           JOIN fw.currency_exchange_rates EXCHANGE\n" +
            "                                                ON EXCHANGE.base_currency = COUNTRY.currency_code\n" +
            "                                                    AND EXCHANGE.day = MAX_DATE_EXCHANGE.max_date\n" +
            "                                                    AND EXCHANGE.target_currency = :currency\n" +
            "                                                    AND EXCHANGE.isactive=true";

    private static final String HOME_PAGE_DASHBOARD_QUERY = "with current as\n" +
            "     (\n" +
            "            select\n" +
            "                  %s " +
            "            from\n" +
            "                   vc.retail_homepage home %s\n" +
            "            where\n" +
            "                   business_unit_id = :businessUnit\n" +
            "                    %s\n" +
            "                   and vendor_or_seller = :clientAccountType\n" +
            "                   and date_sk between :startDate and :endDate\n" +
            "     )\n" +
            "   , previousmonth as\n" +
            "     (\n" +
            "            select\n" +
            "               %s " +
            "            from\n" +
            "                   vc.retail_homepage home %s\n" +
            "            where\n" +
            "                   business_unit_id = :businessUnit\n" +
            "                   %s \n" +
            "                   and vendor_or_seller = :clientAccountType\n" +
            "                   and date_sk between :previousMonthStartDate and :previousMonthEndDate\n" +
            "     )\n" +
            "   , latestmonth as\n" +
            "     (\n" +
            "            select\n" +
            "               %s " +
            "            from\n" +
            "                   vc.retail_homepage home %s\n" +
            "            where\n" +
            "                   business_unit_id = :businessUnit\n" +
            "                   %s \n" +
            "                   and vendor_or_seller = :clientAccountType\n" +
            "                   and date_sk between :latestMonthStartDate and :latestMonthEndDate\n" +
            "     )\n" +
            "   , lastyear as\n" +
            "     (\n" +
            "            select\n" +
            "                  %s " +
            "            from\n" +
            "                   vc.retail_homepage home %s\n" +
            "            where\n" +
            "                   business_unit_id = :businessUnit\n" +
            "                   %s\n" +
            "                   and vendor_or_seller = :clientAccountType\n" +
            "                   and date_sk between :lastYearStartDate and :lastYearEndDate\n" +
            "     )\n" +
            "Select *\n" +
            "from\n" +
            "       current\n" +
            "     , previousmonth\n" +
            "     , latestmonth\n" +
            "     , lastyear\n";

}
