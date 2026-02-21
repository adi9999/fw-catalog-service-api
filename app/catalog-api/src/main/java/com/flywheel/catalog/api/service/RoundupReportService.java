package com.flywheel.catalog.api.service;

import java.util.List;
import java.util.Map;

import com.flywheel.commons.datatype.PaginationList;
import org.apache.commons.lang3.tuple.Pair;

import com.flywheel.catalog.api.model.roundup.CurrentVsPreviousModel;
import com.flywheel.catalog.api.model.roundup.DistributorViewMaxDatesModel;
import com.flywheel.commons.filter.RoundupReportFilter;

/**
 * @author akhawar
 */

public interface RoundupReportService {

	/**
	 * Generates the maximum available dates per interval as per the provided filter
	 * attributes. This should not be used any longer. Should be removed after usage
	 * confirmation from the UI.
	 */
	@Deprecated
	Map<String, String> getMaxDatesWithKey(RoundupReportFilter filter);

	/**
	 * Generates an export file as per filter attributes and returns the resultant
	 * URL.
	 */
	String generateExportByFilter(RoundupReportFilter filter);

	/**
	 * Generates the response for YOY/POP Graph along with Metric, ASP, and
	 * MTD-FYTD-LFYTD summary tiles as per provided filter attributes.
	 */
	Map<String, Object> getTilesAndGraph(RoundupReportFilter filter, String authToken);

	/**
	 * Calculates the YOY and POP % comparison data for round up report across
	 * provided business units and based on other filter attributes
	 * 
	 * @param filter
	 * @param aggBUIds
	 * @param authToken
	 * @return
	 */
	Pair<List<CurrentVsPreviousModel>, List<CurrentVsPreviousModel>> retrieveYoyAndPopGraphData(
			RoundupReportFilter filter, String aggBUIds, String authToken);

	/**
	 * Generates the response for Metric, ASP, and MTD-FYTD-LFYTD summary tiles as
	 * per provided filter attributes.
	 */
	Map<String, Object> getSummaryWidgets(RoundupReportFilter filter);

	/**
	 * Generates a list of DistributorViewMaxDatesModel providing the latest
	 * available dates as per filter attributes per distributor view and interval.
	 */
	List<DistributorViewMaxDatesModel> getDistributorViewMaxDates(RoundupReportFilter filter);

	/**
	 * Retrieves the common latest available dates across provided business units
	 * per distributor view per interval and based on other filter attributes
	 * 
	 * @param filter
	 * @param aggBUIds
	 * @return
	 */
	List<DistributorViewMaxDatesModel> getDistributorViewMaxDates(RoundupReportFilter filter, String aggBUIds);

	/**
	 * Generates the response for ASIN grid for the Roundups as per provided filter
	 * attributes.
	 */
	PaginationList<CurrentVsPreviousModel> getReportMetricsByAsin(RoundupReportFilter filter);

	/**
	 * Generates the response for Category, SubCategory, and Segment grids for the
	 * Roundups as per provided filter attributes.
	 */
	Map<String, List<CurrentVsPreviousModel>> getReportMetricsBySegment(RoundupReportFilter filter);

	/**
	 * Calculates the round up report data aggregated/based on Category,
	 * SubCategory, and Segment level across provided business units and based on
	 * other filter attributes
	 * 
	 * @param filter
	 * @param aggBUIds
	 * @return
	 */
	Map<String, List<CurrentVsPreviousModel>> getDataByCategorySubCategorySegment(RoundupReportFilter filter,
			String aggBUIds, String authToken);

	/**
	 * Calculates the round up report data aggregated/based on Asin level across
	 * provided business units and based on other filter attributes
	 * 
	 * @param filter
	 * @param aggBUIds
	 * @return
	 */
	PaginationList<CurrentVsPreviousModel> getDataByAsin(RoundupReportFilter filter, String aggBUIds, String authToken);

	/**
	 * Calculates/Exports the round up report data aggregated/based on Asin level
	 * across provided business units and based on other filter attributes
	 * 
	 * @param filter
	 * @param aggBUIds
	 * @return
	 */
	String exportDataByAsin(RoundupReportFilter filter, String aggBUIds);

	/**
	 * provides platform for RoundUp screen.
	 *
	 * @param businessUnitID
	 */
	List<String> getPlatform(Long businessUnitID);

	List<String> getAggPlatform(String aggBUIds);
}