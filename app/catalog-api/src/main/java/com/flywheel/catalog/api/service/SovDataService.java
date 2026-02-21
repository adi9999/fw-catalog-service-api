package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.sov.*;
import com.flywheel.catalog.api.model.brandgrouping.BusinessUnitBrandColorModel;
import com.flywheel.catalog.api.model.brandgrouping.SearchQueryBrandGroupModel;
import com.flywheel.commons.datatype.Retailer;
import com.flywheel.commons.filter.BusinessUnitBrandColorFilter;
import com.flywheel.commons.filter.SovBrandGroupingFilter;
import com.flywheel.commons.filter.SovReportFilter;
import com.flywheel.commons.filter.UngroupedBrandsFilter;

import java.util.List;

/**
 * @author akhawar
 */
public interface SovDataService {

	/**
	 * Returns SovResponseModel consisting of SovModels for Brand SOV and ASIN SOV Reports
	 * based on provided filter attributes
	 **/
	SovResponseModel getSovDataByFilter(SovReportFilter filter);

	/**
	 * Returns SovResponseModel consisting of SovModels for Brand SOV and ASIN SOV Reports
	 * based on provided filter attributes
	 **/
	SovAsinShareResponseModel getAsinSovDataByFilterWithAsinShare(SovReportFilter filter);

	/**
	 * Returns SovResponseModel consisting of SovModel for Brand SOV and the corresponding tabular SFR and Weights data
	 **/
	SovResponseModel getWeightedSovDataByFilter(SovReportFilter filter);

	/**
	 * Provides url of csv file containing Weighted Brand SOV Report tabular data based on provided
	 * filter attributes
	 **/
	String getBrandSovTabularDataFileUrl(SovReportFilter filter);

	/**
	 * Provides url of csv file containing Brand SOV Report data based on provided
	 * filter attributes
	 **/
	String getBrandSovDataFileUrl(SovReportFilter filter);
	
	/**
	 * Provides url of csv file containing ASIN SOV Report data based on provided
	 * filter attributes
	 **/
	String getAsinSovDataFileUrl(SovReportFilter filter);

	/**
	 * Retrieves the last available data and most recent scrape dates with respect to aggregation intervals
	 * for the provided region.
	 *
	 * @param region the region to pull for
	 * */
	List<SfrDateRangeModel> getSfrDateRanges(final String region);


	List<SovPlacementModel> getPlacements();

	/**
	 * Provides ungrouped brands based on country of businessunit.
	 * @return
	 */
	List<UngroupedBrandsModel> getUnGroupedBrands(UngroupedBrandsFilter filter);

	/**
	 * Create brand group
	 * @return
	 */
	SearchQueryBrandGroupModel createBrandGroup(SovBrandGroupingFilter filter, Long userId) throws Exception;

	/**
	 * Update brand group
	 * @return
	 */
	SearchQueryBrandGroupModel updateBrandGroup(SovBrandGroupingFilter filter, Long userId) throws Exception;


	/**
	 * Delete brand group
	 * @return
	 */
	Boolean deleteBrandGroup(Long id) throws Exception;

	/*
	 * Create entry for BusinessUnitBrandCountry
	 * @return BusinessUnitBrandColorModel
	 */
	BusinessUnitBrandColorModel createBUBrandColor(BusinessUnitBrandColorFilter filter, Long userId) throws Exception;

}
