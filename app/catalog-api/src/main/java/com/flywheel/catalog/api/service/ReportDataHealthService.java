package com.flywheel.catalog.api.service;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthResultModel;
import com.flywheel.commons.filter.ReportDataHealthFilter;

/**
 * @author oharoon
 * 
 */

public interface ReportDataHealthService {

	/**
	 * Retrieves health status of data based on filter values
	 * 
	 * @param filter
	 * 
	 * @return List<ReportDataHealthResultModel>
	 */
	List<ReportDataHealthResultModel> getReportDataHealth(ReportDataHealthFilter filter);
	
	/**
	 * Export health status of data based on filter values
	 * 
	 * @param filter
	 * 
	 * @return String
	 */
	String getReportDataHealthExport(ReportDataHealthFilter filter) throws JsonProcessingException;
	
	/**
	 * Retrieves health status of data based on filter values for aggregated business units
	 * 
	 * @param filter
	 * 
	 * 
	 * @return List<ReportDataHealthResultModel>
	 */
	List<ReportDataHealthResultModel> getAggBUsReportDataHealth(ReportDataHealthFilter filter);
	
	/**
	 * Export health status of data based on filter values for aggregated business units
	 * 
	 * @param filter
	 * 
	 * 
	 * @return String
	 */
	String getAggBUsReportDataHealthExport(ReportDataHealthFilter filter) throws JsonProcessingException;
	
}
