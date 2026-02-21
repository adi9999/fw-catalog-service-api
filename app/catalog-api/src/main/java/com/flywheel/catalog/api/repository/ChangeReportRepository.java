package com.flywheel.catalog.api.repository;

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
import com.flywheel.commons.model.resource.asin.AsinResourceModel;
import com.flywheel.commons.model.resource.changetype.ChangeTypeResourceModel;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

/**
 * @author mhameed
 *
 */
public interface ChangeReportRepository {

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
	 * Retrieves all platforms based on provided business unit
	 * 
	 * @param filter
	 * @return
	 */
	List<String> findAllPlatforms(ChangeReportFilter filter);

	/**
	 * Retrieves all change types based on provided business unit
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeTypeResourceModel> findAllChangeTypes(ChangeReportFilter filter);

	/**
	 * Retrieves all change types based on provided business unit for po
	 *
	 * @param filter
	 * @return
	 */
	List<ChangeTypeResourceModel> findAllChangeTypesForPO(ChangeReportFilter filter);

	/**
	 * Retrieves change report main dashboard based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportMainDashboardModel> getMainDashboardData(ChangeReportFilter filter);
	
	/**
	 * Retrieves change report dashboard based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportDashboardModel> getDashboardData(ChangeReportFilter filter);

	/**
	 * update change report status based on provided attributes
	 * 
	 * 
	 * @return
	 */
	Integer updateStatus(ChangeReportUpdateStatusModel crusModel);

	/**
	 * update change report status across all
	 * 
	 * 
	 * @return
	 */
	Boolean updateStatusByFilter(ChangeReportUpdateStatusByFilterModel cursModel);

	/**
	 * update change report detail based on provided attributes
	 * 
	 * 
	 * @return
	 */
	Boolean updateDetails(ChangeReportUpdateDetailsModel crudModel);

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

	/**
	 * Creates change report query based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	Pair<String, MapSqlParameterSource> getChangeReportQuery(ChangeReportFilter filter);

	/**
	 * Creates change report summary query based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	Pair<String, MapSqlParameterSource> getChangeReportSummaryQuery(ChangeReportFilter filter);

//	/**
//	 * Retrieves change report configurations
//	 *
//	 * @return
//	 */
//	List<ChangeReportConfigModel> getChangeReportConfigurations(ChangeReportFilter filter);
//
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
	 * Retrieves all priority levels
	 * 
	 * @return
	 */
	List<ChangeTypePriorityLevelModel> findAllPriorityLevel();

	/**
	 * Retrieves all change type actions
	 * 
	 * @return
	 */
	List<ChangeReportActionModel> findAllActions();

	/**
	 * Retrieves all change type comments based upon asin
	 * 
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
	 * Insertion of change report comment based on provided attributes
	 * 
	 * 
	 * @return
	 */
	Integer insertCommentReply(ChangeReportCommentsReplyModel model);

	/**
	 * Retrieves all consumer availability
	 * 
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
	 * @return
	 */
	Integer updateAsinSummaryActionByFilter(ChangeReportFilter filter);
	
	/**
	 * Retrieves all change dashboard actions
	 * 
	 * @return
	 */
	List<ChangeReportActionModel> findAllChangeDashboardActions();
	
	/**
	 * Retrieves all change dashboard status based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ChangeReportStatusModel> getChangeDashboardStatus(ChangeReportFilter filter);
}
