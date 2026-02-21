package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.validation.constraints.NotNull;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.catalog.api.repository.ReportDataHealthAggBURepository;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.filter.ReportDataHealthFilter;

/**
 * @author aasghar
 * 
 */

@Repository
public class ReportDataHealthAggBURepositoryImpl implements ReportDataHealthAggBURepository {

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate redshiftTemplate;
	
	public static final String LIMITED_QUERY_AGG_BU = "SELECT B.name AS client_account_name, A.*, C.name AS business_unit_name FROM archive.data_health_check_logs A JOIN ams.t_client_account B ON A.clientaccount_bk = B.id JOIN ams.t_business_unit C ON A.businessunit_id = C.id WHERE B.is_active = 'Y' AND C.is_deleted = 'N' AND %s AND A.businessunit_id IN ( :businessUnitIds ) %s";
	public static final String BU_LEVEL_QUERY_AGG_BU = "SELECT B.name AS client_account_name, A.*, C.name AS business_unit_name FROM archive.data_health_check_logs A JOIN ams.t_client_account B ON A.clientaccount_bk = B.id JOIN ams.t_business_unit C ON A.businessunit_id = C.id WHERE B.is_active = 'Y' AND C.is_deleted = 'N' AND A.businessunit_id IN ( :businessUnitIds ) %s";

	
	@Override
	public List<ReportDataHealthModel> getAggBUsReportDataHealth(@NotNull ReportDataHealthFilter filter) {
		List<ReportDataHealthModel> reportDataHealthModels = new ArrayList<>();
		
		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();

		final String query = generateQueryFromFilter(filter);

		MapSqlParameterSource mapSqlParameterSource = new MapSqlParameterSource();
		mapSqlParameterSource.addValue("businessUnitIds", Arrays.asList(aggBUIds.split(",")));
		mapSqlParameterSource.addValue("clientAccountIds", filter.getClientAccountIds());
		mapSqlParameterSource.addValue("interval", filter.getInterval().toString());
		mapSqlParameterSource.addValue("distributorview", filter.getDistributorView());

		List<Map<String, Object>> resultRows = redshiftTemplate.queryForList(query,mapSqlParameterSource);

		resultRows.forEach(row -> reportDataHealthModels.add(ReportDataHealthModel.build(row)));

		return reportDataHealthModels;
	}
	
	protected String generateQueryFromFilter(ReportDataHealthFilter filter) {
		
		final String CLIENT_ACCOUNT_FILTER = filter.getClientAccountIds() != null && !filter.getClientAccountIds().isEmpty()
						? "AND clientaccount_bk IN (:clientAccountIds)"
						: StringUtils.EMPTY;

		final String INTERVAL_AND_DISTRIBUTOR_VIEW_FILTER = filter.getClientCategory() == ClientAccountCategory.PREMIUM
				? "\"interval\" = :interval AND distributorview = :distributorview"
				: "(\"interval\" = :interval OR \"interval\" = '') AND (distributorview = :distributorview OR distributorview = '')";


		if (filter.getRequiredBusinessUnitLevelDataOnly())
			return String.format(BU_LEVEL_QUERY_AGG_BU,CLIENT_ACCOUNT_FILTER);
		else
			return String.format(LIMITED_QUERY_AGG_BU, INTERVAL_AND_DISTRIBUTOR_VIEW_FILTER, CLIENT_ACCOUNT_FILTER);
	}

}
