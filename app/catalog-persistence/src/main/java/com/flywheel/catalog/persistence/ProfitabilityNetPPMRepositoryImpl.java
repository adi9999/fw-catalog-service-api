package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmTotalModel;
import com.flywheel.catalog.api.repository.ProfitabilityNetPPMRepository;
import com.flywheel.commons.filter.ProfitabilityNetPPMFilter;
import com.flywheel.commons.filter.TypeValueFilter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class ProfitabilityNetPPMRepositoryImpl implements ProfitabilityNetPPMRepository {

    @Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftTemplate;

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;

    @Override
    public List<ProfitabilityNetPpmModel> findAll(ProfitabilityNetPPMFilter filter) {
        final Pair<String, MapSqlParameterSource> query = generateAllDataQuery(filter);
        List<Map<String, Object>> results = redshiftNamedParameterJdbcTemplate.queryForList(query.getLeft(), query.getRight());

        final List<ProfitabilityNetPpmModel> dataModels = new ArrayList<>();

        results.forEach(row -> dataModels.add(ProfitabilityNetPpmModel.build(row)));

        return dataModels;
    }

    @Override
    public ProfitabilityNetPpmTotalModel getTotalRowData(ProfitabilityNetPPMFilter filter) {

        final Pair<String, MapSqlParameterSource> query = generateAllDataTotalRowQuery(filter);
        List<Map<String, Object>> results = redshiftNamedParameterJdbcTemplate.queryForList(query.getLeft(), query.getRight());

        final List<ProfitabilityNetPpmTotalModel> dataModels = new ArrayList<>();

        results.forEach(row -> dataModels.add(ProfitabilityNetPpmTotalModel.build(row)));

        return dataModels.get(0);
    }


    private Pair<String, MapSqlParameterSource> generateAllDataTotalRowQuery(ProfitabilityNetPPMFilter filter) {

        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresClientAccountIdFilter = filter.getClientAccountIds() != null;

        String startDate = filter.getStartDate().replaceAll("-", "");
        String endDate = filter.getEndDate().replaceAll("-", "");

        String sellingProgramName = "AMAZON_RETAIL";

        if (filter.getRetailerPlatform() != null)
            sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH" : "AMAZON_RETAIL";

        String profitabilityJoin = filter.getRequiresProfitability() ? " JOIN ams.t_product_details TPD ON TPD.asin_id = dim.asin_id" : StringUtils.EMPTY;
        String profitability = filter.getRequiresProfitability() ? filter.getProfitability().stream().map(x -> String.format("%s", x)).
                collect(Collectors.joining(",")) : StringUtils.EMPTY;
        String profitabilityFilter = filter.getRequiresProfitability() ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;


        boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinTypeId() != null ? requiresSegmentationFilters &&
                filter.getSegmentationFilters().stream().anyMatch(x ->
                        x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())) ? Boolean.FALSE : Boolean.TRUE : Boolean.FALSE;

        String obsoleteAsinOmissionSql = " AND dim.fwcustomasinmetadata7 IS NULL";

        String commonFilterSql = "WITH\n" +
                "        segmentated_asin AS\n" +
                "        (\n" +
                "                SELECT\n" +
                "                        bu.businessunit_bk            ,\n" +
                "                        lca.link_clientaccount_asin_sk,\n" +
                "                        ca.clientaccount_bk           ,\n" +
                "                        asn.asin_bk                   ,\n" +
                "                        dim.asin_id                   ,\n" +
                "                        fwcustomasinmetadata7\n" +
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
                "                        vc.dim_asin asn\n" +
                "                ON\n" +
                "                        asn.asin_bk  = dim.asin\n" +
                "                AND     asn.isactive = true\n" +
                "                JOIN\n" +
                "                        vc.link_clientaccount_asin lca\n" +
                "                ON\n" +
                "                        ca.clientaccount_sk = lca.clientaccount_sk\n" +
                "                AND     asn.asin_sk         = lca.asin_sk\n" +
                "                AND     lca.isactive        = true %s %s \n" +
                "                WHERE\n" +
                "                        business_unit_id            = :businessUnitId %s %s %s %s\n" +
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
                "                        fwcustomasinmetadata7\n" +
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
                "                                        vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s\n" +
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
                "                                        vc.fact_arap_api_salesdiagnostic_shippedcogs_%s\n" +
                "                                WHERE\n" +
                "                                        distributorview = :distributorView\n" +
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
                "SELECT\n" +
                "        ROUND(SUM(x.orderedrevenue)             / NULLIF(SUM(x.orderedunits), 0), 2)                                      totalAverageSalePrice,\n" +
                "        ROUND(SUM(x.shippedcogs)                / NULLIF(SUM(x.shippedunit), 0), 2)                                       totalCost            ,\n" +
                "        ROUND(totalAverageSalePrice             - totalCost, 2)                                                           totalPpu             ,\n" +
                "        ROUND(AVG(net_ppm_base_percentage_1)    * totalCost, 2)                                                           totalBase            ,\n" +
                "        ROUND(AVG(net_ppm_freight_percentage_1) * totalCost, 2)                                                           totalFreight         ,\n" +
                "        ROUND(AVG(net_ppm_da_percentage_1)      * totalCost, 2)                                                           totalDa              ,\n" +
                "        ROUND(ISNULL(totalPpu, 0)               + ISNULL(totalBase, 0) + ISNULL(totalFreight, 0) + ISNULL(totalDa, 0), 2) totalNet_ppu         ,\n" +
                "        SUM(x.totalShippedUnitsInner)                                                                                     totalShippedUnits    ,\n" +
                "        ROUND(totalNet_ppu * totalShippedUnits, 2)                                                                        totalPpuGrossProfit  ,\n" +
                "        ROUND(totalNet_ppu / NULLIF(totalAverageSalePrice, 0) * 100, 2)                                                   totalNet_ppm         ,\n" +
                "        ROUND(AVG(x.total_net_ppm_amz), 2)                                                                                total_net_ppm_amz\n" +
                "FROM\n" +
                "        (\n" +
                "                SELECT\n" +
                "                        sales_metrics.asin                 asin                           ,\n" +
                "                        AVG(net_ppm_base_percentage)       AS net_ppm_base_percentage_1   ,\n" +
                "                        AVG(net_ppm_freight_percentage)    AS net_ppm_freight_percentage_1,\n" +
                "                        AVG(net_ppm_da_percentage)         AS net_ppm_da_percentage_1     ,\n" +
                "                        SUM(orderedrevenue)                   orderedrevenue              ,\n" +
                "                        SUM(orderedunits)                     orderedunits                ,\n" +
                "                        SUM(shippedcogs)                      shippedcogs                 ,\n" +
                "                        SUM(shipped_units)                    shippedunit                 ,\n" +
                "                        SUM(shipped_units)                    totalShippedUnitsInner      ,\n" +
                "                        AVG(net_pure_product_margin * 100)    total_net_ppm_amz\n" +
                "                FROM\n" +
                "                        sales_metrics\n" +
                "                LEFT JOIN\n" +
                "                        ams.t_profitability_business_unit_value\n" +
                "                ON\n" +
                "                        t_profitability_business_unit_value.business_unit_id = sales_metrics.business_unit_id\n" +
                "                GROUP BY\n" +
                "                        net_ppm_base_percentage   ,\n" +
                "                        net_ppm_freight_percentage,\n" +
                "                        net_ppm_da_percentage     ,\n" +
                "                        sales_metrics.asin)x";

        if (requiresSegmentationFilters) {
            filter.setSegmentationFilters(filter.getSegmentationFilters().stream().
                    filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())).collect(Collectors.toList()));

            requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        }

        commonFilterSql = String.format(commonFilterSql,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId(), filter.getSegmentationFilters()) : StringUtils.EMPTY,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY,
                profitabilityFilter,
                requiresAsinFilter ? " AND dim.asin_id IN (:asinIds)": StringUtils.EMPTY,
                requiresClientAccountIdFilter ? " AND dim.client_account_id IN (:clientAccountIds)" : StringUtils.EMPTY,
                filter.getInterval().toString().toLowerCase(Locale.ROOT),
                filter.getInterval().toString().toLowerCase(Locale.ROOT));

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("profitability", profitability);
        parameters.addValue("startDate", startDate);
        parameters.addValue("endDate", endDate);
        parameters.addValue("distributorView", filter.getDistributorView());
        parameters.addValue("sellingProgramName", sellingProgramName);
        parameters.addValue("businessUnitId", filter.getBusinessUnitId());
        if(requiresAsinFilter)
            parameters.addValue("asinIds",new HashSet<Long>(filter.getAsinIds()));
        if(requiresClientAccountIdFilter)
            parameters.addValue("clientAccountIds",new HashSet<Long>(filter.getClientAccountIds()));

        final int[] aliasCounter = { 0 };
        filter.getSegmentationFilters().forEach(segmentationFilter -> {
            parameters.addValue("segmentationValues" + aliasCounter[0],new HashSet<Long>(segmentationFilter.getSegmentationValues()));
            parameters.addValue("segmentationTypeId" + aliasCounter[0],segmentationFilter.getSegmentationTypeId());
            aliasCounter[0]++;
        });
        return Pair.of(commonFilterSql, parameters);
    }

    @Override
    public Pair<String, MapSqlParameterSource> generateAllDataQuery(ProfitabilityNetPPMFilter filter) {

        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean requiresClientAccountIdFilter = filter.getClientAccountIds() != null;
        String startDate = filter.getStartDate().replaceAll("-", "");
        String endDate = filter.getEndDate().replaceAll("-", "");

        String sellingProgramName = "AMAZON_RETAIL";

        if (filter.getRetailerPlatform() != null)
            sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH" : "AMAZON_RETAIL";

        boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinTypeId() != null ? requiresSegmentationFilters &&
                filter.getSegmentationFilters().stream().anyMatch(x ->
                        x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())) ? Boolean.FALSE : Boolean.TRUE : Boolean.FALSE;

        String obsoleteAsinOmissionSql = " AND dim.fwcustomasinmetadata7 IS NULL";

        String profitabilityJoin = filter.getRequiresProfitability() ? " JOIN ams.t_product_details TPD ON TPD.asin_id = dim.asin_id" : StringUtils.EMPTY;
        String profitability = filter.getRequiresProfitability() ? filter.getProfitability().stream().map(x -> String.format("%s", x)).
                collect(Collectors.joining(",")) : StringUtils.EMPTY;
        String profitabilityFilter = filter.getRequiresProfitability() ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;

        String commonFilterSql = "WITH\n" +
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
                "                AND     lca.isactive        = true %s %s \n" +
                "                WHERE\n" +
                "                        business_unit_id            = :businessUnitId %s %s %s %s\n" +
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
                "                                        vc.fact_arap_api_salesdiagnostic_orderedrevenue_%s\n" +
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
                "                                        vc.fact_arap_api_salesdiagnostic_shippedcogs_%s\n" +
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

        if (requiresSegmentationFilters) {
            filter.setSegmentationFilters(filter.getSegmentationFilters().stream().
                    filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())).collect(Collectors.toList()));

            requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        }

        commonFilterSql = String.format(commonFilterSql,
                profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId(), filter.getSegmentationFilters()) : StringUtils.EMPTY,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY,
                profitabilityFilter,
                requiresAsinFilter ? " AND dim.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                requiresClientAccountIdFilter ? " AND dim.client_account_id IN (:clientAccountIds)" : StringUtils.EMPTY,
                filter.getInterval().toString().toLowerCase(Locale.ROOT),
                filter.getInterval().toString().toLowerCase(Locale.ROOT));

        MapSqlParameterSource parameters = new MapSqlParameterSource();
        parameters.addValue("profitability", profitability);
        parameters.addValue("startDate", startDate);
        parameters.addValue("endDate", endDate);
        parameters.addValue("distributorView", filter.getDistributorView());
        parameters.addValue("sellingProgramName", sellingProgramName);
        parameters.addValue("businessUnitId", filter.getBusinessUnitId());
        if(requiresAsinFilter)
            parameters.addValue("asinIds",new HashSet<Long>(filter.getAsinIds()));
        if(requiresClientAccountIdFilter)
            parameters.addValue("clientAccountIds",new HashSet<Long>(filter.getClientAccountIds()));

        final int[] aliasCounter = { 0 };
        filter.getSegmentationFilters().forEach(segmentationFilter -> {
            parameters.addValue("segmentationValues" + aliasCounter[0],new HashSet<Long>(segmentationFilter.getSegmentationValues()));
            parameters.addValue("segmentationTypeId" + aliasCounter[0],segmentationFilter.getSegmentationTypeId());
            aliasCounter[0]++;
        });

        return Pair.of(commonFilterSql, parameters);
    }

    private String generateSegmentationFiltersQuery(Long businessUnitId,
                                                    List<TypeValueFilter> segmentationFilters) {

        final String SEGMENTATION_FILTER_QUERY = "\nSELECT A_%d.asinId FROM ams.vw_asin_segmentation A_%d WHERE A_%d.business_unit_id = :businessUnitId AND A_%d.segmentation_type_id = :segmentationTypeId%d AND A_%d.segmentation_value_id IN (:segmentationValues%d)\n";

        int index = 0;
        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append(String.format(SEGMENTATION_FILTER_QUERY,
                index,
                index,
                index,
                index,
                index,
                index,
                index));

        index++;
        for (; index < segmentationFilters.size(); index++) {

            stringBuilder.append("\n INTERSECT \n");

            stringBuilder.append(String.format(SEGMENTATION_FILTER_QUERY,
                    index,
                    index,
                    index,
                    index,
                    index,
                    index,
                    index));
        }

        return String.format(
                "\nINNER JOIN ( \n%s\n ) AS SEGMENTATION_FILTERS ON dim.asin_id = SEGMENTATION_FILTERS.asinId\n",
                stringBuilder.toString());
    }

}