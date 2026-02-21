package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.slicer.SlicerAggregateResponseModel;
import com.flywheel.catalog.api.model.slicer.SlicerAsinGroupValuesModel;
import com.flywheel.catalog.api.model.summarytable.SummaryTableModel;
import com.flywheel.catalog.api.model.summarytable.SummaryTableResponseModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.RetailSlicerFilter;
import com.flywheel.commons.filter.RetailSummaryFilter;

import java.util.List;

/**
 * @author akhawar
 */

public interface RetailSlicerService {

    /**
     * Returns a paginated list of SlicerAsinGroupValuesModel based on the provided filter/paging attributes.
     * */
    PaginationList<SlicerAsinGroupValuesModel> getPaginatedAsinDataByFilter(RetailSlicerFilter filter);
    PaginationList<SlicerAsinGroupValuesModel> getPaginatedAsinDataByFilterAggBU(RetailSlicerFilter filter, String aggBUIds);


    /**
     * Returns SlicerAggregateResponseModel for the Segmentation type as per filter attributes.
     * */
    SlicerAggregateResponseModel getSegmentAggregatedData(RetailSlicerFilter filter);
    SlicerAggregateResponseModel getSegmentAggregatedDataAggBU(RetailSlicerFilter filter, String aggBUIds);

    List<SummaryTableModel> getRetailSummaryTableData(RetailSummaryFilter filter);
    List<SummaryTableModel> getRetailSummaryTableDataAggBU(RetailSummaryFilter filter, String aggBUIds);

}
