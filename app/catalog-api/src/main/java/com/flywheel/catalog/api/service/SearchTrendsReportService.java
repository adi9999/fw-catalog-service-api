package com.flywheel.catalog.api.service;

import java.util.List;

import com.flywheel.catalog.api.model.searchtrends.SearchTrendsReportDataModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.SearchTrendsReportFilter;

/**
 * @author oharoon
 * 
 */

public interface SearchTrendsReportService
{
	/**
	 * Retrieves Search Trends data based on provided filter attributes
	 * 
	 * @param filter
	 * @return List<SearchTrendReportModel>
	 */
	PaginationList<SearchTrendsReportDataModel> getSearchTrendsData(SearchTrendsReportFilter filter, Boolean shouldPaginate);

	/**
	 * Returns the filter values Search Trends dashboard.
	 * 
	 * @return List<String>
	 */
	List<String> getCountryDepartmentFilterData(Long businessUnitId);

	/**
	 * Retrieves Search Trends data based on provided filter attributes, puts it in a file and returns url
	 *
	 * @param filter
	 * @return String
	 */
    String getSearchTrendsDataFileUrl(SearchTrendsReportFilter filter);
}
