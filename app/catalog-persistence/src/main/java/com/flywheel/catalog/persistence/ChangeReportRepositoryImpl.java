package com.flywheel.catalog.persistence;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.flywheel.commons.datatype.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.ChangeReportAvailabilityModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportASINDetailModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportActionModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportAvailabilityChartModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsReplyModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportDashboardModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportDetailChartModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportMainDashboardModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportStatusModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportSummaryModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateDetailsModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusByFilterModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusModel;
import com.flywheel.catalog.api.model.changereport.ChangeTypePriorityLevelModel;
import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.api.repository.ChangeReportRepository;
import com.flywheel.commons.dbquery.CatalogDBQuery;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.model.resource.asin.AsinResourceModel;
import com.flywheel.commons.model.resource.changetype.ChangeTypeResourceModel;

/**
 * @author mhameed
 *
 */
@Repository
public class ChangeReportRepositoryImpl implements ChangeReportRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate redshiftNamedJdbcTemplate;

	@Override
	public PaginationList<ChangeReportModel> findAll(ChangeReportFilter filter) {

		Long recordsCount = 0L;
		Pair<String,MapSqlParameterSource> sql = getChangeReportQuery(filter);

		ChangeReportModel model;
		List<ChangeReportModel> changeReportData = new ArrayList<>();
		PagingAttributes pagingAttributes = filter.getPagingAttributes();
		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {

			List<PdpColumnModel> columns = new ArrayList<>();
			if (filter.getSelectedColumns() != null) {
				for (String column : filter.getSelectedColumns()) {
					if (row.get(column) != null) {
						columns.add(PdpColumnModel.build(column, row.get(column).toString()));
					}
				}
			}

			model = new ChangeReportModel();
			model.setId(String.valueOf((Integer) (row.get("#"))));
			model.setProductTitle((String) (row.get("Title") == null ? "" : row.get("Title")));
			model.setAsinId(String.valueOf((Long) (row.get("asinid"))));
			model.setAsin((String) (row.get("asin")));
			model.setChangeDate(((Timestamp) (row.get("Change Date"))).toString());
			model.setChangeType((String) (row.get("Change Type")));
			model.setNewValue((String) (row.get("New value")));
			model.setOldValue((String) (row.get("Old value")));
			model.setActionId(String.valueOf((Integer) (row.get("actionId"))));
			model.setStatus((String) (row.get("status")));
			model.setProductImage((String) (row.get("Product_Image") == null ? "" : row.get("Product_Image")));
			model.setAvgPCOGS(row.get("avgPCOGS") == null ? "" : ((BigDecimal) (row.get("avgPCOGS"))).toString());
			model.setPlatform((String) (row.get("platform") == null ? "" : row.get("platform")));
			model.setIsFlywheelASIN(!(((Integer) (row.get("isflywheelasin"))).equals(Integer.valueOf(0))));
			model.setAvgObservedPrice(row.get("avgObservedPrice") == null ? null
					: ((BigDecimal) (row.get("avgObservedPrice"))).doubleValue());
			model.setIsPriorityASIN((Boolean) row.get("isPriorityASIN"));
			model.setUri((String) (row.get("uri") == null ? "" : row.get("uri")));
			model.setScreenShot_URL((String) (row.get("screenshot_url") == null ? "" : row.get("screenshot_url")));
			model.setClientAccountName(
					(String) (row.get("client_account_name") == null ? "" : row.get("client_account_name")));
			model.setDataSource((String) (row.get("datasource") == null ? "" : row.get("datasource")));
			model.setColumns(columns);
			changeReportData.add(model);

			recordsCount = (Long) (row.get("TotalRows"));
		}

		return buildPaginationList(pagingAttributes.getPage(), pagingAttributes.getPageSize(), recordsCount,
				pagingAttributes.getOrderAttribute(), pagingAttributes.getOrderAscending(), changeReportData);
	}

	@Override
	public PaginationList<ChangeReportSummaryModel> findAllSummaryData(ChangeReportFilter filter) {

		Long recordsCount = 0L;
		Pair<String, MapSqlParameterSource> sql = getChangeReportSummaryQuery(filter);

		ChangeReportSummaryModel model;
		List<ChangeReportSummaryModel> changeReportSummaryData = new ArrayList<>();
		PagingAttributes pagingAttributes = filter.getPagingAttributes();
		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());
		for (Map<String, Object> row : rows) {

			model = new ChangeReportSummaryModel();
			model.setId(String.valueOf((Long) (row.get("#"))));
			model.setDate(((Timestamp) (row.get("date"))).toString());
			model.setProductTitle((String) (row.get("Title") == null ? "" : row.get("Title")));
			model.setAsinId(String.valueOf((Long) (row.get("asinid"))));
			model.setAsin((String) (row.get("asin") == null ? "" : row.get("asin")));
			model.setActionId(String.valueOf((Integer) (row.get("actionId"))));
			model.setStatus((String) (row.get("status")));
			model.setProductImage((String) (row.get("Product_Image") == null ? "" : row.get("Product_Image")));
			model.setAvgPCOGS(row.get("avgPCOGS") == null ? "" : ((BigDecimal) (row.get("avgPCOGS"))).toString());
			model.setPlatform((String) (row.get("platform") == null ? "" : row.get("platform")));
			model.setIsFlywheelASIN(!(((Integer) (row.get("isflywheelasin"))).equals(Integer.valueOf(0))));
			model.setIsPriorityASIN((Boolean) row.get("isPriorityASIN"));
			model.setUri((String) (row.get("uri") == null ? "" : row.get("uri")));
			model.setConsumerAvailability(
					(String) (row.get("consumerAvailability") == null ? "" : row.get("consumerAvailability")));
			model.setUnitsInStock(row.get("unitsInStock") == null ? "" : row.get("unitsInStock").toString());
			model.setOpenPOs(row.get("openPOs") == null ? "" : row.get("openPOs").toString());
			model.setAsinHealth((String) (row.get("asinHealth") == null ? "" : row.get("asinHealth")));
			model.setInstock_Percentage(row.get("instock_percentage") == null ? "0"
					: ((BigDecimal) (row.get("instock_percentage"))).toString());
			model.setPcogsl4weeks(
					row.get("pcogsl4weeks") == null ? "0" : ((BigDecimal) (row.get("pcogsl4weeks"))).toString());
			model.setPcogs(row.get("pcogs") == null ? "0" : ((BigDecimal) (row.get("pcogs"))).toString());
			model.setLbb_Percentage(
					row.get("lbb_percentage") == null ? "0" : ((BigDecimal) (row.get("lbb_percentage"))).toString());
			model.setAmazonPrice(
					row.get("amazon_price") == null ? "0" : ((BigDecimal) (row.get("amazon_price"))).toString());
			model.setBuyBoxPrice(
					row.get("buy_box_price") == null ? "0" : ((BigDecimal) (row.get("buy_box_price"))).toString());
			model.setProductGroup((String) (row.get("product_group") == null ? "" : row.get("product_group")));
			model.setProductGroupRank(row.get("product_group_rank") == null ? ""
					: ((Integer) (row.get("product_group_rank"))).toString());
			model.setBuyBoxOwner((String) (row.get("buy_box_owner") == null ? "" : row.get("buy_box_owner")));
			model.setSearchSuppressed(
					(String) (row.get("search_suppressed") == null ? "" : row.get("search_suppressed")));
			model.setRep_code((String) (row.get("rep_code") == null ? "" : row.get("rep_code")));
			model.setNewerVersionASIN(
					(String) (row.get("newer_version_asin") == null ? "" : row.get("newer_version_asin")));
			model.setSellerURL((String) (row.get("seller_url") == null ? "" : row.get("seller_url")));
			model.setPrimeFlag((String) (row.get("prime_flag") == null ? "" : row.get("prime_flag")));
			model.setCommentId(
					(String) (row.get("commentId") == null ? "" : String.valueOf((Long) row.get("commentId"))));
			model.setComment((String) (row.get("comment") == null ? "" : row.get("comment")));
			model.setCommentUserId(
					(String) (row.get("commentUserId") == null ? "" : String.valueOf((Long) row.get("commentUserId"))));
			model.setClientAccountName(
					(String) (row.get("clientaccountname") == null ? "" : row.get("clientaccountname")));

			changeReportSummaryData.add(model);

			recordsCount = (Long) (row.get("TotalRows"));
		}

		return buildSummaryPaginationList(pagingAttributes.getPage(), pagingAttributes.getPageSize(), recordsCount,
				pagingAttributes.getOrderAttribute(), pagingAttributes.getOrderAscending(), changeReportSummaryData);
	}

	@Override
	public List<AsinResourceModel> findAllAsins(ChangeReportFilter filter) {

		List<AsinResourceModel> asins = new ArrayList<>();

		String sql = CatalogDBQuery.changeReportAsinsQuery();

		MapSqlParameterSource sqlParameters = new MapSqlParameterSource();
		sqlParameters.addValue("businessUnitId", filter.getBusinessUnitId());

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql, sqlParameters);

		for (Map<String, Object> row : rows) {
			asins.add(AsinResourceModel.build((Long) row.get("asinid"), (String) row.get("asin"),
					(String) row.getOrDefault("client_account_name", null), (String) row.getOrDefault("clientCategory", null), (String) row.get("asin_title"),
					(Integer) row.get("isSegmented") == 1, (Integer) row.get("isflywheelasin") == 1,(String) row.getOrDefault("client_account_type", null)));
		}

		return asins;
	}

	@Override
	public List<String> findAllPlatforms(ChangeReportFilter filter) {

		List<String> platforms = new ArrayList<>();
		String sql = CatalogDBQuery.changeReportPlatformQuery();
		MapSqlParameterSource sqlParameters = new MapSqlParameterSource();
		sqlParameters.addValue("businessUnitId", filter.getBusinessUnitId());

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql, sqlParameters);

		for (Map<String, Object> row : rows) {
			platforms.add((String) row.get("platform"));
		}
		return platforms;
	}

	@Override
	public List<ChangeTypeResourceModel> findAllChangeTypes(ChangeReportFilter filter) {

		List<ChangeTypeResourceModel> changeTypes = new ArrayList<>();
		String sql = CatalogDBQuery.changeTypeQuery();
		MapSqlParameterSource sqlParameters = new MapSqlParameterSource();
		sqlParameters.addValue("businessUnitId", filter.getBusinessUnitId());

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql, sqlParameters);

		for (Map<String, Object> row : rows) {
			changeTypes.add(ChangeTypeResourceModel.build(
					(String) row.get("changetype"), (String) row.get("changegroup")));

		}
		return changeTypes;
	}

	@Override
	public List<ChangeTypeResourceModel> findAllChangeTypesForPO(ChangeReportFilter filter) {

		List<ChangeTypeResourceModel> changeTypes = new ArrayList<>();
		String sql = CatalogDBQuery.changeTypeQueryForPO();
		MapSqlParameterSource sqlParameters = new MapSqlParameterSource();
		sqlParameters.addValue("businessUnitId", filter.getBusinessUnitId());

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql, sqlParameters);

		for (Map<String, Object> row : rows) {
			changeTypes.add(ChangeTypeResourceModel.build((Integer) row.get("id"),
					(String) row.get("changetype"), (String) row.get("changegroup")));

		}
		return changeTypes;
	}

	@Override
	public List<ChangeReportActionModel> findAllActions() {

		List<ChangeReportActionModel> changeTypes = new ArrayList<>();
		String sql = CatalogDBQuery.changeReportActions();
		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {
			changeTypes.add(ChangeReportActionModel.build((Integer) row.get("id"), (String) row.get("actions"),
					(String) row.get("colorcode")));

		}
		return changeTypes;
	}

	@Override
	public List<ChangeReportActionModel> findAllChangeDashboardActions() {

		List<ChangeReportActionModel> changeTypes = new ArrayList<>();
		String sql = CatalogDBQuery.changeDashboardActions();
		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {
			changeTypes.add(ChangeReportActionModel.build((Integer) row.get("id"), (String) row.get("actions"),
					(String) row.get("colorcode")));

		}
		return changeTypes;
	}

	@Override
	public List<ChangeReportStatusModel> getStatus(ChangeReportFilter filter) {

		List<ChangeReportStatusModel> changeReportStatusData = new ArrayList<>();

		String changeTypeId = "";
		Double minAvgPCOGS = 0.0;
		Double maxAvgPCOGS = 0.0;
		String platForm = "";

		if (filter.getChangeTypeId() != null) {
			changeTypeId = filter.getChangeTypeId();
		}

		if (filter.getMinAvgPCOGS() != null) {
			minAvgPCOGS = filter.getMinAvgPCOGS();
		}

		if (filter.getMaxAvgPCOGS() != null) {
			maxAvgPCOGS = filter.getMaxAvgPCOGS();
		}

		if (filter.getPlatForm() != null) {
			platForm = filter.getPlatForm();
		}

		Pair<String,MapSqlParameterSource> sql = CatalogDBQuery.changeReportStatusQuery(filter.getBusinessUnitId(), filter.getCompetitors(),
				filter.getPriorityChanges(), filter.getAsinIds(), filter.getStartDate(), filter.getEndDate(),
				minAvgPCOGS, maxAvgPCOGS, filter.getSegmentationFilters(), platForm, changeTypeId,
				filter.getSegmentStatus(), filter.getObsoleteAsinTypeId());

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			changeReportStatusData.add(
					ChangeReportStatusModel.buildStatus((Long) row.get("statusCount"), (String) row.get("actions")));
		}

		return changeReportStatusData;
	}

	@Override
	public List<ChangeReportMainDashboardModel> getMainDashboardData(ChangeReportFilter filter) {
		List<ChangeReportMainDashboardModel> crDashboardData = new ArrayList<>();

		Double minAvgPCOGS = 0.0;
		Double maxAvgPCOGS = 0.0;
		String platForm = "";
		String changeGroup = "";

		if (filter.getMinAvgPCOGS() != null) {
			minAvgPCOGS = filter.getMinAvgPCOGS();
		}

		if (filter.getMaxAvgPCOGS() != null) {
			maxAvgPCOGS = filter.getMaxAvgPCOGS();
		}

		if (filter.getPlatForm() != null) {
			platForm = filter.getPlatForm();
		}

		if (filter.getChangeGroup() != null && filter.getChangeGroup().size() > 0) {
			changeGroup = StringUtils.join(filter.getChangeGroup(), ",");
		}

		Pair<String,MapSqlParameterSource> sql = CatalogDBQuery.changeReportMainDashboardQuery(filter.getBusinessUnitId(), filter.getCompetitors(),
				filter.getPriorityChanges(), filter.getAsinIds(), filter.getStartDate(), filter.getEndDate(),
				minAvgPCOGS, maxAvgPCOGS, filter.getChangeTypeId(), filter.getSegmentationFilters(), platForm,
				filter.getSegmentStatus(), filter.getObsoleteAsinTypeId(), changeGroup);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			crDashboardData.add(ChangeReportMainDashboardModel.buildDashboard((String) row.get("ChangeGroup"),
					(String) row.get("ChangeTypeId"), (String) row.get("ChangeType"), (String) row.get("ChangeCount"),
					String.valueOf((Integer) row.get("isflywheelasin"))));
		}

		return crDashboardData;
	}

	@Override
	public List<ChangeReportDashboardModel> getDashboardData(ChangeReportFilter filter) {

		List<ChangeReportDashboardModel> crDashboardData = new ArrayList<>();

		Double minAvgPCOGS = 0.0;
		Double maxAvgPCOGS = 0.0;
		String platForm = "";

		if (filter.getMinAvgPCOGS() != null) {
			minAvgPCOGS = filter.getMinAvgPCOGS();
		}

		if (filter.getMaxAvgPCOGS() != null) {
			maxAvgPCOGS = filter.getMaxAvgPCOGS();
		}

		if (filter.getPlatForm() != null) {
			platForm = filter.getPlatForm();
		}

		Pair<String,MapSqlParameterSource> sql = CatalogDBQuery.changeReportDashboardQuery(filter.getBusinessUnitId(), filter.getCompetitors(),
				filter.getPriorityChanges(), filter.getAsinIds(), filter.getStartDate(), filter.getEndDate(),
				minAvgPCOGS, maxAvgPCOGS, filter.getSegmentationFilters(), filter.getObsoleteAsinTypeId(), platForm,
				filter.getSegmentStatus());

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			crDashboardData.add(ChangeReportDashboardModel.buildDashboard((String) row.get("health"),
					(String) row.get("download_date"), (String) row.get("asinCount").toString(),
					String.valueOf((Integer) row.get("isflywheelasin"))));
		}

		return crDashboardData;
	}

	@Override
	public Integer updateStatus(ChangeReportUpdateStatusModel crusModel) {

		String records = "";
		Integer actionId = 0;

		if (crusModel.getRecordIds() != null && crusModel.getRecordIds().length() > 0) {
			records = StringUtils.join(crusModel.getRecordIds(), ",");
		}

		records = records.substring(0, records.length() - 1) + " ";

		if (crusModel.getActionId() > 0) {
			actionId = crusModel.getActionId();
		}

		String sql = "UPDATE ams.changereport SET actionId = " + actionId + " where ID in (" + records + ")";
		Integer updatedCount = redshiftTemplate.update(sql);

		return updatedCount;

	}

	@Override
	public Boolean updateDetails(ChangeReportUpdateDetailsModel crudModel) {

		Long recordId = 0L;
		Integer actionId = 0;

		if (crudModel.getRecordId() != null && crudModel.getRecordId() > 0) {
			recordId = crudModel.getRecordId();
		}

		if (crudModel.getActionId() > 0) {
			actionId = crudModel.getActionId();
		}

		String sql = "UPDATE ams.changereport SET actionId = " + actionId + " where ID IN ( " + recordId + ")";

		int updatedCount = redshiftTemplate.update(sql);

		return updatedCount > 0;
	}

	@Override
	public Boolean updateStatusByFilter(ChangeReportUpdateStatusByFilterModel cursModel) {

		Double minAvgPCOGS = 0.0;
		Double maxAvgPCOGS = 0.0;
		String platForm = "";

		if (cursModel.getFilter().getMinAvgPCOGS() != null) {
			minAvgPCOGS = cursModel.getFilter().getMinAvgPCOGS();
		}

		if (cursModel.getFilter().getMaxAvgPCOGS() != null) {
			maxAvgPCOGS = cursModel.getFilter().getMaxAvgPCOGS();
		}

		if (cursModel.getFilter().getPlatForm() != null) {
			platForm = cursModel.getFilter().getPlatForm();
		}

		Pair<String,MapSqlParameterSource> sql = CatalogDBQuery.changeReportUpdateStatusByFilterQuery(cursModel.getFilter().getBusinessUnitId(),
				cursModel.getFilter().getCompetitors(), cursModel.getFilter().getPriorityChanges(),
				cursModel.getFilter().getAsinIds(), cursModel.getFilter().getStartDate(),
				cursModel.getFilter().getEndDate(), minAvgPCOGS, maxAvgPCOGS,
				cursModel.getFilter().getSegmentationFilters(), platForm, cursModel.getActionId(),
				cursModel.getFilter().getSegmentStatus(), cursModel.getFilter().getFilterActionId(),
				cursModel.getFilter().getObsoleteAsinTypeId());

		int updatedCount = redshiftNamedJdbcTemplate.update(sql.getLeft(), sql.getRight());

		return updatedCount > 0;
	}

	@Override
	public List<ChangeReportDetailChartModel> getASINChartData(ChangeReportFilter filter) {

		List<ChangeReportDetailChartModel> crDashboardData = new ArrayList<>();
		Pair<String,MapSqlParameterSource> queryAndArgs = null;
		String sql = "";

		String sellingProgramName= "AMAZON_RETAIL";

		if(filter.getRetailerPlatform()!=null)
			sellingProgramName = filter.getRetailerPlatform().equalsIgnoreCase("Amazon Fresh") ? "AMAZON_FRESH":"AMAZON_RETAIL";

		// The following if and else if statements are useless.
		// The sql String is replaced by line 533 making all of this useless. Even the
		// created Temp table isn't being used.
		MapSqlParameterSource sqlParameterSource = new MapSqlParameterSource();
		sqlParameterSource.addValue("businessUnitId", filter.getBusinessUnitId());
		sqlParameterSource.addValue("asinId", filter.getAsinDetailId());
		sqlParameterSource.addValue("startDate", filter.getStartDate());
		sqlParameterSource.addValue("endDate", filter.getEndDate());
		sqlParameterSource.addValue("pStartDate", filter.getStartDate().replace("-", ""));
		sqlParameterSource.addValue("pEndDate", filter.getEndDate().replace("-", ""));
		sqlParameterSource.addValue("distributorView", filter.getDistributorView());
		sqlParameterSource.addValue("sellingProgramName", sellingProgramName);


		if (filter.getClientAccountType() == ClientAccountType.VENDOR)
		{
			if (filter.getInterval() == Interval.DAILY) {
				sql = CatalogDBQuery.createASINTempTable(filter);
                redshiftNamedJdbcTemplate.update(sql, sqlParameterSource);

				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					sql = String.format(CatalogDBQuery.ASIN_CHART_PREMIUM_DAILY_QUERY);
				} else if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
					sql = String.format(CatalogDBQuery.ASIN_CHART_BASIC_DAILY_QUERY);
				}

			} else if (filter.getInterval() == Interval.WEEKLY) {
				sql = CatalogDBQuery.createASINTempTable(filter);
				redshiftNamedJdbcTemplate.update(sql, sqlParameterSource);

				if (filter.getClientCategory() == ClientAccountCategory.PREMIUM) {
					sql = String.format(CatalogDBQuery.ASIN_CHART_PREMIUM_WEEKLY_QUERY);
				} else if (filter.getClientCategory() == ClientAccountCategory.BASIC) {
					sql = String.format(CatalogDBQuery.ASIN_CHART_BASIC_WEEKLY_QUERY);
				}
			}
		}
		else if(filter.getClientAccountType() == ClientAccountType.SELLER)
		{
			if (filter.getInterval() == Interval.DAILY) {
				sql = CatalogDBQuery.createASINTempTable(filter);
				redshiftNamedJdbcTemplate.update(sql, sqlParameterSource);

				sql = String.format(CatalogDBQuery.ASIN_CHART_SELLER_DAILY_QUERY_UPDATED);

			}
			else if (filter.getInterval() == Interval.WEEKLY) {
				sql = CatalogDBQuery.createASINTempTable(filter);
				redshiftNamedJdbcTemplate.update(sql, sqlParameterSource);

				sql = String.format(CatalogDBQuery.ASIN_CHART_SELLER_WEEKLY_QUERY_UPDATED);
			}
		}

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql, sqlParameterSource);

		if (rows.size() == 0) {
			queryAndArgs = CatalogDBQuery.changeReportASINChartMessageQuery(filter.getBusinessUnitId(),
					filter.getAsinDetailId());
			rows = redshiftNamedJdbcTemplate.queryForList(queryAndArgs.getLeft(), queryAndArgs.getRight());
		}

		for (Map<String, Object> row : rows) {

			crDashboardData.add(
					ChangeReportDetailChartModel.buildDetailChart(
							row.get("pcogs") == null ? "0" : ((BigDecimal) (row.get("pcogs"))).toString(),
							row.get("avg_observed_price") == null ? "0" : ((row.get("avg_observed_price"))).toString(),
							row.get("download_date") == null ? "" : ((Timestamp) (row.get("download_date"))).toString(),
							row.get("product_group") == null ? "" : (String) row.get("product_group").toString(),
							row.get("product_group_rank") == null ? ""
									: ((Integer) (row.get("product_group_rank"))).toString(),
							row.get("message_rep_code") == null ? "" : row.get("message_rep_code").toString(),
							row.get("message_download_date") == null ? ""
									: ((Date) (row.get("message_download_date"))).toString(),
							row.get("amazon_price") == null ? "" : row.get("amazon_price").toString(),
							row.get("attributedsales14dsamesku") == null ? null
									: ((BigDecimal) row.get("attributedsales14dsamesku")).toString(),
							row.get("attributedsales14dothersku") == null ? null
									: ((BigDecimal) row.get("attributedsales14dothersku")).toString(),
							row.get("orderedRevenue") == null ? "0" : ((row.get("orderedRevenue")).toString()),
							row.get("orderedUnit") == null ? "0" : (row.get("orderedUnit").toString()),
							row.get("shippedUnit") == null ? "0" : (row.get("shippedUnit").toString()),
							row.get("asp") == null ? "0" : ((row.get("asp"))).toString(),
							row.get("gv_change_pp") == null ? "0" : ((row.get("gv_change_pp"))).toString(),
							row.get("rep_oos") == null ? "0" : ((row.get("rep_oos"))).toString(),
							row.get("lbb") == null ? "0" : ((row.get("lbb"))).toString(),
							row.get("change_conversion_prior_period") == null ? "0"
									: ((row.get("change_conversion_prior_period"))).toString(),
							row.get("spend") == null ? "0" : ((BigDecimal) (row.get("spend"))).toString(),
							row.get("glanceViews") == null ? "" : ((row.get("glanceViews"))).toString(),
							row.getOrDefault("lost_opportunity", null) == null ? "" : ((row.get("lost_opportunity"))).toString(),
							row.getOrDefault("weighted_rep_oos", null) == null ? "" : ((row.get("weighted_rep_oos"))).toString(),
							row.get("clicks") == null ? "" : ((row.get("clicks"))).toString(),
							row.get("cpc") == null ? "" : ((row.get("cpc"))).toString(),
							row.get("cpa") == null ? "" : ((row.get("cpa"))).toString(),
							row.get("shippedRevenue") == null ? "" : ((row.get("shippedRevenue"))).toString(),
							row.get("attributedUnits14d") == null ? "" : ((row.get("attributedUnits14d"))).toString(),
							row.get("salesPercent") == null ? "" : ((row.get("salesPercent"))).toString(),
							row.get("s_unitsinstock") == null ? "" : ((row.get("s_unitsinstock"))).toString(),
							row.getOrDefault("lbb_lost_opportunity", null) == null ? "" : ((row.get("lbb_lost_opportunity"))).toString(),
							row.getOrDefault("procurableOOS",null) == null ? "" : ((row.get("procurableOOS"))).toString(),
							row.getOrDefault("total_order_items", null) == null ? "0" : (row.get("total_order_items")).toString(),
							row.getOrDefault("total_sessions", null) == null ? "0" : (row.get("total_sessions")).toString(),
							row.getOrDefault("total_pageviews", null) == null ? "0" : (row.get("total_pageviews")).toString(),
							row.getOrDefault("buy_box_percentage", null) == null ? "0" : (row.get("buy_box_percentage")).toString()
					));

		}

		ChangeReportDetailChartModel model = new ChangeReportDetailChartModel();

		model.setPcogs(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getPcogs).collect(Collectors.toList()),
				","));
		model.setAvgObservedPrice(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getAvgObservedPrice).collect(Collectors.toList()), ","));
		model.setDownloadDate(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getDownloadDate).collect(Collectors.toList()), ","));
		model.setProductGroup(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getProductGroup).collect(Collectors.toList()), ","));
		model.setProductGroupRank(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getProductGroupRank).collect(Collectors.toList()), ","));
		model.setMessageDownloadDate(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getMessageDownloadDate).collect(Collectors.toList()), ","));
		model.setMessageRep_Code(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getMessageRep_Code).collect(Collectors.toList()), ","));

		model.setAmazon_price(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getAmazon_price).collect(Collectors.toList()), ","));

		model.setAttributedSales14dSameSku(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getAttributedSales14dSameSku).collect(Collectors.toList()), ","));

		model.setAttributedSales14dOtherSku(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getAttributedSales14dOtherSku).collect(Collectors.toList()), ","));

		model.setOrderedRevenue(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getOrderedRevenue).collect(Collectors.toList()), ","));

		model.setOrderedUnit(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getOrderedUnit).collect(Collectors.toList()),
				","));

		model.setShippedUnit(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getShippedUnit).collect(Collectors.toList()),
				","));

		model.setAvgSellingPrice(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getAvgSellingPrice).collect(Collectors.toList()), ","));

		model.setChangeGlanceViews(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getChangeGlanceViews).collect(Collectors.toList()), ","));

		model.setRepOOS(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getRepOOS).collect(Collectors.toList()),
				","));

		model.setLbbPrice(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getLbbPrice).collect(Collectors.toList()),
				","));

		model.setChangeConversions(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportDetailChartModel::getChangeConversions).collect(Collectors.toList()), ","));

		model.setSpend(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getSpend).collect(Collectors.toList()),
				","));
		
		model.setGlanceViews(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getGlanceViews).collect(Collectors.toList()),
				","));

		model.setLostOpportunity(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getLostOpportunity).collect(Collectors.toList()),
				","));

		model.setWeightedRepOos(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getWeightedRepOos).collect(Collectors.toList()),
				","));

		model.setClicks(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getClicks).collect(Collectors.toList()),
				","));

		model.setCpc(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getCpc).collect(Collectors.toList()),
				","));

		model.setCpa(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getCpa).collect(Collectors.toList()),
				","));

		model.setShippedRevenue(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getShippedRevenue).collect(Collectors.toList()),
				","));

		model.setAttributedUnits14d(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getAttributedUnits14d).collect(Collectors.toList()),
				","));

		model.setSalesPercent(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getSalesPercent).collect(Collectors.toList()),
				","));

		model.setUnitsInStock(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getUnitsInStock).collect(Collectors.toList()),
				","));

		model.setLbbLostOpportunity(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getLbbLostOpportunity).collect(Collectors.toList()),
				","));

		model.setProcurableOOS(StringUtils.join(
				crDashboardData.stream().map(ChangeReportDetailChartModel::getProcurableOOS).collect(Collectors.toList()),
				","));

		model.setTotalOrderItems(StringUtils.join(
				crDashboardData
						.stream().map(ChangeReportDetailChartModel::getTotalOrderItems).collect(Collectors.toList()),
				","));

		model.setTotalSessions(StringUtils.join(
				crDashboardData
						.stream().map(ChangeReportDetailChartModel::getTotalSessions).collect(Collectors.toList()),
				","));

		model.setTotalPageViews(StringUtils.join(
				crDashboardData
						.stream().map(ChangeReportDetailChartModel::getTotalPageViews).collect(Collectors.toList()),
				","));

		model.setBuyBoxPercentage(StringUtils.join(
				crDashboardData
						.stream().map(ChangeReportDetailChartModel::getBuyBoxPercentage).collect(Collectors.toList()),
				","));

		crDashboardData.clear();
		crDashboardData.add(model);
		return crDashboardData;
	}

	@Override
	public List<ChangeReportAvailabilityChartModel> getStandardizedAvailabilityChartData(ChangeReportFilter filter) {

		List<ChangeReportAvailabilityChartModel> crDashboardData = new ArrayList<>();

		Pair<String, MapSqlParameterSource> queryAndArgs = CatalogDBQuery.changeReportStandardizedAvailabilityChartQuery(filter.getBusinessUnitId(),
				filter.getAsinDetailId(), filter.getStartDate(), filter.getEndDate(), filter.getCompetitors());

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(queryAndArgs.getLeft(), queryAndArgs.getRight());

		for (Map<String, Object> row : rows) {
			crDashboardData.add(ChangeReportAvailabilityChartModel.buildChart(
					row.get("id") == null ? "" : (row.get("id")).toString(),
					row.get("availability") == null ? "" : (row.get("availability")).toString(),
					row.get("availabilitygroup") == null ? "" : (row.get("availabilitygroup")).toString(),
					row.get("download_date") == null ? "" : (row.get("download_date")).toString(),
					row.get("buyBoxPrice") == null ? "" : (row.get("buyBoxPrice")).toString(),
					row.get("primeFlag") == null ? "" : (row.get("primeFlag")).toString(),
					row.get("buyBoxOwner") == null ? "" : (row.get("buyBoxOwner")).toString(),
					row.get("searchSuppressed") == null ? "" : (row.get("searchSuppressed")).toString(),
					row.get("dealPrice") == null ? "" : (row.get("dealPrice")).toString(),
					row.get("title") == null ? "0" : (row.get("title")).toString(),
					row.get("coupon") == null ? "0" : (row.get("coupon")).toString(),
					row.get("imagechange") == null ? "0" : (row.get("imagechange")).toString()));
		}

		ChangeReportAvailabilityChartModel model = new ChangeReportAvailabilityChartModel();

		model.setId(StringUtils.join(
				crDashboardData.stream().map(ChangeReportAvailabilityChartModel::getId).collect(Collectors.toList()),
				"|"));
		model.setAvailability(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getAvailability).collect(Collectors.toList()), "|"));
		model.setAvailabilityGroup(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getAvailabilityGroup).collect(Collectors.toList()), "|"));
		model.setDownloadDate(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getDownloadDate).collect(Collectors.toList()), "|"));
		model.setBuyBoxPrice(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getBuyBoxPrice).collect(Collectors.toList()), "|"));
		model.setPrimeFlag(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getPrimeFlag).collect(Collectors.toList()), "|"));
		model.setBuyBoxOwner(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getBuyBoxOwner).collect(Collectors.toList()), "|"));

		model.setSearchSuppressed(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getSearchSuppressed).collect(Collectors.toList()), "|"));

		model.setDealPrice(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getDealPrice).collect(Collectors.toList()), "|"));

		model.setTitleChange(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getTitleChange).collect(Collectors.toList()), "|"));

		model.setCouponObserved(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getCouponObserved).collect(Collectors.toList()), "|"));

		model.setImageChange(StringUtils.join(crDashboardData.stream()
				.map(ChangeReportAvailabilityChartModel::getImageChange).collect(Collectors.toList()), "|"));

		crDashboardData.clear();
		crDashboardData.add(model);

		return crDashboardData;
	}

	@Override
	public List<ChangeReportASINDetailModel> getASINDetailData(ChangeReportFilter filter) {

		final String QUERY_FILA_ASINS = "SELECT TOP 1 DISTINCT C.date, asbl.asinid, asbl.asin, C.product_image productImage, asbl.asin_title productTitle, tca.name client_account_name, C.uri, C.avgobservedprice avg_observed_price, C.consumeravailability consumerAvailability, C.rep_code, C.availability, C.unitsinstock, C.openpos, C.price_status priceIncrease, consumerAvailability.availabilitygroup FROM ams.t_asin_BU_Segmentation_Layer asbl JOIN ams.t_asin_status C ON C.asinid = asbl.asinid JOIN ams.t_client_account tca ON tca.id = asbl.client_account_id LEFT JOIN ams.consumeravailability consumerAvailability ON consumerAvailability.consumeravailability = C.consumeravailability WHERE asbl.BUSINESS_UNIT_ID = :businessUnitId AND asbl.asinid = :asinFilter AND tca.is_active = 'Y' AND CAST(C.date AS DATE) = CAST(GETDATE() AS DATE) ORDER BY C.date DESC;";
		// final String QUERY_COMPETITIVE_ASINS = "SELECT TOP 1 DISTINCT C.date,
		// asbl.asinid, asbl.asin, C.product_image productImage, asbl.asin_title
		// productTitle, C.uri, C.avgobservedprice avg_observed_price,
		// C.consumeravailability consumerAvailability, C.rep_code, C.availability,
		// C.unitsinstock, C.openpos, consumerAvailability.availabilitygroup FROM
		// ams.t_comp_asin_BU_Segmentation_Layer asbl JOIN ams.t_comp_asin_status C ON
		// C.asinid = asbl.asinid LEFT JOIN ams.consumeravailability
		// consumerAvailability ON consumerAvailability.consumeravailability =
		// C.consumeravailability WHERE asbl.BUSINESS_UNIT_ID = %d AND asbl.asinid = %s
		// AND CAST(C.date AS DATE) = CAST(GETDATE() AS DATE) ORDER BY C.date DESC;";

		String asinFilter = filter.getAsinDetailId() != null && !filter.getAsinDetailId().isEmpty()
				? filter.getAsinDetailId()
				: StringUtils.EMPTY;

		List<ChangeReportASINDetailModel> results = new ArrayList<>();

		String sql = String.format(QUERY_FILA_ASINS, filter.getBusinessUnitId(), asinFilter);

		MapSqlParameterSource sqlParameterSource = new MapSqlParameterSource();
		sqlParameterSource.addValue("businessUnitId", filter.getBusinessUnitId());
		sqlParameterSource.addValue("asinFilter", asinFilter);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql, sqlParameterSource);

		for (Map<String, Object> row : rows) {

			ChangeReportASINDetailModel model = new ChangeReportASINDetailModel();

			model.setAsinId(row.get("asinId") == null ? 0 : (Long) (row.get("asinId")));
			model.setAsin((String) row.getOrDefault("asin", ""));
			model.setProductImage((String) row.getOrDefault("productImage", ""));
			model.setProductTitle((String) row.getOrDefault("productTitle", ""));
			model.setClientAccountName((String) row.getOrDefault("client_account_name", null));
			model.setUri((String) row.getOrDefault("uri", ""));
			model.setAvgObservedPrice(row.getOrDefault("avg_observed_price", null) != null
					? ((BigDecimal) row.getOrDefault("avg_observed_price", null)).toString()
					: "");
			model.setConsumerAvailability((String) row.getOrDefault("consumerAvailability", ""));
			model.setRep_code((String) row.getOrDefault("rep_code", ""));
			model.setAvailability((String) row.getOrDefault("availability", ""));
			model.setUnitsinstock(row.get("unitsinstock") == null ? "" : ((Long) (row.get("unitsinstock"))).toString());
			model.setOpenpos(row.get("openpos") == null ? "" : ((Long) (row.get("openpos"))).toString());
			model.setPriceIncrease(row.getOrDefault("priceIncrease", null) != null
					? ((Integer) row.getOrDefault("priceIncrease", null)).toString()
					: "");
			model.setAvailabilityGroup((String) row.getOrDefault("availabilitygroup", ""));

			results.add(model);
		}

		return results;
	}

	@Override
	public Pair<String,MapSqlParameterSource> getChangeReportQuery(ChangeReportFilter filter) {

		List<String> changeType = null;
		Double minAvgPCOGS = 0.0;
		Double maxAvgPCOGS = 0.0;
		String platForm = "";
		String columns = "";
		List<String> changeGroup = null;

		PagingAttributes pagingAttributes = filter.getPagingAttributes();
		Integer limit = pagingAttributes.getPageSize();
		Integer offset = (pagingAttributes.getPage() - 1) * limit;

		if (filter.getChangeTypeId() != null && !Objects.equals(filter.getChangeTypeId(), "")) {
			changeType = List.of(filter.getChangeTypeId().split(","));
		}

		if (filter.getMinAvgPCOGS() != null) {
			minAvgPCOGS = filter.getMinAvgPCOGS();
		}

		if (filter.getMaxAvgPCOGS() != null) {
			maxAvgPCOGS = filter.getMaxAvgPCOGS();
		}

		if (filter.getPlatForm() != null) {
			platForm = filter.getPlatForm();
		}

		if (filter.getSelectedColumns() != null && filter.getSelectedColumns().size() > 0) {
			columns = StringUtils.join(filter.getSelectedColumns(), ",A.");
			columns = ", A." + columns;
		}

		if (filter.getChangeGroup() != null && filter.getChangeGroup().size() > 0) {
			changeGroup = filter.getChangeGroup();
		}

		Pair<String,MapSqlParameterSource> query = CatalogDBQuery.changeReportDataQuery(filter.getBusinessUnitId(), filter.getCompetitors(),
				filter.getPriorityChanges(), filter.getAsinIds(), filter.getStartDate(), filter.getEndDate(),
				minAvgPCOGS, maxAvgPCOGS, filter.getSegmentationFilters(), changeType, platForm,
				filter.getSegmentStatus(), filter.getFilterActionId(), filter.getObsoleteAsinTypeId(), changeGroup,
				columns, pagingAttributes.getOrderAttribute(),
				pagingAttributes.getOrderAscending() ? Order.ASC : Order.DESC, limit, offset);

		return query;
	}

	@Override
	public Pair<String,MapSqlParameterSource> getChangeReportSummaryQuery(ChangeReportFilter filter) {

		Double minAvgPCOGS = 0.0;
		Double maxAvgPCOGS = 0.0;
		String platForm = "";

		PagingAttributes pagingAttributes = filter.getPagingAttributes();
		Integer limit = pagingAttributes.getPageSize();
		Integer offset = (pagingAttributes.getPage() - 1) * limit;

		if (filter.getMinAvgPCOGS() != null) {
			minAvgPCOGS = filter.getMinAvgPCOGS();
		}

		if (filter.getMaxAvgPCOGS() != null) {
			maxAvgPCOGS = filter.getMaxAvgPCOGS();
		}

		if (filter.getPlatForm() != null) {
			platForm = filter.getPlatForm();
		}

		boolean shouldAttachMetricWhereClause = filter.getMasterSetMetricFilters() != null
				&& !filter.getMasterSetMetricFilters().isEmpty();

		Pair<String,MapSqlParameterSource> query = CatalogDBQuery.changeReportSummaryDataQuery(filter.getBusinessUnitId(), filter.getCompetitors(),
				filter.getPriorityChanges(), filter.getAsinIds(), filter.getStartDate(), filter.getEndDate(),
				minAvgPCOGS, maxAvgPCOGS, filter.getSegmentationFilters(), platForm, filter.getSegmentStatus(),
				filter.getFilterActionId(), shouldAttachMetricWhereClause, filter.getMasterSetMetricFilters(),
				filter.getObsoleteAsinTypeId(), pagingAttributes.getOrderAttribute(),
				pagingAttributes.getOrderAscending() ? Order.ASC : Order.DESC, limit, offset);

		return query;
	}

	@Override
	public List<ChangeTypePriorityLevelModel> findAllPriorityLevel() {

		List<ChangeTypePriorityLevelModel> levels = new ArrayList<>();
		String sql = CatalogDBQuery.getPriorityLevels();

		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {

			levels.add(ChangeTypePriorityLevelModel.build((Integer) row.get("id"), (String) row.get("priority_level")));
		}

		return levels;
	}

	private <M> PaginationList<ChangeReportModel> buildPaginationList(Integer page, Integer pageSize, Long count,
			String orderAttribute, Boolean orderAscending, List<ChangeReportModel> pageData) {

		Long pageCount = (count / pageSize) + ((count % pageSize) > 0 ? 1 : 0);
		PaginationList<ChangeReportModel> paginationList = new PaginationList<>();
		paginationList.setItems(pageData);
		paginationList.getMeta().setTotalCount(count);
		paginationList.getMeta().setCurrentPage(page);
		paginationList.getMeta().setPageSize(pageSize);
		paginationList.getMeta().setSortAscending(orderAscending);
		paginationList.getMeta().setSortAttribute(orderAttribute);
		paginationList.getMeta().setPageCount(pageCount.intValue());
		return paginationList;
	}

	private <M> PaginationList<ChangeReportSummaryModel> buildSummaryPaginationList(Integer page, Integer pageSize,
			Long count, String orderAttribute, Boolean orderAscending, List<ChangeReportSummaryModel> pageData) {

		Long pageCount = (count / pageSize) + ((count % pageSize) > 0 ? 1 : 0);
		PaginationList<ChangeReportSummaryModel> paginationList = new PaginationList<>();
		paginationList.setItems(pageData);
		paginationList.getMeta().setTotalCount(count);
		paginationList.getMeta().setCurrentPage(page);
		paginationList.getMeta().setPageSize(pageSize);
		paginationList.getMeta().setSortAscending(orderAscending);
		paginationList.getMeta().setSortAttribute(orderAttribute);
		paginationList.getMeta().setPageCount(pageCount.intValue());
		return paginationList;
	}

	@Override
	public List<ChangeReportCommentsModel> findAllComments(String asin, String country) {

		List<ChangeReportCommentsModel> comments = new ArrayList<>();
		String sql = CatalogDBQuery.changeReportComments(asin, country);

		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {

			comments.add(ChangeReportCommentsModel.build((Long) row.get("id"), (String) row.get("createdOn").toString(),
					(String) row.get("asin"), (String) row.get("country"), (String) row.get("comment"),
					(Long) row.get("userId"), (String) row.get("first_name"), (String) row.get("last_name"),
					(String) row.get("profile_image_url"), (String) row.get("reply"),
					(String) row.get("replyFirstName"), (String) row.get("replyLastName"),
					(String) row.get("replyProfileImageURL"),
					row.get("replyCreatedOn") == null ? null : (String) row.get("replyCreatedOn").toString()));
		}

		return comments;
	}

	@Override
	public Integer insertComment(ChangeReportCommentsModel model) {

		String sql = "Insert into ams.changereport_comments(comment, asin, country, userId) VALUES( '"
				+ model.getComment().replace("'", "\\'") + "', '" + model.getAsin() + "', '" + model.getCountry() + "',"
				+ model.getUserId() + ")";

		Integer updatedCount = redshiftTemplate.update(sql);

		if (updatedCount > 0) {
			sql = "UPDATE ams.t_asin_status SET actionid = 2 from ams.vw_asin_to_region_mapping A where A.asin_id = ams.t_asin_status.asinid and A.asin = '"
					+ model.getAsin() + "'";

			redshiftTemplate.update(sql);

			sql = "UPDATE ams.t_asin_status SET comment = '" + model.getComment()
					+ "' from ams.vw_asin_to_region_mapping A where A.asin_id = ams.t_asin_status.asinid and A.asin = '"
					+ model.getAsin() + "' AND ams.t_asin_status.date = cast(getdate() as date)";

			redshiftTemplate.update(sql);
		}

		return updatedCount;
	}

	@Override
	public Integer updateComment(ChangeReportCommentsModel model) {
		Long recordId = 0L;
		String comment = "";

		if (model.getId() != null && model.getId() > 0) {
			recordId = model.getId();
		}

		if (model.getComment() != null) {
			comment = model.getComment();
		}

		String sql = "UPDATE ams.changereport_comments SET comment = '" + comment + "', updatedOn = '" + DateUtil.now()
				+ "' where ID = " + recordId;

		return redshiftTemplate.update(sql);
	}

	@Override
	public Integer insertCommentReply(ChangeReportCommentsReplyModel model) {

		String sql = "Insert into ams.changereport_comments_replies(commentId, reply, userId) VALUES( '"
				+ model.getCommentId() + "', '" + model.getReply().replace("'", "\\'") + "'," + model.getUserId() + ")";

		return redshiftTemplate.update(sql);
	}

	@Override
	public List<ChangeReportAvailabilityModel> findAllAvailability(String asin, String country) {
		List<ChangeReportAvailabilityModel> availability = new ArrayList<>();
		String sql = CatalogDBQuery.getStandardizedAvailability(asin, country);

		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {

			availability.add(
					ChangeReportAvailabilityModel.build(row.get("id") == null ? "" : (String) row.get("id").toString(),
							row.get("consumerAvailability") == null ? ""
									: (String) row.get("consumerAvailability").toString(),
							row.get("orderpriority") == null ? "" : (String) row.get("orderpriority").toString()));
		}

		return availability;
	}

	@Override
	public Integer updateAsinSummaryAction(String id, String actionId, Boolean competitor) {

		String sql = "";
		if (!competitor) {
			sql = "UPDATE ams.t_asin_status SET actionid = :actionId WHERE id IN (:id)";
		} else {
			sql = "UPDATE ams.t_comp_asin_status SET actionid = :actionId WHERE id IN (:id)";
		}

		MapSqlParameterSource sqlParameterSource = new MapSqlParameterSource();
		sqlParameterSource.addValue("actionId", actionId);
		sqlParameterSource.addValue("id", id);

		return redshiftNamedJdbcTemplate.update(sql, sqlParameterSource);
	}

	@Override
	public Integer updateAsinSummaryActionByFilter(ChangeReportFilter filter) {

		Double minAvgPCOGS = 0.0;
		Double maxAvgPCOGS = 0.0;
		String platForm = "";

		if (filter.getMinAvgPCOGS() != null) {
			minAvgPCOGS = filter.getMinAvgPCOGS();
		}

		if (filter.getMaxAvgPCOGS() != null) {
			maxAvgPCOGS = filter.getMaxAvgPCOGS();
		}

		if (filter.getPlatForm() != null) {
			platForm = filter.getPlatForm();
		}

		boolean shouldAttachMetricWhereClause = filter.getMasterSetMetricFilters() != null
				&& !filter.getMasterSetMetricFilters().isEmpty();

		Pair<String,MapSqlParameterSource> query = CatalogDBQuery.updateAsinSummaryActionQuery(filter.getBusinessUnitId(), filter.getCompetitors(),
				filter.getPriorityChanges(), filter.getAsinIds(), filter.getStartDate(), filter.getEndDate(),
				minAvgPCOGS, maxAvgPCOGS, filter.getSegmentationFilters(), platForm, filter.getSegmentStatus(),
				filter.getFilterActionId(), shouldAttachMetricWhereClause, filter.getMasterSetMetricFilters(),
				filter.getActionId(), filter.getObsoleteAsinTypeId());

		return redshiftNamedJdbcTemplate.update(query.getLeft(), query.getRight());
	}

	@Override
	public List<ChangeReportStatusModel> getChangeDashboardStatus(ChangeReportFilter filter) {
		List<ChangeReportStatusModel> changeReportStatusData = new ArrayList<>();

		String changeTypeId = "";
		String platForm = "";
		String changeGroup = "";

		if (filter.getChangeTypeId() != null && filter.getChangeTypeId() != "") {
			changeTypeId = filter.getChangeTypeId();
		}

		if (filter.getPlatForm() != null) {
			platForm = filter.getPlatForm();
		}

		if (filter.getChangeGroup() != null && filter.getChangeGroup().size() > 0) {
			changeGroup = StringUtils.join(filter.getChangeGroup(), ",");
		}

		Pair<String,MapSqlParameterSource> sql = CatalogDBQuery.changeDashboardStatusQuery(filter.getBusinessUnitId(), filter.getCompetitors(),
				filter.getPriorityChanges(), filter.getAsinIds(), filter.getStartDate(), filter.getEndDate(),
				filter.getSegmentationFilters(), platForm, changeTypeId, filter.getSegmentStatus(),
				filter.getObsoleteAsinTypeId(), changeGroup);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			changeReportStatusData.add(
					ChangeReportStatusModel.buildStatus((Long) row.get("statusCount"), (String) row.get("actions")));
		}

		return changeReportStatusData;
	}

}