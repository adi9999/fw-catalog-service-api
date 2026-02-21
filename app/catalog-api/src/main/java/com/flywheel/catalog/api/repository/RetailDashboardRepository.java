/**
 * 
 */
package com.flywheel.catalog.api.repository;

import java.util.List;
import java.util.Map;

import com.flywheel.catalog.api.model.retaildashboard.AvailabilityStatusTrendModel;
import com.flywheel.catalog.api.model.retaildashboard.ChangesLevelASINSummaryModel;
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author fmushtaq
 *
 */
public interface RetailDashboardRepository {

	/**
	 * Retrieves availability status trend based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityStatusTrendModel> getAvailabilityStatusTrend(ChangeReportFilter filter);
	
	/**
	 * Retrieves changes level asin summary based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangesLevelASINSummaryModel> getChangesLevelASINSummary(ChangeReportFilter filter);
	
	/**
	 * Retrieves changes level asin summary export query based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	String exportChangesLevelASINSummary(ChangeReportFilter filter);
	
	/**
	 * Retrieves list of asins
	 * 
	 * @param sql
	 * @return
	 */
	List<Map<String, Object>> getASINSOnFilter(String sql);

}
