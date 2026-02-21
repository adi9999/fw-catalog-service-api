package com.flywheel.catalog.api.service;

import java.io.InputStream;
import java.util.List;

import com.flywheel.catalog.api.ChangeReportAvailabilityModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportASINDetailModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportActionModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportDashboardModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportDetailChartModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportMainDashboardModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportAvailabilityChartModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsReplyModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportStatusModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportSummaryModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateDetailsModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusByFilterModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusModel;
import com.flywheel.catalog.api.model.changereport.ChangeTypePriorityLevelModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.model.resource.asin.AsinListResourceModel;
import com.flywheel.commons.model.resource.asin.AsinResourceModel;
import com.flywheel.commons.model.resource.changetype.ChangeTypeResourceModel;

/**
 * @author mhameed
 *
 */
public interface ChangeReportService {

	/**
	 * Retrieves all change report records based on provided filter and paging
	 * attributes
	 * 
	 * @param filter
	 * @return
	 */
	PaginationList<ChangeReportModel> findAll(ChangeReportFilter filter);

	/**
	 * Retrieves all change report summary records based on provided filter and
	 * paging attributes
	 * 
	 * @param filter
	 * @return
	 */
	PaginationList<ChangeReportSummaryModel> findAllSummaryData(ChangeReportFilter filter);

	/**
	 * Find all asins by business unit user
	 * 
	 * @param businessUnitUserId
	 * @return
	 */
	AsinListResourceModel findAsinsByBusinessUnitUser(Long businessUnitUserId);

	/**
	 * Retrieves all change report status based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportStatusModel> getStatus(ChangeReportFilter filter);

	/**
	 * Retrieves all asins based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	List<AsinResourceModel> findAllAsins(ChangeReportFilter filter);

	/**
	 * Retrieves all platforms based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	List<String> findAllPlatforms(ChangeReportFilter filter);

	/**
	 * Retrieves all priority levels
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeTypePriorityLevelModel> findAllPriorityLevels();

	/**
	 * Retrieves all change types based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeTypeResourceModel> findAllChangeTypes(ChangeReportFilter filter);

	/**
	 * Retrieves all change types based on provided filter for po
	 *
	 * @param filter
	 * @return
	 */
	List<ChangeTypeResourceModel> findAllChangeTypesForPO(ChangeReportFilter filter);

	/**
	 * Retrieves change report main dashboard data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportMainDashboardModel> getMainDashboardData(ChangeReportFilter filter);
	
	/**
	 * Retrieves change report dashboard data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportDashboardModel> getDashboardData(ChangeReportFilter filter);

	/**
	 * Update change report status based on provided attributes
	 * 
	 * 
	 * @return
	 */
	Integer updateStatus(ChangeReportUpdateStatusModel crusModel);

	/**
	 * Update change report status across all pages
	 * 
	 * 
	 * @return
	 */
	Boolean updateStatusByFilter(ChangeReportUpdateStatusByFilterModel crusModel);

	/**
	 * Update change report details based on provided attributes
	 * 
	 * 
	 * @return
	 */
	Boolean updateDetails(ChangeReportUpdateDetailsModel crusModel);

	/**
	 * Exports all change report data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportChangeReport(ChangeReportFilter filter);
	
	/**
	 * Exports all change report data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportChangeReportAllColumns(ChangeReportFilter filter);

	/**
	 * Retrieves change report asin details chart based on provided filter
	 * attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportDetailChartModel> getASINChartData(ChangeReportFilter filter);

	/**
	 * Retrieves change report asin details based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportASINDetailModel> getASINDetailData(ChangeReportFilter filter);

//	/**
//	 * Retrieves change report configurations
//	 *
//	 * @return
//	 */
//	List<ChangeReportConfigModel> getChangeReportConfigurations(ChangeReportFilter filter);

//	/**
//	 * Updates change report configuration
//	 *
//	 * @param id
//	 * @param priority
//	 * @return
//	 */
//	Boolean updateChangeReportConfiguration(String id, Boolean priority, Integer priority_level_id);

	/**
	 * Retrieves change report standardized availability chart based on provided
	 * filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportAvailabilityChartModel> getStandardizedAvailabilityChartData(ChangeReportFilter filter);

	/**
	 * Retrieves all change type actions
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportActionModel> findAllActions();

	/**
	 * Retrieves all change type comments
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportCommentsModel> findAllComments(String asin, String country);

	/**
	 * Insertion of change report comment based on provided attributes
	 * 
	 * 
	 * @return
	 */
	Integer insertComment(ChangeReportCommentsModel model);

	/**
	 * Update of change report comment based on provided attributes
	 * 
	 * 
	 * @return
	 */
	Integer updateComment(ChangeReportCommentsModel model);

	/**
	 * Retrieves all consumer availability
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportAvailabilityModel> findAllAvailability(String asin, String country);
	
	/**
	 * Updates asin summary action
	 * 
	 * @param id
	 * @param actionId
	 * @return
	 */
	Integer updateAsinSummaryAction(String id, String actionId, Boolean competitor);
	
	/**
	 * Updates asin summary action by filter
	 * 
	 * @param id
	 * @param actionId
	 * @return
	 */
	Integer updateAsinSummaryActionByFilter(ChangeReportFilter filter);
	
	/**
	 * Exports all change report summary data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportChangeReportSummary(ChangeReportFilter filter);
	
	/**
	 * Insertion of change report comment reply on provided attributes
	 * 
	 * 
	 * @return
	 */
	Integer insertCommentReply(ChangeReportCommentsReplyModel model);
	
	/**
	 * Imports file with asin status to bulk upload
	 * 
	 * @param inputStream
	 * @return
	 */
	String importAsinSegmentationSummary(InputStream inputStream, Long userId, Boolean competitors);
	
	/**
	 * Imports file with asin status to bulk upload
	 * 
	 * @param inputStream
	 * @return
	 */
	String importChangeReportStatus(InputStream inputStream);
	
	/**
	 * Imports file with asin comments to bulk upload
	 * 
	 * @param inputStream
	 * @return
	 */
	String importAsinAvailabilityPriceComment(InputStream inputStream, Long userId, Boolean competitors);
	
	/**
	 * Retrieves all change dashboard actions
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportActionModel> findAllChangeDashboardActions();
	
	/**
	 * Retrieves all change dasboard status based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportStatusModel> getChangeDashboardStatus(ChangeReportFilter filter);
}
