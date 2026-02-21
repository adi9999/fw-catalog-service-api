package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.commons.filter.ReportDataHealthFilter;

/**
 * @author aasghar
 * 
 */

public interface ReportDataHealthAggBURepository {
	
	
	/**
	 * Retrieves Report Data Health based on filter values for aggregated business units
	 * 
	 * @param filter
	 * 
	 * @return
	 */
	List<ReportDataHealthModel> getAggBUsReportDataHealth(ReportDataHealthFilter filter);

}
