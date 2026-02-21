package com.flywheel.catalog.api.repository;

import java.util.List;
import java.util.Map;

import com.flywheel.catalog.api.model.searchtrends.SearchTrendsReportDataModel;
import com.flywheel.commons.filter.SearchTrendsReportFilter;
import org.apache.commons.lang3.tuple.Pair;

/**
 * @author oharoon
 *
 */

public interface SearchTrendsReportRepository
{

	/**
     * Retrieves Search trends data based on filter
     *
     * @param filter
     * @param Map<Long, List<SearchTrendsReportDataModel>>
     * */
	Pair<Long, List<SearchTrendsReportDataModel>> getSearchTrendsData(SearchTrendsReportFilter filter, Boolean shouldPaginate);

	/**
	 * Returns the filter values Search Trends dashboard.
	 * 
	 * @return List<String>
	 */
	List<String> getCountryDepartmentFilterData(Long businessUnitId);

}
