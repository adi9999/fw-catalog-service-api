/**
 * 
 */
package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.retaildashboard.AvailabilityStatusTrendModel;
import com.flywheel.catalog.api.model.retaildashboard.ChangesLevelASINSummaryModel;
import com.flywheel.catalog.api.repository.RetailDashboardRepository;
import com.flywheel.commons.dbquery.RetailDashboardDBQuery;
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author fmushtaq
 *
 */
@Repository
public class RetailDashboardRepositoryImpl implements RetailDashboardRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Override
	public List<AvailabilityStatusTrendModel> getAvailabilityStatusTrend(ChangeReportFilter filter) {
		List<AvailabilityStatusTrendModel> trend = new ArrayList<>();
		String sql = RetailDashboardDBQuery.availabilityStatusTrendQuery(filter);

		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {
			trend.add(AvailabilityStatusTrendModel.build((String) row.get("download_date"), (String) row.get("actions"),
					(String) row.get("asinCount").toString()));
		}
		return trend;
	}

	@Override
	public List<ChangesLevelASINSummaryModel> getChangesLevelASINSummary(ChangeReportFilter filter) {

		List<ChangesLevelASINSummaryModel> summary = new ArrayList<>();
		String sql = RetailDashboardDBQuery.changeGroupLevelGridQuery(filter);

		String actualSQL = (String) redshiftTemplate.queryForObject(sql, null, String.class);

		List<Map<String, Object>> rows = redshiftTemplate.queryForList(actualSQL);

		for (Map<String, Object> row : rows) {
			summary.add(ChangesLevelASINSummaryModel.build((String) row.get("changegroup"),
					(String) row.get("changetypeid").toString(), (String) row.get("changetype"),
					(String) row.get("health"), (String) row.get("asinCount").toString(),
					(String) row.get("ACTION REQUIRED").toString(), (String) row.get("CONVERTED").toString(),
					(String) row.get("CRAP").toString(), (String) row.get("DISCONTINUED").toString(),
					(String) row.get("FIXED").toString(), (String) row.get("IN PROGRESS").toString(),
					(String) row.get("NO ACTION REQUIRED").toString(), (String) row.get("OPPORTUNITY").toString(),
					(String) row.get("RAISED WITH CLIENT").toString()

			));
		}
		return summary;
	}

	@Override
	public String exportChangesLevelASINSummary(ChangeReportFilter filter) {
		String sql = RetailDashboardDBQuery.changeGroupLevelGridQuery(filter);

		String actualSQL = (String) redshiftTemplate.queryForObject(sql, null, String.class);

		return actualSQL;
	}

	@Override
	public List<Map<String, Object>> getASINSOnFilter(String sql) {

		return redshiftTemplate.queryForList(sql);
	}

}
