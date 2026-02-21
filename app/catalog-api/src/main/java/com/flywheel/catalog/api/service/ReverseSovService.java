package com.flywheel.catalog.api.service;

import java.util.List;

import com.flywheel.catalog.api.model.sov.ReverseSovModel;
import com.flywheel.commons.filter.ReverseSovReportFilter;

/**
 * @author oharoon
 * 
 */

public interface ReverseSovService
{

	/**
	 * Retrieves ReverseSovData By Filter
	 * 
	 * @param filter
	 * @return List<ReverseSovModel>
	 * 
	 * */
	ReverseSovModel getReverseSovDataByFilter(ReverseSovReportFilter filter);

	
	/**
	 * Retrieves Brands Filter Data
	 * 
	 * @param businessUnitId
	 * @return List<String>
	 * 
	 * */
	List<String> getBrandFilterData(Long businessUnitId);

	/**
	 * Get brands in asin segmentation
	 *
	 * @param businessUnitId
	 * @return List<String>
	 *
	 * */
	List<String> getSegmentedBrandFilterData(Long businessUnitId);

	/**
	 * Returns url of csv file containing Reverse SOV data against the filter attributes.
	 *
	 * @param filter
	 * @return String
	 *
	 * */
    String getReverseSovDataFileUrl(ReverseSovReportFilter filter);
}
