package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.poandinventorytracker.AsinPoTrackerModel;
import com.flywheel.catalog.api.model.poandinventorytracker.ComparisonModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoGridModel;
import com.flywheel.catalog.api.model.poandinventorytracker.PoIssuesModel;
import com.flywheel.commons.filter.PoAndInventoryFilter;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;
import java.util.Map;

/**
 * @author akhawar
 */

public interface PoAndInventoryDashboardRepository {

    /**
     * Get all distinct available vendor codes for the business unit
     * */
    List<String> getDistinctVendorCodes(PoAndInventoryFilter filter);

    /**
     * Get the max weekly and monthly data available against the business unit
     * */
    Map<String, Map<String, String>> getMaxDates(Long businessUnitId);

    /**
     * Pull the FYTD, LFYTD, and the results for the selected Interval unionized together and distinguished by a rowKey.
     * */
    List<ComparisonModel> getAggregateData(PoAndInventoryFilter filter);

    /**
     * Returns a Pair comprising of the total count of records qualifying the passed filer
     * and list of AsinPoTrackerModel based on the provided paging attributes
     * */
    Pair<Long, List<PoGridModel>> getAsinDataByFilter(PoAndInventoryFilter filter);

//    /**
//     * Generates a Temp table with all the ASINS belonging to the business unit
//     * */
//    void generateTempTable(PoAndInventoryFilter filter);
//
//    /**
//     * Drops the temp table
//     * */
//    void dropTempTable();

    /**
     * Generates a query based on the provided filter attributes for export
     * */
    String generateExportQueryByFilter(PoAndInventoryFilter filter);
    
    /**
     * Generates a query based on the provided filter attributes for Po Issues Identifies
     * */
    PoIssuesModel findAllPoIssues(PoAndInventoryFilter filter);
    
    /**
     * Pull all PO Numbers
     * */
    List<String> getAllPoNumbers(PoAndInventoryFilter filter);

    /**
     * Check info whether provided BU and client account have po api data or not
     * */
    Boolean checkPoApiDataInfo(PoAndInventoryFilter filter);
}
