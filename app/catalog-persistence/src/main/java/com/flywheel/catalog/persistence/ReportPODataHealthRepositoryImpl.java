package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.flywheel.commons.datatype.ClientAccountCategory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.catalog.api.repository.ReportPODataHealthRepository;
import com.flywheel.commons.filter.ReportDataHealthFilter;

/**
 * @author z.shahid
 *
 */

@Repository
public class ReportPODataHealthRepositoryImpl implements ReportPODataHealthRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Override
	public List<ReportDataHealthModel> getReportDataHealth(ReportDataHealthFilter filter) {

		List<ReportDataHealthModel> models = new ArrayList<>();

		final String query = generateQueryFromFilter(filter);

		List<Map<String, Object>> resultRows = redshiftTemplate.queryForList(query);

		resultRows.forEach(row -> models.add(ReportDataHealthModel.buildPOModel(row)));

		return models;
	}

	public String generateQueryFromFilter(ReportDataHealthFilter filter) {

		final String LIMITED_QUERY = "SELECT client_account.name client_account_name, limitedResult.* FROM ( SELECT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",listagg(temp.date_sk,',') within group (order by temp.date_sk DESC) as detailed_log FROM ( SELECT DISTINCT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk, rank() over(partition by businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ORDER BY date_sk DESC) as r_no FROM archive.data_health_check_logs_po GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk ) as temp WHERE r_no <= 40 GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ) limitedResult JOIN ams.t_client_account client_account ON limitedResult.clientaccount_bk = client_account.id WHERE client_account.is_active = 'Y' AND %s AND businessunit_id = %d %s";
		final String BU_LEVEL_QUERY = "SELECT client_account.name client_account_name, buLevelResult.* FROM ( SELECT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",listagg(temp.date_sk,',') within group (order by temp.date_sk DESC) as detailed_log FROM ( SELECT DISTINCT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk, rank() over(partition by businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ORDER BY date_sk DESC) as r_no FROM archive.data_health_check_logs_po GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk ) as temp WHERE r_no <= 40 GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ) buLevelResult JOIN ams.t_client_account client_account ON buLevelResult.clientaccount_bk = client_account.id WHERE client_account.is_active = 'Y' AND businessunit_id = %d %s";

		final String CLIENT_ACCOUNT_FILTER = filter.getClientAccountIds() != null
				&& !filter.getClientAccountIds().isEmpty()
						? String.format("AND clientaccount_bk IN (%s)",
								StringUtils.join(filter.getClientAccountIds(), ","))
						: StringUtils.EMPTY;

		final String INTERVAL_FILTER = filter.getClientCategory() == ClientAccountCategory.PREMIUM
				? String.format("\"interval\" = '%s'", filter.getInterval().toString(),
						filter.getDistributorView())
				: String.format(
						"(\"interval\" = '%s' OR \"interval\" = '')",
						filter.getInterval().toString(), filter.getDistributorView());

		if (filter.getRequiredBusinessUnitLevelDataOnly())
			return String.format(BU_LEVEL_QUERY, filter.getBusinessUnitId(), CLIENT_ACCOUNT_FILTER);
		else
			return String.format(LIMITED_QUERY, INTERVAL_FILTER, filter.getBusinessUnitId(),CLIENT_ACCOUNT_FILTER);
	}

	@Override
	public String getReportDataHealthExport(ReportDataHealthFilter filter) {

		final String query = generateExportQueryFromFilter(filter);

		return query;
	}

	public String generateExportQueryFromFilter(ReportDataHealthFilter filter) {

		final String exportQuery = " SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin"
				+ "\n FROM archive.data_health_check_logs_po dh"
				+ "\n JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk"
				+ "\n WHERE businessunit_id = %d %s and \"interval\" = 'WEEKLY'"
				+ "\n UNION ALL"
				+ "\n SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin"
				+ "\n FROM archive.data_health_check_logs_po dh"
				+ "\n JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk"
				+ "\n WHERE businessunit_id = %d %s and \"interval\" = 'MONTHLY'"
				+ "\n UNION ALL"
				+ "\n SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin"
				+ "\n FROM archive.data_health_check_logs_po dh"
				+ "\n JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk"
				+ "\n WHERE businessunit_id = %d %s and \"interval\" = 'DAILY'";

		final String CLIENT_ACCOUNT_FILTER = filter.getClientAccountIds() != null
				&& !filter.getClientAccountIds().isEmpty()
						? String.format("AND ca.clientaccount_bk IN (%s)",
								StringUtils.join(filter.getClientAccountIds(), ","))
						: StringUtils.EMPTY;

		return String.format(exportQuery, filter.getBusinessUnitId(), CLIENT_ACCOUNT_FILTER,
				filter.getBusinessUnitId(), CLIENT_ACCOUNT_FILTER, filter.getBusinessUnitId(),
				CLIENT_ACCOUNT_FILTER,filter.getBusinessUnitId(),
				CLIENT_ACCOUNT_FILTER);

	}

}