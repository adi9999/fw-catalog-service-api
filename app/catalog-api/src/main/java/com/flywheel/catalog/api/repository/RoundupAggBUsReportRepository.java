package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.roundup.CurrentVsPreviousModel;
import com.flywheel.catalog.api.model.roundup.DistributorViewMaxDatesModel;
import com.flywheel.commons.filter.RoundupReportFilter;

/**
 * 
 * @author mhameed
 *
 */
public interface RoundupAggBUsReportRepository {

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
	 * Pulls the metric aggregates for current period, the previous period, and the
	 * last period against the provided filter attributes. Leverages a database Temp
	 * Table.
	 *
	 * @param filter
	 * @param tempTableName
	 */
	List<CurrentVsPreviousModel> getReportMetricsForCurrentVsLast(RoundupReportFilter filter, String tempTableName);

	/**
	 * Calculates the round up report data aggregated/based on Category,
	 * SubCategory, and Segment level across provided business units and based on
	 * other filter attributes
	 * 
	 * @param filter
	 * @param tempTableName
	 * @param aggBUIds
	 * @return
	 */
	List<CurrentVsPreviousModel> getDataByCategorySubCategorySegment(RoundupReportFilter filter, String tempTableName,
			String aggBUIds);

	/**
	 * Calculates the round up report data aggregated/based on Asin level across
	 * provided business units and based on other filter attributes
	 * 
	 * @param filter
	 * @param tempTableName
	 * @param aggBUId
	 * @return
	 */
	List<CurrentVsPreviousModel> getDataByAsin(RoundupReportFilter filter, String tempTableName, String aggBUId);

	/**
	 * Creates a temp table to be used in the calculation of YOY and POP %
	 * comparison data for round up report across provided business units and based
	 * on other filter attributes
	 * 
	 * @param filter
	 * @param aggBUIds
	 * @return
	 */
	String generateTempTable(RoundupReportFilter filter, String aggBUIds);

	/**
	 * Drops the provided table (Temporary Table) if it exists.
	 *
	 * @param tableName
	 */
	void dropTempTable(String tableName);

    List<String> getAggPlatform(String aggBUIds);
}
