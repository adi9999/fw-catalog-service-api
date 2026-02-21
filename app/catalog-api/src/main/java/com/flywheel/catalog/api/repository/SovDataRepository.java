package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.sov.*;
import com.flywheel.commons.filter.SovReportFilter;
import com.flywheel.commons.filter.UngroupedBrandsFilter;

import java.util.List;

/**
 * @author akhawar
 */

public interface SovDataRepository {

    /**
     * Pulls the SovDataModel List based on the filter attributes.
     * This method sources the data from Redshift tables fw.agg_sov_daily and vc.fact_search_terms_weekly.
     * The data is specific to Weighted Brand SOV.
     * */
    List<SovDataModel> getWeightedBrandSovDataModels(SovReportFilter filter);

    /**
     * Pulls the SovDataModel List based on the filter attributes.
     * This method sources the data from Redshift table fw.agg_sov_daily.
     * The data is specific to Brand SOV.
     * */
    List<SovDataModel> getBrandSovDataModels(SovReportFilter filter);

    /**
     * Pulls the SovDataModel List based on the filter attributes.
     * This method sources the data from Redshift table fw.sov.
     * The data is specific to ASIN SOV.
     * */
    List<SovDataModel> getAsinSovDataModels(SovReportFilter filter);

    /**
     * Pulls the SovDataModel List based on the filter attributes.
     * This method sources the data from Redshift table fw.sov.
     * The data is specific to ASIN SOV with Asin Share.
     * */
    List<SovDataModel> getAsinSovDataModelsWithAsinShare(SovReportFilter filter);


    /**
     * Retrieves the last available data and most recent scrape dates with respect to aggregation intervals
     * for the provided region.
     *
     * @param region the region to pull for
     * */
    List<SfrDateRangeModel> getSfrDateRanges(final String region);

    /**
     * gets all placements
     *
     * @return
     */
    List<PlacementModel> getPlacements();

    /**
     *
     * gets brands which are not yet a part of any group
     * @return
     */
    List<UngroupedBrandsModel> getUngroupedBrands(UngroupedBrandsFilter filter);

}

