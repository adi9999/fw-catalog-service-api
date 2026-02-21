package com.flywheel.catalog.api.service;

import java.util.List;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthResultModel;
import com.flywheel.commons.filter.ReportDataHealthFilter;

/**
 * @author z.shahid
 * 
 */

public interface ReportPODataHealthService {

	/**
	 * Retrieves health status of PO data based on filter values
	 * 
	 * @param filter
	 * 
	 * @return List<ReportDataHealthResultModel>
	 */
	List<ReportDataHealthResultModel> getReportDataHealth(ReportDataHealthFilter filter);
	
	/**
	 * Export health status of PO data based on filter values
	 * 
	 * @param filter
	 * 
	 * @return String
	 */
	String getReportDataHealthExport(ReportDataHealthFilter filter);
}
