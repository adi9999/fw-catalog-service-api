package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.commons.filter.ReportDataHealthFilter;

/**
 * @author oharoon
 *
 */

public interface ReportDataHealthRepository
{

	/**
	 * Retrieves Report Data Health based on filter values
	 * 
	 * @param filter
	 * @return
	 */
	List<ReportDataHealthModel> getReportDataHealth(ReportDataHealthFilter filter);

}
