package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import com.flywheel.commons.datatype.ClientAccountCategory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.catalog.api.repository.ReportDataHealthRepository;
import com.flywheel.commons.filter.ReportDataHealthFilter;

/**
 * @author oharoon
 *
 */

@Repository
public class ReportDataHealthRepositoryImpl implements ReportDataHealthRepository {

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate redshiftTemplate;

	@Override
	public List<ReportDataHealthModel> getReportDataHealth(ReportDataHealthFilter filter) {

		List<ReportDataHealthModel> models = new ArrayList<>();

		MapSqlParameterSource mapSqlParameterSource = new MapSqlParameterSource();
		mapSqlParameterSource.addValue("businessunitId", filter.getBusinessUnitId());
		mapSqlParameterSource.addValue("clientAccountIds", filter.getClientAccountIds());
		mapSqlParameterSource.addValue("interval", filter.getInterval().toString());
		mapSqlParameterSource.addValue("distributorview", filter.getDistributorView());

		final String query = generateQueryFromFilter(filter);

		List<Map<String, Object>> resultRows = redshiftTemplate.queryForList(query,mapSqlParameterSource);

		resultRows.forEach(row -> models.add(ReportDataHealthModel.build(row)));

		return models;
	}

	protected String generateQueryFromFilter(ReportDataHealthFilter filter) {

		final String LIMITED_QUERY = "SELECT B.name client_account_name, A.* FROM archive.data_health_check_logs A JOIN ams.t_client_account B ON A.clientaccount_bk = B.id WHERE B.is_active = 'Y' AND %s AND businessunit_id = :businessunitId %s";
		final String BU_LEVEL_QUERY = "SELECT B.name client_account_name, A.* FROM archive.data_health_check_logs A JOIN ams.t_client_account B ON A.clientaccount_bk = B.id WHERE B.is_active = 'Y' AND businessunit_id = :businessunitId %s";

		final String CLIENT_ACCOUNT_FILTER = filter.getClientAccountIds() != null
				&& !filter.getClientAccountIds().isEmpty()
						? "AND clientaccount_bk IN (:clientAccountIds)"
						: StringUtils.EMPTY;

		final String INTERVAL_AND_DISTRIBUTOR_VIEW_FILTER = filter.getClientCategory() == ClientAccountCategory.PREMIUM
				? "\"interval\" = :interval AND distributorview = :distributorview"
				: "(\"interval\" = :interval OR \"interval\" = '') AND (distributorview = :distributorview OR distributorview = '')";

		if (filter.getRequiredBusinessUnitLevelDataOnly())
			return String.format(BU_LEVEL_QUERY, CLIENT_ACCOUNT_FILTER);
		else
			return String.format(LIMITED_QUERY, INTERVAL_AND_DISTRIBUTOR_VIEW_FILTER,
					CLIENT_ACCOUNT_FILTER);
	}

}