/**
 * 
 */
package com.flywheel.catalog.api.service;

import java.io.InputStream;
import java.util.List;

import com.flywheel.catalog.api.model.retaildashboard.AvailabilityStatusTrendModel;
import com.flywheel.catalog.api.model.retaildashboard.ChangesLevelASINSummaryModel;
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author fmushtaq
 *
 */
public interface RetailDashboardService {

	/**
	 * Retrieves availability status trend data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityStatusTrendModel> getAvailabilityStatusTrendData(ChangeReportFilter filter);
	
	/**
	 * Retrieves changes level asin summary data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangesLevelASINSummaryModel> getChangesLevelASINSummaryData(ChangeReportFilter filter);
	
	/**
	 * Exports all changes level asin summary data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportChangesLevelASINSummary(ChangeReportFilter filter);
	
	/**
	 * Exports all asins based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportAsins(ChangeReportFilter filter);
	
	/**
	 * Imports file with asin comments and RBS ticket number for bulk upload
	 * 
	 * @param inputStream
	 * @param userId
	 * @param competitors
	 * @return
	 */
	String importAsinsWithCommentAndRBSNumber(InputStream inputStream, Long userId, Boolean competitors);

}
