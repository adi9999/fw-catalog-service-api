package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.slicer.SlicerDataModel;
import com.flywheel.catalog.api.model.summarytable.SummaryTableModel;
import com.flywheel.commons.filter.RetailSlicerFilter;
import com.flywheel.commons.filter.RetailSummaryFilter;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

/**
 * @author akhawar
 */

public interface RetailSlicerRepository {

    /**
     * Pulls a list of SlicerDataModel aggregated on the date and segmentation values based on provided filter attributes
     * */
    List<SlicerDataModel> getAggregatedMetricDataByFilter(RetailSlicerFilter filter);
    List<SlicerDataModel> getAggregatedMetricDataByFilterAggBU(RetailSlicerFilter filter, String aggBUIds);

    /**
     * Returns Pair<Long, List<SlicerDataModel>> corresponding to total count before pagination and a list of SlicerDataModel
     * aggregated on the date and ASIN based on provided filter attributes.
     *
     * The requested metric is represented by a column formatted as _yyyyMMdd and the corresponding value is reflected for that date for every ASIN.
     * */
    Pair<Long, List<SlicerDataModel>> getAggregatedAsinDataByFilter(RetailSlicerFilter filter);
    Pair<Long, List<SlicerDataModel>> getAggregatedAsinDataByFilterAggBU(RetailSlicerFilter filter, String aggBUIds);


    List<SummaryTableModel> getRetailSummaryTableData(RetailSummaryFilter filter);
    List<SummaryTableModel> getRetailSummaryTableDataAggBU(RetailSummaryFilter filter, String aggBUIds);
}
