package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.commons.filter.ReportDataHealthFilter;

/**
 * @author z.shahid
 *
 */

public interface ReportPODataHealthRepository
{

	/**
	 * Retrieves Report PO Data Health based on filter values
	 * 
	 * @param filter
	 * @return
	 */
	List<ReportDataHealthModel> getReportDataHealth(ReportDataHealthFilter filter);
	
	/**
	 * Export Report PO Data Health based on filter values
	 * 
	 * @param filter
	 * @return
	 */
	String getReportDataHealthExport(ReportDataHealthFilter filter);
}
