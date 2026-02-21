package com.flywheel.catalog.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.flywheel.catalog.api.model.poandinventorytracker.AsinPoTrackerModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoGridModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoIssuesModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.PoAndInventoryFilter;

import java.util.List;
import java.util.Map;

/**
 * @author akhawar
 */

public interface PoAndInventoryDashboardService {

    /**
     * Get all distinct available vendor codes for the business unit
     * */
    List<String> getDistinctVendorCodes(PoAndInventoryFilter filter);

    /**
     * Get the max weekly and monthly data available against the business unit
     * */
    Map<String, Map<String, String>> getDataDates(Long businessUnitId);

    /**
     * Pull the FYTD, LFYTD, and the results for the selected Interval
     * */
    Map<String, Object> getWidgetData(PoAndInventoryFilter filter);

    /**
     * Returns a PaginationList of AsinPoTrackerModel based on the provided paging attributes
     * */
    PaginationList<PoGridModel> getGridDataByFilter(PoAndInventoryFilter filter);

    /**
     * Generate an Export CSV by filter and return the resultant URL
     * */
    String generateExport(PoAndInventoryFilter filter) throws JsonProcessingException;
    
    /**
     * Get all Po Issues for the selected filters
     * */
    PoIssuesModel findAllPoIssues(PoAndInventoryFilter filter);
    
    /**
     * Get all distinct po numbers for the business unit
     * */
    List<String> getDistinctPoNumbers(PoAndInventoryFilter filter);

    /**
     * Check info whether provided BU and client account have po api data or not
     * */
    Boolean checkPoApiDataInfo(PoAndInventoryFilter filter);

}
