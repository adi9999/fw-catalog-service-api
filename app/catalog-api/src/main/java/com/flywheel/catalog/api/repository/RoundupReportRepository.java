package com.flywheel.catalog.api.repository;

import java.util.List;
import java.util.Map;

import com.flywheel.catalog.api.model.roundup.CurrentVsPreviousModel;
import com.flywheel.catalog.api.model.roundup.DistributorViewMaxDatesModel;
import com.flywheel.commons.filter.RetailDashboardsFilter;
import com.flywheel.commons.filter.RoundupReportFilter;

/**
 * @author akhawar
 */

public interface RoundupReportRepository {

	/**
	 * Pulls the metric averages for current period, the previous period, and the
	 * last period against the provided filter attributes. Leverages a database Temp
	 * Table.
	 *
	 * @param filter
	 * @param tempTableName
	 */
	List<CurrentVsPreviousModel> getReportMetricsCurrentVsPreviousAvg(RoundupReportFilter filter, String tempTableName);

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
	 * Pulls the metric aggregates for MTD, FYTD, and LFYTD against the provided
	 * filter attributes. Leverages a database Temp Table.
	 *
	 * @param filter
	 * @param tempTableName
	 */
	List<CurrentVsPreviousModel> getReportMetricsForFiscalAndMonthToDates(RoundupReportFilter filter,
																		  String tempTableName);

	/**
	 * Pulls the metric aggregates at ASIN level for current period, the previous
	 * period, and the last period against the provided filter attributes. Leverages
	 * a database Temp Table.
	 *
	 * @param filter
	 * @param tempTableName
	 */
	List<CurrentVsPreviousModel> getReportMetricsByAsin(RoundupReportFilter filter, String tempTableName);

	/**
	 * Pulls the metric aggregates at Category, Subcategory, and Segment level for
	 * current period, the previous period, and the last period against the provided
	 * filter attributes. Leverages a database Temp Table.
	 *
	 * @param filter
	 * @param tempTableName
	 */
	List<CurrentVsPreviousModel> getReportMetricsBySegment(RoundupReportFilter filter, String tempTableName);

	/**
	 * Pulls the latest available dates per distributor view per interval as per the
	 * filter attributes. Leverages a database Temp Table.
	 *
	 * @param filter
	 */
	List<DistributorViewMaxDatesModel> getDistributorViewMaxDates(RoundupReportFilter filter);

	/**
	 * Pulls the latest available dates per interval as per the filter attributes.
	 *
	 * This has been deprecated and is to be removed after usage confirmation.
	 *
	 * @param filter
	 */
	@Deprecated
	Map<String, String> getMaxDatesWithKey(RoundupReportFilter filter);

	/**
	 * Generates a temporary table comprising of all target ASINs and other
	 * attributes to be used in VC side queries and returns the name against created
	 * table.
	 *
	 * @param filter
	 */
	String  generateTempTable(RetailDashboardsFilter filter);

	/**
	 * Drops the provided table (Temporary Table) if it exists.
	 *
	 * @param tableName
	 */
	void dropTempTable(String tableName);

	/**
	 * provides platform for RoundUp screen.
	 *
	 * @param businessUnitID
	 */
	List<String> getPlatform(Long businessUnitID);
}
