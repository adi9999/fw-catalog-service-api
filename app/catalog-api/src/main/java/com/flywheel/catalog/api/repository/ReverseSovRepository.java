package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.sov.ReverseSovDataModel;
import com.flywheel.commons.filter.ReverseSovReportFilter;

/**
 * @author oharoon
 * 
 */

public interface ReverseSovRepository
{
	/**
	 * Retrieves ReverseSovData By Filter
	 * 
	 * @param filter
	 * @return List<ReverseSovDataModel>
	 * 
	 * */
	List<ReverseSovDataModel> getReverseSovDataByFilter(ReverseSovReportFilter filter);

	
	/**
	 * Retrieves BrandFilterData By BU ID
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
	 * @return
	 */
	List<String> getSegmentedBrands(Long businessUnitId);

}
