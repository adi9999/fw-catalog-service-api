package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.poandinventorytracker.*;
import com.flywheel.catalog.api.repository.PoAndInventoryDashboardRepository;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.dbquery.CatalogDBQuery;
import com.flywheel.commons.filter.PoAndInventoryFilter;
import com.flywheel.commons.filter.TypeValueFilter;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author akhawar
 */

@Repository
public class PoAndInventoryDashboardRepositoryImpl implements PoAndInventoryDashboardRepository {

    @Autowired
    @Qualifier("redshiftJdbcNamedTemplate")
    private NamedParameterJdbcTemplate redshiftTemplate;
    @Autowired
    @Qualifier("redshiftJdbcTemplate")
    private JdbcTemplate redshiftJdbcTemplate;

    @Override
    public List<String> getDistinctVendorCodes(PoAndInventoryFilter filter) {

        String query = getDistinctVendorCodesQuery(filter);

        MapSqlParameterSource mapSqlParameterSource = new MapSqlParameterSource();
        mapSqlParameterSource.addValue("businessunitId", filter.getBusinessUnitId());
        mapSqlParameterSource.addValue("clientAccountIds", filter.getClientAccountIds());

        List<String> results = new ArrayList<>();

        redshiftTemplate.queryForList(query,mapSqlParameterSource).forEach(x ->
                results.add((String) x.getOrDefault("VENDOR_CODE", null)));

        return results;
    }

    @Override
    public Map<String, Map<String, String>> getMaxDates(Long businessUnitId) {

        MapSqlParameterSource mapSqlParameterSource = new MapSqlParameterSource();
        mapSqlParameterSource.addValue("businessUnitId", businessUnitId);

        String query = getMaxDatesQuery();

        List<Map<String, Object>> queryResults = redshiftTemplate.queryForList(query,mapSqlParameterSource);

        Map<String, Map<String, String>> results = new HashMap<>();

        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        queryResults.forEach(x -> {
            Map<String, String> resultDetails = new HashMap<>();

            resultDetails.put("maxAvailableDate", x.get("MAX_DATE") != null ? dateFormat.format(x.get("MAX_DATE")): "");
            resultDetails.put("lastUpdatedDate", x.get("MAX_REFRESH_DATE") != null ? dateFormat.format(x.get("MAX_REFRESH_DATE")) : "");

            if(x.get("MAX_DATE") != null)
                results.put((String)x.getOrDefault("INTERVAL", null), resultDetails);
        });

        return results;
    }

    @Override
    @Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
    public List<ComparisonModel> getAggregateData(PoAndInventoryFilter filter) {

        String dataQuery = getAgregateDataQuery(filter);

        String tempTableQuery = generateTempTableSql(filter, Boolean.FALSE);

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("profitability", filter.getProfitability());
        params.addValue("clientAccountIds", filter.getClientAccountIds());
        params.addValue("asinIds", filter.getAsinIds());
        params.addValue("businessUnitId", filter.getBusinessUnitId());
        for(int index=0; index<filter.getSegmentationFilters().size(); index++)
        {
            params.addValue("segmentationTypeId"+index, filter.getSegmentationFilters().get(0).getSegmentationTypeId());
            params.addValue("segmentationValues"+index, filter.getSegmentationFilters().get(0).getSegmentationValues());
        }

        String[] subQueries = tempTableQuery.split(";");
        redshiftJdbcTemplate.execute(subQueries[0]+";"+subQueries[1]+";");
        redshiftTemplate.update(subQueries[2],params);
        redshiftJdbcTemplate.execute(subQueries[3]);

        LocalDate currentDate = LocalDate.now();

        String fytdStartDate = filter.getFytdStartDate();
        String fytdEndDate = currentDate.toString().replaceAll("-", "");

        String lfytdStartDate = filter.getLfytdStartDate();
        String lfytdEndDate = currentDate.minusYears(1).toString().replaceAll("-", "");
        LocalDate currentStartDate = getNormalizedStartDate(filter.getMaxPoDate(), filter.getInterval());
        LocalDate currentEndDate = getNormalizedEndDate(filter.getMaxPoDate(), filter.getInterval());

        LocalDate monthlyCurrentStartDate = currentStartDate.minusMonths(1);
        LocalDate weeklyCurrentStartDate = currentStartDate.minusWeeks(1);
        LocalDate dailyCurrentStartDate = currentStartDate.minusDays(1);

        MapSqlParameterSource dataQueryParams = new MapSqlParameterSource();
        dataQueryParams.addValue("fytdStartDate", fytdStartDate);
        dataQueryParams.addValue("fytdEndDate", fytdEndDate);
        dataQueryParams.addValue("lfytdStartDate", lfytdStartDate);
        dataQueryParams.addValue("lfytdEndDate", lfytdEndDate);
        dataQueryParams.addValue("poNumbers", filter.getPoNumber());
        dataQueryParams.addValue("vendorCodes", filter.getVendorCodes());
        dataQueryParams.addValue("startDate", filter.getStartDate().replaceAll("-", ""));
        dataQueryParams.addValue("endDate", filter.getEndDate().replaceAll("-", ""));
        dataQueryParams.addValue("monthlyCurrentStartDate", monthlyCurrentStartDate.toString().replaceAll("-", ""));
        dataQueryParams.addValue("monthlyCurrentEndDate", currentEndDate.toString().replaceAll("-", ""));
        dataQueryParams.addValue("weeklyCurrentStartDate", weeklyCurrentStartDate.toString().replaceAll("-", ""));
        dataQueryParams.addValue("weeklyCurrentEndDate", currentEndDate.toString().replaceAll("-", ""));
        dataQueryParams.addValue("dailyCurrentStartDate", dailyCurrentStartDate.toString().replaceAll("-", ""));
        dataQueryParams.addValue("dailyCurrentEndDate", currentEndDate.toString().replaceAll("-", ""));

        return redshiftTemplate.query(dataQuery, dataQueryParams, resultSet -> {

            List<ComparisonModel> models = new ArrayList<>();

           while (resultSet.next())
               models.add(ComparisonModel.build(resultSet));

            redshiftTemplate.execute("DROP TABLE IF EXISTS #tempPOs;",(PreparedStatementCallback<Object>) ps -> ps.execute());

            return models;
        });
    }

    @Override
    @Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
    public Pair<Long, List<PoGridModel>> getAsinDataByFilter(PoAndInventoryFilter filter) {

        String sellingProgramName= "AMAZON_RETAIL";

        if(filter.getRetailerPlatform()!=null)
            sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

    	String selectString = StringUtils.EMPTY;
    	if (filter.getMetrics() != null && !filter.getMetrics().isEmpty()) {
			selectString = StringUtils.join(filter.getMetrics(), ", result.");
			selectString = ", result." + selectString;
			selectString = selectString.replace("Rejected PO %", "rejectedPoPercentage").replace("PO $ Rejected", "POAmountRejected").replace("Units Shipped", "shippedunits").replace("Unhealthy Inventory", "unhealthyInventory").replace("Priority ASIN","priorityAsin");
		}

		boolean unhealthInventoryRequired = selectString.contains("unhealthyInventory");

    	boolean shippedUnitsRequired = selectString.contains("shippedunits");

		final String TEMP_TABLE_QUERY = generatePOGridTempTableQuery(filter);

		final String TEMP_ASIN_SEG_QUERY = generatePOGridSegmentationTempTableQuery(filter);

		String unhealthyUnits = !unhealthInventoryRequired ? "" : ", max(health.unhealthyinventory) unhealthyInventory";

        String unhealthInventoryLeftJoin = getUnhealthyInventoryLeftJoinQuery(filter, unhealthInventoryRequired);

		String shippedUnits = !shippedUnitsRequired ? "" : ", max(units.shippedunits) shippedunits";
		String shippedUnitsLeftJoin = StringUtils.EMPTY;

		if (shippedUnitsRequired) {
		    shippedUnitsLeftJoin = getShippedUnitsLeftJoinQuery(filter);
		}
     
        String query = StringUtils.EMPTY;

		query = getPurchaseOrdersGridQuery(filter, selectString, unhealthyUnits, shippedUnits, unhealthInventoryLeftJoin,
                shippedUnitsLeftJoin);


        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("profitability", filter.getProfitability());
        params.addValue("clientAccountIds", filter.getClientAccountIds());
        params.addValue("asinIds", filter.getAsinIds());
        params.addValue("businessUnitId", filter.getBusinessUnitId());
        params.addValue("asinSegTypeId", filter.getObsoleteAsinTypeId());

        for(int index =0; index < filter.getSegmentationFilters().size(); index++)
        {
            params.addValue("segmentationValues"+index, filter.getSegmentationFilters().get(index).getSegmentationValues());
            params.addValue("segmentationTypeId"+index, filter.getSegmentationFilters().get(index).getSegmentationTypeId());
        }

        String[] subQueries = TEMP_TABLE_QUERY.split(";");
        redshiftJdbcTemplate.execute(subQueries[0]+";"+subQueries[1]+";");
        redshiftTemplate.update(subQueries[2],params);
        redshiftJdbcTemplate.execute(subQueries[3]);

        MapSqlParameterSource dataQueryParams = new MapSqlParameterSource();
        dataQueryParams.addValue("vendorCodes", filter.getVendorCodes());
        dataQueryParams.addValue("priorityAsinSegmentId", filter.getPriorityAsinSegmentId());
        dataQueryParams.addValue("poNumbers", filter.getPoNumber());
        dataQueryParams.addValue("startDate", filter.getStartDate().replaceAll("-", ""));
        dataQueryParams.addValue("endDate", filter.getEndDate().replaceAll("-", ""));
        dataQueryParams.addValue("sellingProgramName", sellingProgramName);


		if (filter.getGroupByField().equals("ASIN")) {
			return redshiftTemplate.query(query, dataQueryParams, resultSet -> {
				long totalCount = 0L;
				int columnCount = resultSet.getMetaData().getColumnCount();
				List<String> columns = new ArrayList<>();
				for (int i = 2; i <= columnCount; i++) // skipping total count column at index 1
				{
					columns.add(resultSet.getMetaData().getColumnLabel(i));
				}
				List<PoGridModel> poGridRows = new ArrayList<>();
				while (resultSet.next()) {

					totalCount = resultSet.getLong("totalCount");
					poGridRows.add(PoGridModel.build(resultSet, columns));
				}

				redshiftJdbcTemplate.execute("DROP TABLE IF EXISTS #tempPOsGrid;");

				return Pair.of(totalCount, poGridRows);
			});
		} else {
            MapSqlParameterSource segmentQueryParams = new MapSqlParameterSource();
            segmentQueryParams.addValue("profitability", filter.getProfitability());
            segmentQueryParams.addValue("businessUnitId", filter.getBusinessUnitId());
            segmentQueryParams.addValue("groupByField", filter.getGroupByField());

            subQueries = TEMP_ASIN_SEG_QUERY.split(";");
            redshiftJdbcTemplate.execute(subQueries[0]+";"+subQueries[1]+";");
            redshiftTemplate.update(subQueries[2],segmentQueryParams);
            redshiftJdbcTemplate.execute(subQueries[3]);

            return redshiftTemplate.query(query, dataQueryParams, resultSet -> {
				long totalCount = 0L;
				int columnCount = resultSet.getMetaData().getColumnCount();
				List<String> columns = new ArrayList<>();
				for (int i = 2; i <= columnCount; i++) // skipping total count column at index 1
				{
					columns.add(resultSet.getMetaData().getColumnLabel(i));
				}
				List<PoGridModel> poGridRows = new ArrayList<>();
				while (resultSet.next()) {

					totalCount = resultSet.getLong("totalCount");
					poGridRows.add(PoGridModel.buildWithoutAsin(resultSet, columns));
				}

				redshiftJdbcTemplate.execute("DROP TABLE IF EXISTS #tempPOsGrid; DROP TABLE IF EXISTS #tempAsinSegmentation;");

				return Pair.of(totalCount, poGridRows);
			});
		}
    }

    @Override
    public String generateExportQueryByFilter(PoAndInventoryFilter filter) {

        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append(generateTempTableSql(filter, Boolean.TRUE));

        String separator = "!@#$%";

        stringBuilder.append(separator);

        String query = StringUtils.EMPTY;

        boolean requiresVendorCodeFilter = filter.getVendorCodes() != null && !filter.getVendorCodes().isEmpty();
        boolean requiresPONumberFilter = filter.getPoNumber() != null && !filter.getPoNumber().isEmpty();
        String MULTIPLY_UNITS = null;

        String vendorCodeFilterSql = StringUtils.EMPTY;

        if(requiresVendorCodeFilter)
            vendorCodeFilterSql = "AND po.vendor IN (:vendorCodes)";

        String intervalBasedKey = filter.getInterval() == Interval.MONTHLY ? "firstdayofmonth" : filter.getInterval() == Interval.WEEKLY ? "firstdayofweek" : "date";

        switch (filter.getExportType()) {

            case DETAIL:
                MULTIPLY_UNITS = filter.getUnitType().equalsIgnoreCase("COGS") ? " * POD.unit_cost" : StringUtils.EMPTY;
                query = "SELECT OD.aggregatedOnDate, OD.asinid, OD.vendor, OD.ASIN, OD.asinTitle, OD.client_account_name, MAX(OD.brand) AS brand, MAX(OD.category) AS category, MAX(OD.subCategory) " +
                        "AS subCategory, MAX(OD.segment) AS segment, MAX(OD.priorityAsin) AS priorityAsin, OD.submittedOrders, OD.acceptedOrders, OD.cutRate, OD.profitability as profitability FROM " +
                        "( SELECT POD.aggregatedOnDate, POD.asinId, POD.vendor, POD.ASIN, N.asin_title asinTitle, POD.client_account_name, CASE WHEN POD.segmentationName = 'DEFAULT BRAND SEGMENT' THEN " +
                        "POD.segmentationValue END AS brand, CASE WHEN POD.segmentationName = 'fwcustomasinmetadata1' THEN POD.segmentationValue END AS category, CASE WHEN " +
                        "POD.segmentationName = 'fwcustomasinmetadata2' THEN POD.segmentationValue END AS subCategory, CASE WHEN POD.segmentationName = 'fwcustomasinmetadata3' " +
                        "THEN POD.segmentationValue END AS segment, CASE WHEN POD.segmentationName = 'DEFAULT PRIORITY ASIN SEGMENT' THEN POD.segmentationValue END AS priorityAsin, " +
                        "SUM(POD.submittedOrders%s) AS submittedOrders, SUM(POD.acceptedOrders%s) AS acceptedOrders, ROUND((1 - CAST(SUM(POD.acceptedOrders) AS NUMERIC) / " +
                        "CAST(NULLIF(SUM(POD.submittedOrders), 0) AS NUMERIC)), 2) AS cutRate , POD.profitability as profitability FROM ( SELECT CAST(dD.%s AS DATE) AS aggregatedOnDate, " +
                        "segDetail.asin_id AS asinId, segDetail.asin AS ASIN, tT.client_account_name, tT.profitability, segDetail.segmentation_name AS segmentationName, segDetail.segmentation_value AS segmentationValue, " +
                        "po.quantity_submitted AS submittedOrders, po.quantity_accepted AS acceptedOrders, po.unit_cost, po.vendor FROM #tempPOs tT INNER JOIN vc.fact_po_daily po ON " +
                        "po.link_clientaccount_asin_sk = tT.link_client_account_asin_sk INNER JOIN vc.dim_date dD ON dD.date_sk = po.date_sk LEFT JOIN ( " +
                        "SELECT DISTINCT asinSegDetail.asin_id, tAsin.asin, tAsin.client_account_id, asinSegType.segmentation_name, asinSegValue.segmentation_value FROM " +
                        "ams.t_asin_segmentation_detail asinSegDetail INNER JOIN ams.t_asin_segmentation_value asinSegValue ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id " +
                        "INNER JOIN ams.t_asin_segmentation_type asinSegType ON asinSegType.id = asinSegValue.asin_segmentation_type_id INNER JOIN ams.t_asin tAsin ON " +
                        "asinSegDetail.asin_id = tAsin.id AND tAsin.is_active = 'Y' AND tAsin.is_deleted = 'N' WHERE asinSegType.business_unit_id = :businessUnitId AND asinSegType.segmentation_name " +
                        "IN ('DEFAULT BRAND SEGMENT', 'fwcustomasinmetadata1', 'fwcustomasinmetadata2', 'fwcustomasinmetadata3', 'DEFAULT PRIORITY ASIN SEGMENT','DEFAULT MANUFACTURER SEGMENT' ," +
                        "'DEFAULT OBSOLETE ASIN SEGMENT') AND asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegValue.is_deleted = 'N' AND asinSegValue.is_active = 'Y' " +
                        "AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' ) segDetail ON segDetail.asin = tT.asin_bk AND segDetail.client_account_id = tT.clientaccount_bk WHERE po.iscurrent = TRUE AND " +
                        "po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dD.date_sk BETWEEN :startDate AND :endDate %s %s) POD INNER JOIN ams.t_asin N ON N.id = POD.asinId INNER JOIN " +
                        "ams.t_asin_detail tAD ON tAD.asin_id = N.id GROUP BY POD.aggregatedOnDate, POD.asinId, POD.vendor, POD.ASIN, N.asin_title, POD.client_account_name, POD.segmentationName, " +
                        "POD.segmentationValue, POD.profitability ) OD GROUP BY OD.aggregatedOnDate, OD.asinId, OD.vendor, OD.ASIN, OD.asinTitle, OD.client_account_name, OD.submittedOrders, OD.acceptedOrders, " +
                        "OD.cutRate, OD.profitability ORDER BY OD.asin, OD.aggregatedOnDate DESC;";
                query = String.format(query,
                        MULTIPLY_UNITS,
                        MULTIPLY_UNITS,
                        intervalBasedKey,
                        vendorCodeFilterSql,
                        generatePoNumberfilter(filter.getPoNumber())
                        );

                break;

            case SUMMARY:
                MULTIPLY_UNITS = filter.getUnitType().equalsIgnoreCase("COGS") ? " * po.unit_cost" : StringUtils.EMPTY;
                query = "SELECT tA.id AS asinId, po.vendor, tA.asin, tA.asin_title AS asinTitle,tT.client_account_name, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) AS acceptedOrders, " +
                        "ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)), 2) AS cutRate,tT.profitability AS profitability FROM #tempPOs tT " +
                        "INNER JOIN vc.fact_po_daily po ON po.link_clientaccount_asin_sk =tT.link_client_account_asin_sk INNER JOIN vc.dim_date dD ON dD.date_sk = po.date_sk INNER JOIN ams.t_asin tA ON " +
                        "tA.client_account_id =tT.clientaccount_bk AND tA.asin =tT.asin_bk INNER JOIN ams.t_asin_detail G ON G.asin_id = tA.id WHERE po.iscurrent = TRUE " +
                        "AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND tA.is_deleted = 'N' AND tA.is_active = 'Y' AND dD.date_sk BETWEEN :startDate AND :endDate %s %s " +
                        "GROUP BY tA.asin, tA.asin_title, tA.id, po.vendor,tT.client_account_name,tT.profitability ORDER BY 3 DESC;";
                query = String.format(query,
                        MULTIPLY_UNITS,
                        MULTIPLY_UNITS,
                        vendorCodeFilterSql,
                        generatePoNumberfilter(filter.getPoNumber()));
                break;

        }

        if(!requiresPONumberFilter)
        {
            if(filter.getInterval() == Interval.WEEKLY)
            {
                query = query.replace("vc.fact_po_daily","vc.fact_po_weekly");
            }
            else if(filter.getInterval() == Interval.MONTHLY)
            {
                query = query.replace("vc.fact_po_daily","vc.fact_po_monthly");
            }
        }

        stringBuilder.append(query);

        return stringBuilder.toString();
    }

    protected String generateTempTableSql(PoAndInventoryFilter filter, boolean shouldAppendSeparator){

        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinTypeId() != null ? requiresSegmentationFilters &&
                filter.getSegmentationFilters().stream().anyMatch(x ->
                        x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())) ? Boolean.FALSE : Boolean.TRUE : Boolean.FALSE;
        boolean requiresClientAccountFilter = filter.getClientAccountIds() != null;

        String separator = "!@#$%";

//        String obsoleteAsinOmissionSql = "AND NOT EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail asinSegDetail JOIN ams.t_asin_segmentation_value asinSegValue ON asinSegDetail.asin_segmentation_value_id = asinSegValue.id JOIN ams.t_asin_segmentation_type asinSegType ON asinSegValue.asin_segmentation_type_id = asinSegType.id JOIN ams.t_asin asin ON asinSegDetail.asin_id = asin.id WHERE asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' AND asinSegValue.is_active = 'Y' AND asinSegValue.is_deleted = 'N' AND asin.is_active = 'Y' AND asin.is_deleted = 'N' AND asinSegType.id = %d AND asin.asin = dimAsin.asin_bk AND asin.client_account_id = dimClientAccount.clientaccount_bk)";
//
//        String tempTableQuery = "DROP TABLE IF EXISTS #tempPOs; %s CREATE TABLE #tempPOs ( businessunit_sk CHAR(32) ENCODE ZSTD, client_sk CHAR(32) ENCODE ZSTD, countryregion CHAR(32) ENCODE ZSTD, asin_bk CHAR(32) ENCODE ZSTD, clientaccount_bk INTEGER ENCODE DELTA, link_client_account_asin_sk CHAR(32) ENCODE ZSTD, vendor_id INTEGER ENCODE DELTA, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL INTERLEAVED SORTKEY (vendor_id, client_sk, countryregion); %s INSERT INTO #tempPOs SELECT DISTINCT dimBusinessUnit.businessunit_sk, dimClient.client_sk, dimCountry.countryregion, dimAsin.asin_bk, dimClientAccount.clientaccount_bk, linkClientAccountAsin.link_clientaccount_asin_sk, clientAccount.vendor_id_old, clientAccount.name FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.link_clientaccount_asin linkClientAccountAsin ON linkClientAccountAsin.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkClientAccountAsin.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN vc.dim_asin dimAsin ON dimAsin.asin_sk = linkClientAccountAsin.asin_sk INNER JOIN ams.t_client client ON client.id = dimClient.client_bk INNER JOIN ams.t_asin tAsin ON tAsin.asin = dimAsin.asin_bk AND tAsin.client_account_id = dimClientAccount.clientaccount_bk AND tAsin.is_active = 'Y' AND tAsin.is_deleted = 'N' INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk %s WHERE dimBusinessUnit.businessunit_bk = %d %s AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND linkClientAccountAsin.isactive = TRUE AND dimClientAccount.isactive = TRUE AND dimAsin.isactive = TRUE AND client.is_active = 'Y' AND client.is_deleted = 'N' AND clientAccount.is_active = 'Y' %s %s %s; %s ANALYZE #tempPOs;";
//
//        if(requiresSegmentationFilters && filter.getObsoleteAsinTypeId() != null) {
//
//            filter.setSegmentationFilters(filter.getSegmentationFilters().stream().
//                    filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())).collect(Collectors.toList()));
//
//            requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
//        }

        String obsoleteAsinOmissionSql = " AND dim.fwcustomasinmetadata7 IS NULL";

        String tempTableQuery = "DROP TABLE IF EXISTS #tempPOs; %s CREATE TABLE #tempPOs ( businessunit_bk INTEGER ENCODE DELTA, link_client_account_asin_sk CHAR(32) ENCODE ZSTD, clientaccount_bk " +
                "INTEGER ENCODE DELTA, asin_bk CHAR(32) ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD, profitability VARCHAR(20) ENCODE ZSTD) DISTSTYLE ALL INTERLEAVED SORTKEY " +
                "(link_client_account_asin_sk, clientaccount_bk, asin_bk); %s INSERT INTO #tempPOs SELECT bu.businessunit_bk, lca.link_clientaccount_asin_sk, ca.clientaccount_bk, asn.asin_bk, " +
                "ca.clientaccountname, TPD.profitability FROM fw.populate_asin_segmentation_daily dim JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id JOIN vc.dim_clientaccount ca ON " +
                "ca.clientaccount_bk = dim.client_account_id JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin %s JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk AND " +
                "asn.asin_sk = lca.asin_sk %s WHERE asn.isactive = TRUE AND ca.isactive = TRUE AND bu.isactive = TRUE AND lca.isactive = TRUE AND bu.businessunit_bk = %d %s %s %s %s ; %s ANALYZE #tempPOs;";

        if(requiresSegmentationFilters && filter.getObsoleteAsinTypeId() != null) {

            filter.setSegmentationFilters(filter.getSegmentationFilters().stream().
                    filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())).collect(Collectors.toList()));

            requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        }

        String profitabilityJoin = filter.getRequiresProfitability() ? "\n JOIN ams.T_PRODUCT_DETAILS AS TPD ON dim.asin_id = TPD.asin_id" : "\n LEFT JOIN ams.T_PRODUCT_DETAILS AS TPD ON dim.asin_id = TPD.asin_id";

        String profitabilityFilter = filter.getRequiresProfitability() ? " AND LOWER(TPD.profitability) IN (:profitability) " : StringUtils.EMPTY;

//        final String SEGMENTED_ONLY_ASINS = requiresSegmentationFilters ? StringUtils.EMPTY : String.format("AND EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail A INNER JOIN ams.t_asin_segmentation_value B ON A.asin_segmentation_value_id = B.id INNER JOIN ams.t_asin_segmentation_type C ON B.asin_segmentation_type_id = C.id INNER JOIN ams.t_asin D ON A.asin_id = D.id WHERE C.business_unit_id = %d AND D.asin = dimAsin.asin_bk AND D.client_account_id = dimClientAccount.clientaccount_bk AND A.is_active = 'Y' AND A.is_deleted = 'N' AND B.is_active = 'Y' AND B.is_deleted = 'N' AND C.is_active = 'Y' AND C.is_deleted = 'N' AND D.is_active = 'Y' AND D.is_deleted = 'N')", filter.getBusinessUnitId());
//
//        tempTableQuery = String.format(tempTableQuery,
//                shouldAppendSeparator ? separator : StringUtils.EMPTY,
//                shouldAppendSeparator ? separator : StringUtils.EMPTY,
//                requiresSegmentationFilters ? generateSegmentationFiltersQuery(filter.getBusinessUnitId(), filter.getSegmentationFilters()) : StringUtils.EMPTY,
//                filter.getBusinessUnitId(),
//                requiresAsinFilter ? String.format("AND tAsin.id IN (%s)", filter.getAsinIds().stream().map(Objects::toString).collect(Collectors.joining(","))) : StringUtils.EMPTY,
//                filter.getClientAccountIds() != null && filter.getClientAccountIds().size() > 0 ? "AND clientAccount.id IN (" + StringUtils.join(filter.getClientAccountIds(), ',') + ")" : "",
//                SEGMENTED_ONLY_ASINS,
//                shouldOmitObsoleteAsins ? String.format(obsoleteAsinOmissionSql, filter.getObsoleteAsinTypeId()) : StringUtils.EMPTY,
//                shouldAppendSeparator ? separator : StringUtils.EMPTY);

        tempTableQuery = String.format(tempTableQuery,
                shouldAppendSeparator ? separator : StringUtils.EMPTY,
                shouldAppendSeparator ? separator : StringUtils.EMPTY, profitabilityJoin,
                requiresSegmentationFilters ? generateSegmentationFiltersQueryPOGraph(filter.getBusinessUnitId(), filter.getSegmentationFilters()) : StringUtils.EMPTY,
                filter.getBusinessUnitId(),
                requiresAsinFilter ? " AND dim.asin_id IN (:asinIds)" : StringUtils.EMPTY,
                requiresClientAccountFilter ? " AND ca.clientaccount_bk IN (:clientAccountIds)" : StringUtils.EMPTY,
                shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql : StringUtils.EMPTY, profitabilityFilter,
                shouldAppendSeparator ? separator : StringUtils.EMPTY);

        return tempTableQuery;
    }

    public String generateSegmentationFiltersQueryPOGraph(Long businessUnitId,
                                                    List<TypeValueFilter> segmentationFilters) {
        final String SEGMENTATION_FILTER_QUERY = "\nSELECT A_%d.asinId FROM ams.vw_asin_segmentation A_%d WHERE A_%d.business_unit_id = %d AND A_%d.segmentation_type_id = %d AND A_%d.segmentation_value_id IN (%s)\n";

        int index = 0;
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(SEGMENTATION_FILTER_QUERY
                .replaceFirst("%d", Integer.toString(index))
                .replaceFirst("%d", Integer.toString(index))
                .replaceFirst("%d", Integer.toString(index))
                .replaceFirst("%d", businessUnitId.toString())
                .replaceFirst("%d", Integer.toString(index))
                .replaceFirst("%d", segmentationFilters.get(index).getSegmentationTypeId().toString())
                .replaceFirst("%d", Integer.toString(index))
                .replaceFirst("%s", StringUtils.join(segmentationFilters.get(index).getSegmentationValues(), ",")));

        index++;
        for (; index < segmentationFilters.size(); index++) {
            stringBuilder.append("\n INTERSECT \n");
            stringBuilder.append(SEGMENTATION_FILTER_QUERY
                    .replaceFirst("%d", Integer.toString(index))
                    .replaceFirst("%d", Integer.toString(index))
                    .replaceFirst("%d", Integer.toString(index))
                    .replaceFirst("%d", businessUnitId.toString())
                    .replaceFirst("%d", Integer.toString(index))
                    .replaceFirst("%d", segmentationFilters.get(index).getSegmentationTypeId().toString())
                    .replaceFirst("%d", Integer.toString(index))
                    .replaceFirst("%s", StringUtils.join(segmentationFilters.get(index).getSegmentationValues(), ",")));

        }

        return String.format(
                "\nINNER JOIN ( \n%s\n ) AS SEGMENTATION_FILTERS ON dim.asin_id = SEGMENTATION_FILTERS.asinId\n",
                stringBuilder.toString());
    }

    public String generateSegmentationFiltersQuery(Long businessUnitId,
                                                    List<TypeValueFilter> segmentationFilters) {
        final int[] aliasCtr = { 0 };

        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append(
                "\nSELECT DISTINCT tA.asin,tA.client_account_id FROM ams.t_asin_segmentation_detail A_0 INNER JOIN ams.t_asin_segmentation_value asv ON A_0.ASIN_SEGMENTATION_VALUE_ID =asv.ID AND " +
                        "A_0.IS_DELETED = 'N' AND A_0.IS_ACTIVE = 'Y' AND asv.IS_DELETED = 'N' AND asv.IS_ACTIVE = 'Y' AND asv.ID IN (:segmentationValues0) INNER JOIN ams.t_asin_segmentation_type segType " +
                        "ON asv.ASIN_SEGMENTATION_TYPE_ID =segType.ID AND segType.IS_DELETED = 'N' AND segType.IS_ACTIVE = 'Y' AND segType.ID = :segmentationTypeId0 AND segType.BUSINESS_UNIT_ID = :businessUnitId INNER JOIN ams.t_asin tA ON A_0.asin_id =tA.ID AND " +
                        "tA.is_active = 'Y' and tA.is_deleted = 'N'\n");

        segmentationFilters.subList(1, segmentationFilters.size()).forEach(filter -> {

            aliasCtr[0]++;

            stringBuilder.append("\n INNER JOIN ( \n");

            stringBuilder.append("\nSELECT A_"+aliasCtr[0]+".asin_id FROM ams.t_asin_segmentation_detail A_"+aliasCtr[0]+" INNER JOIN ams.t_asin_segmentation_value asv ON A_"+aliasCtr[0]+".ASIN_SEGMENTATION_VALUE_ID = asv.ID AND " +
                    "A_"+aliasCtr[0]+".IS_DELETED = 'N' AND A_"+aliasCtr[0]+".IS_ACTIVE = 'Y' AND asv.IS_DELETED = 'N' AND asv.IS_ACTIVE = 'Y' AND asv.ID IN (:segmentationValues"+aliasCtr[0]+") INNER JOIN ams.t_asin_segmentation_type segType ON asv.ASIN_SEGMENTATION_TYPE_ID = segType.ID " +
                    "AND segType.IS_DELETED = 'N' AND segType.IS_ACTIVE = 'Y' AND segType.ID = :segmentationTypeId"+aliasCtr[0]+" AND segType.BUSINESS_UNIT_ID = :businessUnitId\n");

            if(aliasCtr[0] == 1) {
                stringBuilder.append(") AS A_"+aliasCtr[0]+" ON A_"+aliasCtr[0]+".ASIN_ID = tA.Id");
            }
            else {
                stringBuilder.append(") AS A_"+aliasCtr[0]+" ON A_"+aliasCtr[0]+".ASIN_ID = A_"+(aliasCtr[0]-1)+".ASIN_ID");
            }
        });

        return String.format(
                "\nINNER JOIN ( \n%s\n ) AS SEGMENTATION_FILTERS ON SEGMENTATION_FILTERS.asin = dimAsin.asin_bk AND SEGMENTATION_FILTERS.client_account_id = dimClientAccount.clientaccount_bk\n",
                stringBuilder.toString());
    }

    private String generatePoNumberfilter(String poNumbers)
    {
        if(poNumbers != null && !poNumbers.isEmpty())
        {
            String PofilterQuery = " AND po.ponumber IN(:poNumbers)";
            return PofilterQuery;
        }
        else
        {
            return StringUtils.EMPTY;
        }
    }

    @Override
    public PoIssuesModel findAllPoIssues(PoAndInventoryFilter filter) {

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("profitability", filter.getProfitability());
        params.addValue("businessUnitId", filter.getBusinessUnitId());
        params.addValue("asinIds", filter.getAsinIds());
        params.addValue("startDate", filter.getStartDate());
        params.addValue("endDate", filter.getEndDate());

        final int[] aliasCounter = { 0 };
        if(filter.getSegmentationFilters() !=null) {
            filter.getSegmentationFilters().forEach(segmentationFilter -> {
                params.addValue("segmentationValues" + aliasCounter[0], new HashSet<Long>(segmentationFilter.getSegmentationValues()));
                params.addValue("segmentationTypeId" + aliasCounter[0], segmentationFilter.getSegmentationTypeId());
                aliasCounter[0]++;
            });
        }

        String query = findAllPoIssuesGetQuery(filter);
        PoIssuesModel poIssuesModel = new PoIssuesModel();
        List<Map<String, Object>> countRows = redshiftTemplate.queryForList(query,params);
        countRows.forEach(map -> {
            String changeType = (String) map.get("changetype");
            switch (changeType) {
                case "Master ID":
                    poIssuesModel.setGtin((Long) map.get("statuscount"));
                    break;
                case "UPC":
                    poIssuesModel.setUpc((Long) map.get("statuscount"));
                    break;
                case "Model Number":
                    poIssuesModel.setModelNumber((Long) map.get("statuscount"));
                    break;
                case "Client Ordering Status":
                    poIssuesModel.setClientOrderingStatus((Long) map.get("statuscount"));
                    break;
                case "Case Pack Size":
                    poIssuesModel.setCasePackSize((Long) map.get("statuscount"));
                    break;
                case "Cost Price Case":
                    poIssuesModel.setCostPriceCase((Long) map.get("statuscount"));
                    break;
            }
        });

        return poIssuesModel;
    }

	@Override
	public List<String> getAllPoNumbers(PoAndInventoryFilter filter) {

        List<String> results = new ArrayList<>();

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("clientAccountIds", filter.getClientAccountIds());
        params.addValue("businessUnitId", filter.getBusinessUnitId());
        params.addValue("poNumber", '%'+filter.getPoNumber()+'%');

     String query = getAllPoNumbersQuery(filter);

        redshiftTemplate.queryForList(query,params).forEach(x ->
                results.add((String) x.getOrDefault("po", null)));

        return results;
	}

    @Override
    public Boolean checkPoApiDataInfo(PoAndInventoryFilter filter) {
        Boolean results = Boolean.FALSE;

        String query = fetchPoApiInfo(filter);

        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("clientAccountIds", filter.getClientAccountIds());
        params.addValue("businessUnitId", filter.getBusinessUnitId());

        SqlRowSet resultSet = redshiftTemplate.queryForRowSet(query,params);
        if(resultSet.next()){
            BigDecimal records = resultSet.getBigDecimal("totalCount");
            results = BigDecimal.ZERO.compareTo(records) == 0? Boolean.FALSE : Boolean.TRUE;
        }

        return results;
    }

    private LocalDate getNormalizedStartDate(String dateToNormalize, Interval interval){
        LocalDate date = LocalDate.parse(dateToNormalize, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 1L) :
               interval == Interval.MONTHLY ? date.withDayOfMonth(1) :
               interval == Interval.DAILY ? date : LocalDate.now();
    }
    
    private LocalDate getNormalizedEndDate(String dateToNormalize, Interval interval) {
        LocalDate date = LocalDate.parse(dateToNormalize, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 7L) :
               interval == Interval.MONTHLY ? date.withDayOfMonth(date.lengthOfMonth()) :
               interval == Interval.DAILY ? date : LocalDate.now();
    }
    
	private String getShippedUnitsLeftJoinWeekly(String clientCategory,
			Boolean isAsinQuery) {

		return String.format(
				"SELECT dd.fulldate date_sk, sum(cogs.shippedunits) shippedunits, %s from vc.fact_%s_weekly cogs join #tempPOsGrid tmp on tmp.asin_sk = cogs.asin_sk and tmp.clientaccount_sk = " +
                        "cogs.clientaccount_sk %s join ams.dimdate dd on dd.weekofmonth = cogs.date_sk where cogs.date_sk between :startDate and :endDate AND cogs.iscurrent = true%s group by dd.fulldate, %s",
				isAsinQuery ? "cogs.asin_sk" : "segmentation_label, segmentation_value",
				clientCategory.equals("PREMIUM") ? "arap_api_salesdiagnostic_shippedcogs"
						: "arab_api_salesdiagnostic_shippedunits",
				isAsinQuery ? "" : "INNER JOIN #tempAsinSegmentation tas on tas.asin_id = tmp.asinId",
                " AND cogs.sellingprogramname = :sellingProgramName",
				isAsinQuery ? "cogs.asin_sk" : "tas.segmentation_label, tas.segmentation_value");
	}

    private static String BuildQueryWhereClause(List<Long> asinIds, String startDate,
                                                String endDate, String segmentStatus, String profitabilityClause) {

        String whereClause = "";
        String changeDateClause = "";
        whereClause = " WHERE asbl.BUSINESS_UNIT_ID = :businessUnitId";

        if (asinIds != null && !asinIds.isEmpty()) {
            whereClause += " AND asbl.asinid IN (:asinIds) ";
        }

        if (StringUtils.isNotBlank(startDate) && StringUtils.isNotBlank(endDate)) {
            changeDateClause = "BETWEEN :startDate AND :endDate";
            whereClause = String.format(" %s AND CAST(A.download_date AS DATE) %s ", whereClause, changeDateClause);
        }

        if (segmentStatus != null && segmentStatus.equals("UNSEGMENTED")) {
            whereClause += " AND asbl.segmentation_type_id is null and asbl.segmentation_value_id is null";
        } else if (segmentStatus != null && segmentStatus.equals("SEGMENTED")) {
            whereClause += " AND asbl.segmentation_type_id is not null and asbl.segmentation_value_id is not null";
        }

        whereClause += " AND B.isactive = true" + profitabilityClause;

        return whereClause;
    }

	private String getShippedUnitsLeftJoinMonthly(String clientCategory,
			Boolean isAsinQuery) {

		return String.format(
				"SELECT dd.fulldate date_sk ,sum(cogs.shippedunits) shippedunits , %s FROM vc.fact_%s_monthly cogs JOIN #tempPOsGrid tmp ON tmp.asin_sk = cogs.asin_sk AND tmp.clientaccount_sk = " +
                        "cogs.clientaccount_sk %s JOIN ams.dimdate dd ON dd.datekey = cogs.date_sk WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.iscurrent = true%s GROUP BY dd.fulldate, %s ",
				isAsinQuery ? "cogs.asin_sk" : "tas.segmentation_label, tas.segmentation_value",
				clientCategory.equals("PREMIUM") ? "arap_api_salesdiagnostic_shippedcogs"
						: "arab_api_salesdiagnostic_shippedunits",
				isAsinQuery ? "" : "INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId",
				" AND cogs.sellingprogramname = :sellingProgramName",
				isAsinQuery ? "cogs.asin_sk" : "tas.segmentation_label, tas.segmentation_value");
	}

    private String getShippedUnitsLeftJoinDaily(String clientCategory,
                                                  Boolean isAsinQuery) {

        return String.format(
                "SELECT dd.fulldate date_sk ,sum(cogs.shippedunits) shippedunits , %s FROM vc.fact_%s_daily cogs JOIN #tempPOsGrid tmp ON tmp.asin_sk = cogs.asin_sk AND tmp.clientaccount_sk = cogs.clientaccount_sk" +
                        " %s JOIN ams.dimdate dd ON dd.datekey = cogs.date_sk WHERE cogs.date_sk BETWEEN :startDate AND :endDate AND cogs.iscurrent = true%s GROUP BY dd.fulldate, %s ",
                isAsinQuery ? "cogs.asin_sk" : "tas.segmentation_label, tas.segmentation_value",
                clientCategory.equals("PREMIUM") ? "arap_api_salesdiagnostic_shippedcogs"
                        : "arab_api_salesdiagnostic_shippedunits",
                isAsinQuery ? "" : "INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId",
                " AND cogs.sellingprogramname = :sellingProgramName",
                isAsinQuery ? "cogs.asin_sk" : "tas.segmentation_label, tas.segmentation_value");
    }

	public String getMaxDatesQuery() {

        String makeQuery =
                "SELECT 'Monthly' AS interval ,trunc(MAX(dimDate.firstdayofmonth)) AS MAX_DATE ,trunc(MAX(fpm.po_monthly_sldts)) AS MAX_REFRESH_DATE FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN (select clientaccount_sk, max(date_sk) AS date_sk, max(po_monthly_sldts) AS po_monthly_sldts from vc.fact_po_monthly where iscurrent = true group by clientaccount_sk) fpm on fpm.clientaccount_sk = dimClientAccount.clientaccount_sk INNER JOIN vc.dim_date dimDate ON fpm.date_sk = dimDate.date_sk WHERE dimBusinessUnit.businessunit_bk = :businessUnitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND dimClientAccount.isactive = TRUE AND clientAccount.is_active = 'Y'\n" +
                        "\n" +
                        "union all\n" +
                        "\n" +
                        "SELECT 'Weekly' AS interval ,trunc(MAX(dimDate.firstdayofweek)) AS MAX_DATE ,trunc(MAX(fpw.po_weekly_sldts)) AS MAX_REFRESH_DATE FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN (select clientaccount_sk, max(date_sk) AS date_sk, max(po_weekly_sldts) AS po_weekly_sldts from vc.fact_po_weekly where iscurrent = true group by clientaccount_sk) fpw on fpw.clientaccount_sk = dimClientAccount.clientaccount_sk INNER JOIN vc.dim_date dimDate ON fpw.date_sk = dimDate.date_sk WHERE dimBusinessUnit.businessunit_bk = :businessUnitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND dimClientAccount.isactive = TRUE AND clientAccount.is_active = 'Y'\n" +
                        "\n" +
                        "union all\n" +
                        "\n" +
                        "SELECT'Daily' AS interval ,trunc(MAX(dimDate.date)) AS MAX_DATE ,trunc(MAX(fpd.po_daily_sldts)) AS MAX_REFRESH_DATE FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN (select clientaccount_sk, max(date_sk) AS date_sk, max(po_daily_sldts) AS po_daily_sldts from vc.fact_po_daily where iscurrent = true group by clientaccount_sk) fpd on fpd.clientaccount_sk = dimClientAccount.clientaccount_sk INNER JOIN vc.dim_date dimDate ON fpd.date_sk = dimDate.date_sk WHERE dimBusinessUnit.businessunit_bk = :businessUnitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND dimClientAccount.isactive = TRUE AND clientAccount.is_active = 'Y';\n";

        return makeQuery;
    }

	public String generatePOGridTempTableQuery(PoAndInventoryFilter filter){

        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        boolean requiresAsinFilter = filter.getAsinIds() != null && !filter.getAsinIds().isEmpty();
        boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinTypeId() != null ? requiresSegmentationFilters &&
                filter.getSegmentationFilters().stream().anyMatch(x ->
                        x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())) ? Boolean.FALSE : Boolean.TRUE : Boolean.FALSE;

        String obsoleteAsinOmissionSql = "AND NOT EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail asinSegDetail JOIN ams.t_asin_segmentation_value asinSegValue ON asinSegDetail.asin_segmentation_value_id " +
                "= asinSegValue.id JOIN ams.t_asin_segmentation_type asinSegType ON asinSegValue.asin_segmentation_type_id = asinSegType.id JOIN ams.t_asin asin ON asinSegDetail.asin_id = asin.id " +
                "WHERE asinSegDetail.is_active = 'Y' AND asinSegDetail.is_deleted = 'N' AND asinSegType.is_active = 'Y' AND asinSegType.is_deleted = 'N' AND asinSegValue.is_active = 'Y' " +
                "AND asinSegValue.is_deleted = 'N' AND asin.is_active = 'Y' AND asin.is_deleted = 'N' AND asinSegType.id = :asinSegTypeId AND asin.asin = dimAsin.asin_bk " +
                "AND asin.client_account_id = dimClientAccount.clientaccount_bk)";

        if(requiresSegmentationFilters && filter.getObsoleteAsinTypeId() != null) {

            filter.setSegmentationFilters(filter.getSegmentationFilters().stream().
                    filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())).collect(Collectors.toList()));

            requiresSegmentationFilters = filter.getSegmentationFilters() != null && !filter.getSegmentationFilters().isEmpty();
        }

        final String SEGMENTED_ONLY_SQL = requiresSegmentationFilters ? StringUtils.EMPTY : "AND EXISTS(SELECT 1 FROM ams.t_asin_segmentation_detail A INNER JOIN ams.t_asin_segmentation_value B " +
                "ON A.asin_segmentation_value_id = B.id INNER JOIN ams.t_asin_segmentation_type C ON B.asin_segmentation_type_id = C.id WHERE C.business_unit_id = :businessUnitId AND tAsin.id = A.asin_id AND " +
                "A.is_active = 'Y' AND A.is_deleted = 'N' AND B.is_active = 'Y' AND B.is_deleted = 'N' AND C.is_active = 'Y' AND C.is_deleted = 'N')";

        String profitabilityJoin = filter.getRequiresProfitability() ? "\n JOIN ams.T_PRODUCT_DETAILS AS TPD ON tAsin.id = TPD.asin_id" : StringUtils.EMPTY;

        String profitabilityFilter = filter.getRequiresProfitability() ? "AND TPD.profitability in (:profitability)" : StringUtils.EMPTY;

       return String.format(
               "DROP TABLE IF EXISTS #tempPOsGrid; CREATE TABLE #tempPOsGrid ( client_sk CHAR(32) ENCODE ZSTD, countryregion CHAR(32) ENCODE ZSTD, asinId INTEGER ENCODE DELTA, asin_sk CHAR(32) ENCODE ZSTD, " +
                       "asin_bk CHAR(32) ENCODE ZSTD, asin_title VARCHAR(1000) ENCODE ZSTD, product_image VARCHAR(1000) ENCODE ZSTD, vendor_id INTEGER ENCODE DELTA, clientaccount_sk CHAR(32), link_client_account_asin_sk char(32) " +
                       "ENCODE ZSTD, client_account_name VARCHAR(150) ENCODE ZSTD ) DISTSTYLE ALL INTERLEAVED SORTKEY (vendor_id, client_sk, countryregion, asinId); INSERT INTO #tempPOsGrid SELECT DISTINCT dimClient.client_sk, " +
                       "dimCountry.countryregion, tAsin.id asinId, dimAsin.asin_sk, dimAsin.asin_bk, tAsin.asin_title, tAsin.product_image, clientAccount.vendor_id_old vendor_id, dimClientAccount.clientaccount_sk, " +
                       "link_clientaccount_asin_sk, clientAccount.name FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk INNER JOIN vc.dim_country " +
                       "dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk " +
                       "INNER JOIN vc.link_clientaccount_asin linkClientAccountAsin ON linkClientAccountAsin.clientaccount_sk = linkBusinessUnitClientAccount.clientaccount_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON " +
                       "dimClientAccount.clientaccount_sk = linkClientAccountAsin.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN " +
                       "vc.dim_asin dimAsin ON dimAsin.asin_sk = linkClientAccountAsin.asin_sk INNER JOIN ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN ams.t_asin tAsin ON " +
                       "tAsin.asin = dimAsin.asin_bk AND tAsin.client_account_id = dimClientAccount.clientaccount_bk %s %s WHERE dimBusinessUnit.businessunit_bk = :businessUnitId AND dimBusinessUnit.isactive = TRUE AND " +
                       "dimClient.isactive = TRUE AND linkClientAccountAsin.isactive = TRUE AND dimClientAccount.isactive = TRUE AND dimAsin.isactive = TRUE AND clientAccount.is_active = 'Y' AND " +
                       "tAsin.is_active = 'Y' AND tAsin.is_deleted = 'N' %s %s %s %s %s; ANALYZE #tempPOsGrid;",

               profitabilityJoin,
                requiresSegmentationFilters
                        ? generateSegmentationFiltersQuery(filter.getBusinessUnitId(), filter.getSegmentationFilters())
                        : StringUtils.EMPTY,
               filter.getClientAccountIds() != null && filter.getClientAccountIds().size() > 0 ? "AND clientAccount.id IN (:clientAccountIds)" : StringUtils.EMPTY,
               requiresAsinFilter
               ? "AND tAsin.id IN (:asinIds)"
                        : StringUtils.EMPTY,
               shouldOmitObsoleteAsins ? obsoleteAsinOmissionSql
                        : StringUtils.EMPTY,
                SEGMENTED_ONLY_SQL, profitabilityFilter);
    }

    public String generatePOGridSegmentationTempTableQuery(PoAndInventoryFilter filter){
        String profitabilityJoin = filter.getRequiresProfitability() ? "\n JOIN ams.T_PRODUCT_DETAILS AS TPD ON D.id = TPD.asin_id" : StringUtils.EMPTY;

        String profitabilityFilter = filter.getRequiresProfitability() ? "AND TPD.profitability in (:profitability)" : StringUtils.EMPTY;

        return String.format(
                "DROP TABLE IF EXISTS #tempAsinSegmentation; " +
                        "CREATE TABLE #tempAsinSegmentation ( client_account_id Bigint ENCODE DELTA ,asin_id Bigint ENCODE DELTA ,segmentation_label VARCHAR(450) ENCODE ZSTD ,segmentation_value VARCHAR(450) ENCODE ZSTD ) DISTSTYLE ALL INTERLEAVED SORTKEY ( client_account_id ,asin_id ); " +
                        "INSERT INTO #tempAsinSegmentation SELECT DISTINCT D.client_account_id ,A_0.asin_id ,C.segmentation_label ,B.segmentation_value FROM ams.t_asin_segmentation_detail A_0 INNER JOIN ams.t_asin_segmentation_value B ON A_0.ASIN_SEGMENTATION_VALUE_ID = B.ID AND A_0.IS_DELETED = 'N' AND A_0.IS_ACTIVE = 'Y' AND B.IS_DELETED = 'N' AND B.IS_ACTIVE = 'Y' INNER JOIN ams.t_asin_segmentation_type C ON B.ASIN_SEGMENTATION_TYPE_ID = C.ID AND C.IS_DELETED = 'N' AND C.IS_ACTIVE = 'Y' AND C.BUSINESS_UNIT_ID = :businessUnitId INNER JOIN ams.t_asin D ON A_0.asin_id = D.ID AND D.is_active = 'Y' AND D.is_deleted = 'N' %s WHERE C.segmentation_label IN (:groupByField) %s;ANALYZE #tempAsinSegmentation;",
                profitabilityJoin, profitabilityFilter);
    }

    public String getAllPoNumbersQuery(PoAndInventoryFilter filter) {

        String query = "SELECT pod.ponumber AS po FROM vc.fact_po_daily pod INNER JOIN vc.dim_clientaccount dc ON dc.clientaccount_sk = pod.clientaccount_sk INNER JOIN vc.link_businessunit_clientaccount lbc " +
                "ON lbc.clientaccount_sk = dc.clientaccount_sk INNER JOIN vc.dim_businessunit bu ON bu.businessunit_sk = lbc.businessunit_sk AND bu.client_sk = dc.client_sk AND bu.country_sk = dc.country_sk " +
                "WHERE bu.businessunit_bk = :businessUnitId AND pod.iscurrent = 'Y' AND dc.isactive = 'Y' AND bu.isactive = 'Y' AND pod.ponumber ILIKE :poNumber  %s GROUP BY pod.ponumber;";

        if (filter.getClientAccountIds() != null &&  filter.getClientAccountIds().size() > 0) {

            String addClientAccountIds = "AND dc.clientaccount_bk IN (:clientAccountIds)";

            return String.format(query, addClientAccountIds);
        } else {

            return String.format(query, "");
        }
    }

    public String getDistinctVendorCodesQuery(PoAndInventoryFilter filter) {

        String query = "SELECT summary.vendor AS VENDOR_CODE FROM vc.dim_businessunit dimBusinessUnit INNER JOIN vc.dim_client dimClient ON dimBusinessUnit.client_sk = dimClient.client_sk " +
                "INNER JOIN vc.dim_country dimCountry ON dimBusinessUnit.country_sk = dimCountry.country_sk INNER JOIN vc.link_businessunit_clientaccount linkBusinessUnitClientAccount ON " +
                "linkBusinessUnitClientAccount.businessunit_sk = dimBusinessUnit.businessunit_sk INNER JOIN vc.dim_clientaccount dimClientAccount ON dimClientAccount.clientaccount_sk = " +
                "linkBusinessUnitClientAccount.clientaccount_sk AND dimBusinessUnit.client_sk = dimClientAccount.client_sk AND dimBusinessUnit.country_sk = dimClientAccount.country_sk INNER JOIN " +
                "ams.t_client_account clientAccount ON clientAccount.id = dimClientAccount.clientaccount_bk INNER JOIN vc.fact_po_daily summary ON summary.clientaccount_sk = dimClientAccount.clientaccount_sk " +
                "WHERE dimBusinessUnit.businessunit_bk = :businessunitId AND dimBusinessUnit.isactive = TRUE AND dimClient.isactive = TRUE AND dimClientAccount.isactive = TRUE AND" +
                " clientAccount.is_active = 'Y' AND summary.iscurrent = 'Y' %s GROUP BY summary.vendor;";

        if (filter.getClientAccountIds() != null && filter.getClientAccountIds().size() > 0) {

            String clientAccountIds = StringUtils.join(filter.getClientAccountIds(), ',');

            String addClientAccountIds = "AND clientAccount.id IN (:clientAccountIds)";

            return String.format(query, addClientAccountIds);
        } else {

        return String.format(query,  "");

        }
    }

    public String getPurchaseOrdersGridQuery(PoAndInventoryFilter filter, String selectString, String unhealthyUnits, String shippedUnits,
                                                String unhealthInventoryLeftJoin, String shippedUnitsLeftJoin){
        String query = StringUtils.EMPTY;
        String vendorCodeFilterSql = StringUtils.EMPTY;
        String orderbyAttribute = "1";
        String priorityAsinSelection = "";
        boolean priorityAsinRequired = selectString.contains("priorityAsin");
        boolean requiresVendorCodeFilter = filter.getVendorCodes() != null && !filter.getVendorCodes().isEmpty();

        String priorityAsinJoin = !priorityAsinRequired ? "" : " LEFT JOIN ams.t_asin_segmentation_detail asinSeg ON main.asinId = asinSeg.asin_id AND asinSeg.asin_segmentation_value_id = :priorityAsinSegmentId " +
                "AND asinSeg.is_active = 'Y' AND asinSeg.is_deleted = 'N'";

        String groupByPriorityAsin = "";
        if(priorityAsinRequired)
        {
            priorityAsinSelection = ", CASE WHEN asinSeg.id IS NULL THEN FALSE ELSE TRUE END AS priorityAsin ";
            groupByPriorityAsin = ", asinSeg.id";
        }

        if(filter.getPagingAttributes().getOrderAttribute() != null && filter.getPagingAttributes().getOrderAttribute().length() > 0 && !filter.getPagingAttributes().getOrderAttribute().equalsIgnoreCase(filter.getGroupByField()))
        {
            switch (filter.getPagingAttributes().getOrderAttribute()) {
                case "Rejected PO %":
                    orderbyAttribute = "rejectedPoPercentage";
                    break;
                case "PO $ Rejected":
                    orderbyAttribute = "POAmountRejected";
                    break;
                case "Units Shipped":
                    orderbyAttribute = "shippedunits";
                    break;
                case "Unhealthy Inventory":
                    orderbyAttribute = "unhealthyInventory";
                    break;
                case "Priority ASIN":
                    orderbyAttribute = "priorityAsin";
                    break;
                case "DATE":
                    orderbyAttribute = "lastOrderedOnDate";
                    break;
                case "Date":
                    orderbyAttribute = "lastOrderedOnDate";
                    break;

                default:
                    orderbyAttribute = filter.getPagingAttributes().getOrderAttribute();
                    break;
            }
        }

        if(filter.getPagingAttributes().getOrderAttribute() == null)
            filter.getPagingAttributes().setOrderAttribute("asinId");

        if(filter.getPagingAttributes().getOrderAscending() == null)
            filter.getPagingAttributes().setOrderAscending(Boolean.FALSE);

        Integer limit = filter.getPagingAttributes().getPageSize();
        Integer offset = (filter.getPagingAttributes().getPage() - 1) * limit;

        if(requiresVendorCodeFilter)
            vendorCodeFilterSql = "AND po.vendor IN (:vendorCodes)";

        boolean requiresPONumberFilter = filter.getPoNumber() != null && !filter.getPoNumber().isEmpty();

        if (filter.getGroupByField().equals("ASIN")) {
            if(filter.getPagingAttributes().getOrderAttribute() != null && filter.getPagingAttributes().getOrderAttribute().length() > 0 && filter.getPagingAttributes().getOrderAttribute().equalsIgnoreCase(filter.getGroupByField()))
            {
                orderbyAttribute = "MAIN.asin_bk";
            }
            query = "SELECT result.totalCount, result.asin_bk, result.asinId,result.lastOrderedOnDate %s FROM ( SELECT COUNT(*) OVER ( PARTITION BY 1 ) totalCount,main.asin_bk ,main.asinId,main.lastOrderedOnDate," +
                    "sum(main.submittedOrders) Submitted,sum(main.quantity_received) Received,sum(main.acceptedOrders) Accepted,sum(main.total_quantity) total_quantity, ((sum(main.submittedOrders) - " +
                    "sum(main.acceptedOrders)) ::NUMERIC(18, 6)/ nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage ,(sum( main.POAmountRejected)) POAmountRejected %s %s %s FROM ( " +
                    "SELECT poSummary.asin_bk,poSummary.asin_sk,poSummary.asinId, poSummary.submittedOrders, poSummary.acceptedOrders , poSummary.ordered_on AS lastOrderedOnDate,poSummary.total_quantity,poSummary.quantity_received,poSummary.POAmountRejected FROM ( SELECT temp.asin_bk, " +
                    "temp.asin_sk, temp.asinId , DATE (to_char(po.date_sk, '99999999')) AS ordered_on, SUM( po.quantity_submitted)AS submittedOrders, SUM( po.quantity_accepted) AS acceptedOrders, " +
                    "SUM( po.total_quantity) AS total_quantity, SUM( po.quantity_received) quantity_received, ((SUM( po.quantity_submitted) - SUM( po.quantity_accepted) - SUM( po.quantity_received)) * " +
                    "max( po.unit_cost)) POAmountRejected FROM #tempPOsGrid temp INNER JOIN vc.fact_po_daily po ON po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = TRUE AND " +
                    "po.STATUS IN ( 'Submitted', 'Closed', 'Confirmed', 'Open' ) AND po.date_sk BETWEEN :startDate AND :endDate %s %s GROUP BY " +
                    "temp.asinId,temp.asin_bk,temp.asin_sk, po.date_sk ) poSummary) MAIN %s %s %s GROUP BY MAIN.lastOrderedOnDate,MAIN.asinId,MAIN.asin_bk %s ORDER BY %s %s NULLS LAST LIMIT %d OFFSET %d ) result;";

            query = String.format(query,
                    selectString,
                    priorityAsinSelection,
                    unhealthyUnits,
                    shippedUnits,
                    vendorCodeFilterSql,
                    generatePoNumberfilter(filter.getPoNumber()),
                    priorityAsinJoin,
                    unhealthInventoryLeftJoin,
                    shippedUnitsLeftJoin,
                    groupByPriorityAsin,
                    orderbyAttribute,
                    filter.getPagingAttributes().getOrderAscending() ? "ASC" : "DESC",
                    limit,
                    offset);
        } else {
            if(filter.getPagingAttributes().getOrderAttribute() != null && filter.getPagingAttributes().getOrderAttribute().length() > 0 && filter.getPagingAttributes().getOrderAttribute().equalsIgnoreCase(filter.getGroupByField()))
            {
                orderbyAttribute = "segmentation_value";
            }
            selectString = selectString.replace(", result.priorityAsin", "");
            query = "SELECT result.totalCount, result.segmentation_label ,result.segmentation_value ,result.lastOrderedOnDate %s FROM ( SELECT COUNT(*) OVER (PARTITION BY 1) totalCount ,tas.segmentation_label ," +
                    "tas.segmentation_value ,main.lastOrderedOnDate ,sum(main.submittedOrders) Submitted ,sum(main.quantity_received) Received ,sum(main.acceptedOrders) Accepted ,sum(main.total_quantity) " +
                    "total_quantity ,((sum(main.submittedOrders) - sum(main.acceptedOrders))::NUMERIC(18, 6) / nullif(sum(main.submittedOrders), 0) * 100) rejectedPoPercentage, ((SUM(main.submittedOrders) - " +
                    "SUM(main.acceptedOrders) - SUM(main.quantity_received)) * max(main.unit_cost)) POAmountRejected %s %s FROM ( SELECT poSummary.asinId ,poSummary.submittedOrders ,poSummary.acceptedOrders ,poSummary.ordered_on AS " +
                    "lastOrderedOnDate ,poSummary.total_quantity, poSummary.quantity_received, poSummary.unit_cost FROM ( SELECT temp.asinId , date(to_char(po.date_sk,'99999999')) AS ordered_on ,SUM(po.quantity_submitted) AS " +
                    "submittedOrders ,SUM(po.quantity_accepted) AS acceptedOrders ,SUM(po.total_quantity) AS total_quantity ,SUM(po.quantity_received) quantity_received, max(po.unit_cost) unit_cost FROM " +
                    "#tempPOsGrid temp INNER JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk WHERE po.iscurrent = true AND po.STATUS IN ( 'Submitted' ,'Closed' ,'Confirmed', 'Open' ) " +
                    "AND po.date_sk BETWEEN :startDate AND :endDate %s %s GROUP BY temp.asinId, po.date_sk ) poSummary ) main INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = main.asinId %s %s GROUP BY main.lastOrderedOnDate ," +
                    "tas.segmentation_label ,tas.segmentation_value ORDER BY %s %s NULLS LAST LIMIT %d OFFSET %d ) result;";
            query = String.format(query,
                    selectString,
                    unhealthyUnits,
                    shippedUnits,
                    vendorCodeFilterSql,
                    generatePoNumberfilter(filter.getPoNumber()),
                    unhealthInventoryLeftJoin,
                    shippedUnitsLeftJoin,
                    orderbyAttribute.equalsIgnoreCase("lastOrderedOnDate") ? orderbyAttribute+",segmentation_value":orderbyAttribute,
                    filter.getPagingAttributes().getOrderAscending() ? "ASC" : "DESC",
                    limit,
                    offset);
        }

        if(!requiresPONumberFilter)
        {
            if(filter.getInterval() == Interval.WEEKLY)
            {
                query = query.replace("vc.fact_po_daily","vc.fact_po_weekly");
            }
            else if(filter.getInterval() == Interval.MONTHLY)
            {
                query = query.replace("vc.fact_po_daily","vc.fact_po_monthly");
            }
        }

        return query;
    }

    public String getUnhealthyInventoryLeftJoinQuery(PoAndInventoryFilter filter, Boolean unhealthInventoryRequired){

        String unhealthInventoryLeftJoin = "";



        if(unhealthInventoryRequired)
        {
            if(filter.getInterval().equals(Interval.MONTHLY))
            {
                unhealthInventoryLeftJoin = String.format(
                        "LEFT JOIN ( SELECT dd.fulldate date_sk ,sum(inv.unhealthyinventory) unhealthyinventory , %s FROM vc.fact_arap_api_inventoryhealth_monthly inv JOIN #tempPOsGrid tmp ON tmp.asin_sk = " +
                                "inv.asin_sk AND tmp.clientaccount_sk = inv.clientaccount_sk %s JOIN ams.dimdate dd ON dd.datekey = inv.date_sk WHERE inv.date_sk BETWEEN :startDate AND :endDate AND inv.iscurrent = true " +
                                "AND inv.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, %s ) health ON health.date_sk = main.lastOrderedOnDate and %s ",
                        filter.getGroupByField().equals("ASIN") ? "inv.asin_sk"
                                : "tas.segmentation_label, tas.segmentation_value",
                        filter.getGroupByField().equals("ASIN") ? "" : "INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId",
                        filter.getGroupByField().equals("ASIN") ? "inv.asin_sk"
                                : "tas.segmentation_label, tas.segmentation_value",
                        filter.getGroupByField().equals("ASIN") ? "health.asin_sk = main.asin_sk"
                                : "health.segmentation_label = tas.segmentation_label and health.segmentation_value = tas.segmentation_value");
            }
            else if(filter.getInterval().equals(Interval.WEEKLY))
            {
                unhealthInventoryLeftJoin = String.format(
                        "LEFT JOIN ( SELECT dd.fulldate date_sk, sum(inv.unhealthyinventory) unhealthyinventory, %s FROM vc.fact_arap_api_inventoryhealth_weekly inv JOIN #tempPOsGrid tmp ON tmp.asin_sk = " +
                                "inv.asin_sk AND tmp.clientaccount_sk = inv.clientaccount_sk %s JOIN ams.dimdate dd ON dd.weekofmonth = inv.date_sk WHERE inv.date_sk BETWEEN :startDate AND :endDate AND inv.iscurrent = true " +
                                "AND inv.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, %s) health ON health.date_sk = main.lastOrderedOnDate and %s",
                        filter.getGroupByField().equals("ASIN") ? "inv.asin_sk"
                                : "tas.segmentation_label, tas.segmentation_value",
                        filter.getGroupByField().equals("ASIN") ? "" : "INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId",
                        filter.getGroupByField().equals("ASIN") ? "inv.asin_sk"
                                : "tas.segmentation_label, tas.segmentation_value",
                        filter.getGroupByField().equals("ASIN") ? "health.asin_sk = main.asin_sk"
                                : "health.segmentation_label = tas.segmentation_label and health.segmentation_value = tas.segmentation_value");
            }
            else if(filter.getInterval().equals(Interval.DAILY))
            {
                unhealthInventoryLeftJoin = String.format(
                        "LEFT JOIN ( SELECT dd.fulldate date_sk, sum(inv.unhealthyinventory) unhealthyinventory, %s FROM vc.fact_arap_api_inventoryhealth_daily inv JOIN #tempPOsGrid tmp " +
                                "ON tmp.asin_sk = inv.asin_sk AND tmp.clientaccount_sk = inv.clientaccount_sk %s JOIN ams.dimdate dd ON dd.datekey = inv.date_sk WHERE inv.date_sk BETWEEN :startDate AND :endDate " +
                                "AND inv.iscurrent = true AND inv.sellingprogramname = :sellingProgramName GROUP BY dd.fulldate, %s) health ON health.date_sk = main.lastOrderedOnDate and %s",
                        filter.getGroupByField().equals("ASIN") ? "inv.asin_sk"
                                : "tas.segmentation_label, tas.segmentation_value",
                        filter.getGroupByField().equals("ASIN") ? "" : "INNER JOIN #tempAsinSegmentation tas ON tas.asin_id = tmp.asinId",
                        filter.getGroupByField().equals("ASIN") ? "inv.asin_sk"
                                : "tas.segmentation_label, tas.segmentation_value",
                        filter.getGroupByField().equals("ASIN") ? "health.asin_sk = main.asin_sk"
                                : "health.segmentation_label = tas.segmentation_label and health.segmentation_value = tas.segmentation_value ");
            }
        }

        return unhealthInventoryLeftJoin;
    }

    public String getShippedUnitsLeftJoinQuery(PoAndInventoryFilter filter) {

        String shippedUnitsLeftJoin = StringUtils.EMPTY;

        if (filter.getClientCategory().equals("HYBRID")) {
            shippedUnitsLeftJoin = String.format(
                    "LEFT JOIN ( SELECT date_sk, shippedunits, %s FROM ( (%s) UNION ALL (%s)) ) units ON units.date_sk = main.lastOrderedOnDate and %s ",
                    filter.getGroupByField().equals("ASIN") ? "asin_sk" : "segmentation_label, segmentation_value",
                    filter.getInterval().equals(Interval.MONTHLY)
                            ? getShippedUnitsLeftJoinMonthly("PREMIUM",
                            filter.getGroupByField().equals("ASIN"))
                            : filter.getInterval().equals(Interval.WEEKLY) ?
                            getShippedUnitsLeftJoinWeekly("PREMIUM",
                            filter.getGroupByField().equals("ASIN"))
                            :getShippedUnitsLeftJoinDaily("PREMIUM",
                            filter.getGroupByField().equals("ASIN")),
                            filter.getInterval().equals(Interval.MONTHLY)
                            ? getShippedUnitsLeftJoinMonthly("BASIC",
                            filter.getGroupByField().equals("ASIN"))
                            :filter.getInterval().equals(Interval.WEEKLY)?
                            getShippedUnitsLeftJoinWeekly("BASIC",
                            filter.getGroupByField().equals("ASIN"))
                            :getShippedUnitsLeftJoinDaily("BASIC",
                            filter.getGroupByField().equals("ASIN")),
                    filter.getGroupByField().equals("ASIN") ? "units.asin_sk = main.asin_sk"
                            : "units.segmentation_label = tas.segmentation_label and units.segmentation_value = tas.segmentation_value");
        } else {
            shippedUnitsLeftJoin = String.format(
                    "LEFT JOIN ( %s ) units ON units.date_sk = main.lastOrderedOnDate and %s ",
                    filter.getInterval().equals(Interval.MONTHLY)
                            ? getShippedUnitsLeftJoinMonthly(filter.getClientCategory(), filter.getGroupByField().equals("ASIN"))
                            :filter.getInterval().equals(Interval.WEEKLY)?
                            getShippedUnitsLeftJoinWeekly(filter.getClientCategory(), filter.getGroupByField().equals("ASIN"))
                            :getShippedUnitsLeftJoinDaily(filter.getClientCategory(), filter.getGroupByField().equals("ASIN")),
                    filter.getGroupByField().equals("ASIN") ? "units.asin_sk = main.asin_sk"
                            : "units.segmentation_label = tas.segmentation_label and units.segmentation_value = tas.segmentation_value");
        }

        return shippedUnitsLeftJoin;
    }
    public String getAgregateDataQuery(PoAndInventoryFilter filter)
    {
        boolean requiresVendorCodeFilter = filter.getVendorCodes() != null && !filter.getVendorCodes().isEmpty();
        boolean requiresPONumberFilter = filter.getPoNumber() != null && !filter.getPoNumber().isEmpty();
        final String MULTIPLY_UNITS = filter.getUnitType().equalsIgnoreCase("COGS") ? " * po.unit_cost" : StringUtils.EMPTY;

        String vendorCodeFilterSql = StringUtils.EMPTY;



        if(requiresVendorCodeFilter)
            vendorCodeFilterSql = "AND po.vendor IN (:vendorCodes)";


        String dataQuery = "SELECT 'FYTD_RESULTS' AS rowKey, NULL AS aggregatedOnDate, NULL AS aggregatedDay, NULL AS aggregatedWeekOrMonth, NULL AS aggregatedYear, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) AS acceptedOrders, " +
                "ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk " +
                "INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = true AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :fytdStartDate AND :fytdEndDate %s %s UNION ALL " +
                "SELECT 'LFYTD_RESULTS' AS rowKey, NULL AS aggregatedOnDate, NULL AS aggregatedDay, NULL AS aggregatedWeekOrMonth, NULL AS aggregatedYear, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) " +
                "AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp " +
                "INNER JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN " +
                "('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :lfytdStartDate AND :lfytdEndDate %s %s UNION ALL %s UNION ALL %s;";

        String dailyIntervalQuery = "SELECT 'INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.date AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.date) AS aggregatedDay, dimDate.dayofyear AS aggregatedWeekOrMonth, " +
                "dimDate.year AS aggregatedYear, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS " +
                "cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk " +
                "WHERE po.iscurrent = true AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') %s AND dimDate.date_sk BETWEEN :startDate AND :endDate %s GROUP BY dimDate.date, dimDate.dayofyear, dimDate.year";

        String weeklyIntervalQuery = "SELECT 'INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.firstdayofweek AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.firstdayofweek) AS aggregatedDay, dimDate.weekofyear AS " +
                "aggregatedWeekOrMonth, dimDate.year_of_week AS aggregatedYear, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) " +
                "AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk " +
                "INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') %s AND dimDate.date_sk " +
                "BETWEEN :startDate AND :endDate %s GROUP BY dimDate.firstdayofweek, dimDate.weekofyear, dimDate.year_of_week";

        String monthlyIntervalQuery = "SELECT 'INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.firstdayofmonth AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.firstdayofmonth) AS aggregatedDay, dimDate.month AS " +
                "aggregatedWeekOrMonth, dimDate.year AS aggregatedYear, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) AS " +
                "NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_daily po on " +
                "po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND po.status IN " +
                "('Submitted', 'Closed', 'Confirmed', 'Open') %s AND dimDate.date_sk BETWEEN :startDate AND :endDate %s GROUP BY dimDate.firstdayofmonth, dimDate.month, dimDate.year";

        String currentDailyIntervalQuery = "SELECT 'CURRENT_INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.date AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.date) AS aggregatedDay, dimDate.dayofyear " +
                "AS aggregatedWeekOrMonth, dimDate.year AS aggregatedYear, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) AS acceptedOrders, ROUND((1 - CAST(SUM(po.quantity_accepted) " +
                "AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN vc.fact_po_daily po on " +
                "po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = true AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') " +
                "AND dimDate.date_sk BETWEEN :dailyCurrentStartDate AND :dailyCurrentEndDate %s GROUP BY dimDate.date, dimDate.dayofyear, dimDate.year";

        String currentWeeklyIntervalQuery = "SELECT 'CURRENT_INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.firstdayofweek AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.firstdayofweek) AS aggregatedDay, " +
                "dimDate.weekofyear AS aggregatedWeekOrMonth, dimDate.year_of_week AS aggregatedYear, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) AS acceptedOrders, " +
                "ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER " +
                "JOIN vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE AND " +
                "po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :weeklyCurrentStartDate AND :weeklyCurrentEndDate %s GROUP BY dimDate.firstdayofweek, dimDate.weekofyear, dimDate.year_of_week";

        String currentMonthlyIntervalQuery = "SELECT 'CURRENT_INTERVAL_BASED_RESULTS' AS rowKey, CAST(dimDate.firstdayofmonth AS DATE) AS aggregatedOnDate, EXTRACT(DAY FROM dimDate.firstdayofmonth) AS aggregatedDay, " +
                "dimDate.month AS aggregatedWeekOrMonth, dimDate.year AS aggregatedYear, SUM(po.quantity_submitted%s) AS submittedOrders, SUM(po.quantity_accepted%s) AS acceptedOrders, " +
                "ROUND((1 - CAST(SUM(po.quantity_accepted) AS NUMERIC) / CAST(NULLIF(SUM(po.quantity_submitted), 0) AS NUMERIC)) * 100) AS cutRate, SUM(po.total_quantity) AS poQuantity FROM #tempPOs temp INNER JOIN " +
                "vc.fact_po_daily po on po.link_clientaccount_asin_sk = temp.link_client_account_asin_sk INNER JOIN vc.dim_date dimDate ON dimDate.date_sk = po.date_sk WHERE po.iscurrent = TRUE " +
                "AND po.status IN ('Submitted', 'Closed', 'Confirmed', 'Open') AND dimDate.date_sk BETWEEN :monthlyCurrentStartDate AND :monthlyCurrentEndDate %s GROUP BY dimDate.firstdayofmonth, dimDate.month, dimDate.year";


        switch (filter.getInterval()){

            case DAILY:

                dataQuery = String.format(dataQuery,
                        MULTIPLY_UNITS,
                        MULTIPLY_UNITS,
                        generatePoNumberfilter(filter.getPoNumber()),
                        vendorCodeFilterSql,
                        MULTIPLY_UNITS,
                        MULTIPLY_UNITS,
                        generatePoNumberfilter(filter.getPoNumber()),
                        vendorCodeFilterSql,
                        String.format(dailyIntervalQuery, MULTIPLY_UNITS, MULTIPLY_UNITS, generatePoNumberfilter(filter.getPoNumber()),vendorCodeFilterSql),
                        String.format(currentDailyIntervalQuery, MULTIPLY_UNITS, MULTIPLY_UNITS, vendorCodeFilterSql));

            case WEEKLY:

                dataQuery = String.format(dataQuery,
                        MULTIPLY_UNITS,
                        MULTIPLY_UNITS,
                        generatePoNumberfilter(filter.getPoNumber()),
                        vendorCodeFilterSql,
                        MULTIPLY_UNITS,
                        MULTIPLY_UNITS,
                        generatePoNumberfilter(filter.getPoNumber()),
                        vendorCodeFilterSql,
                        String.format(weeklyIntervalQuery, MULTIPLY_UNITS, MULTIPLY_UNITS, generatePoNumberfilter(filter.getPoNumber()), vendorCodeFilterSql),
                        String.format(currentWeeklyIntervalQuery, MULTIPLY_UNITS, MULTIPLY_UNITS,vendorCodeFilterSql));

            case MONTHLY:

                dataQuery = String.format(dataQuery,
                        MULTIPLY_UNITS,
                        MULTIPLY_UNITS,
                        generatePoNumberfilter(filter.getPoNumber()),
                        vendorCodeFilterSql,
                        MULTIPLY_UNITS,
                        MULTIPLY_UNITS,
                        generatePoNumberfilter(filter.getPoNumber()),
                        vendorCodeFilterSql,
                        String.format(monthlyIntervalQuery, MULTIPLY_UNITS, MULTIPLY_UNITS, generatePoNumberfilter(filter.getPoNumber()), vendorCodeFilterSql),
                        String.format(currentMonthlyIntervalQuery, MULTIPLY_UNITS, MULTIPLY_UNITS, vendorCodeFilterSql));
        }

        if(!requiresPONumberFilter)
        {
            if(filter.getInterval() == Interval.WEEKLY)
            {
                dataQuery = dataQuery.replace("vc.fact_po_daily","vc.fact_po_weekly");
            }
            else if(filter.getInterval() == Interval.MONTHLY)
            {
                dataQuery = dataQuery.replace("vc.fact_po_daily","vc.fact_po_monthly");
            }
        }

        return dataQuery;
    }

    public String fetchPoApiInfo(PoAndInventoryFilter filter) {

        String query = "WITH dimFilter\n" +
                "AS (\n" +
                "    SELECT lca.link_clientaccount_asin_sk\n" +
                "    FROM fw.populate_asin_segmentation_daily dim\n" +
                "    JOIN vc.dim_businessunit bu ON bu.businessunit_bk = dim.business_unit_id\n" +
                "    JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dim.client_account_id\n" +
                "    JOIN vc.dim_asin asn ON asn.asin_bk = dim.asin\n" +
                "    JOIN vc.link_clientaccount_asin lca ON ca.clientaccount_sk = lca.clientaccount_sk\n" +
                "        AND asn.asin_sk = lca.asin_sk\n" +
                "    WHERE bu.businessunit_bk = :businessUnitId\n" +
                "    %s" + // for client account filter
                "    and asn.isactive = true and ca.isactive = true and bu.isactive = true and lca.isactive = true\n" +
                "    group by lca.link_clientaccount_asin_sk\n" +
                "   )\n" +
                "select count(1) as totalCount \n" +
                "from dimFilter filter\n" +
                "join vc.fact_po_api_data po ON po.link_clientaccount_asin_sk = filter.link_clientaccount_asin_sk\n" +
                "where po.iscurrent = true;";

        if (filter.getClientAccountIds() != null &&  filter.getClientAccountIds().size() > 0) {



            String addClientAccountIds = "AND dim.client_account_id IN (:clientAccountIds)";

            return String.format(query, addClientAccountIds);
        } else {

            return String.format(query, "");
        }
    }

    protected String findAllPoIssuesGetQuery(PoAndInventoryFilter filter) {

        String whereClause = "";
        boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null
                && !filter.getSegmentationFilters().isEmpty();

        String profitabilityJoin = filter.getRequiresProfitability() ? " JOIN ams.T_PRODUCT_DETAILS pd ON pd.asin_id = asbl.asinid" : StringUtils.EMPTY;

        String profitabilityFilter = filter.getRequiresProfitability() ? " AND LOWER(pd.profitability) IN (:profitability) ": StringUtils.EMPTY;

        whereClause = BuildQueryWhereClause(filter.getAsinIds(), filter.getStartDate(),
                filter.getEndDate(), filter.getSegmentStatus() == null ? "SEGMENTED" : filter.getSegmentStatus(), profitabilityFilter);


        String query = "SELECT CRA.changetype, isnull(RR.actionid,0) statusCount FROM ( SELECT A.confid_fk, count(distinct A.id) actionid from ams.t_asin_bu_segmentation_layer asbl "
                + "\n JOIN ams.changereport A ON A.asin = asbl.asin and A.country = asbl.region and A.is_po_change = true "
                + "\n JOIN ams.changereportconfiguration B ON B.id = A.confid_fk AND B.isactive = true "
                + "\n JOIN ams.changereportconfiguration_businessunit crb ON crb.confid_fk = B.id and crb.business_unit_id = asbl.BUSINESS_UNIT_ID%s "
                + "\n %s" // for segmentation
                + "\n %s" // where clause
                + "\n group by A.confid_fk)RR "
                + "\n RIGHT JOIN AMS.changereportconfiguration CRA ON RR.confid_fk=CRA.id "
                + "\n WHERE CRA.changetype IN ('Master ID', 'UPC', 'Model Number', 'Case Pack Size', 'Cost Price Case', 'Client Ordering Status'); ";

        query = requiresSegmentationFilters
                ? String.format(query, profitabilityJoin,
                CatalogDBQuery.generateSegmentationComponent(filter.getSegmentationFilters(),
                         filter.getObsoleteAsinTypeId()),
                whereClause)
                : String.format(query, profitabilityJoin, "", whereClause);

        return query;
    }

}
