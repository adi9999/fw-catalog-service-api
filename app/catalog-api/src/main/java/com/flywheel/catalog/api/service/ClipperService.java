package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.clipper.*;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ClipperFilter;

import java.io.InputStream;
import java.util.List;
import java.util.Map;


/**
 * @author nauzeb.akhtar
 */

public interface ClipperService {

    /**
     *
     * @param filter
     * @return all the metrics for top grid
     */
    //ClipperTopGridModel getTopGridData(ClipperFilter filter);

    ClipperTimeGraphTopGridModel getTimeGraphTopGridData(ClipperFilter filter);

    Boolean create(ClipperAutomatedCaseModel content);

    List<String> getClientAccounts(Long businessUnitId);

    /**
     *
     * @param filter
     * @return data for clipper graph based on filter applied
     */
    List<ClipperGraphModel> getClipperGraph(ClipperFilter filter);

    List<ClipperTimeGraphModel> getClipperTimeGraph(ClipperFilter filter);

    PaginationList<ClipperCaseLogModel> getCaseLogData(ClipperFilter filter);

    String generateExportByFilter(ClipperFilter filter);

    String createAutomatedCasesClipperExport(ClipperEditAutomatedCaseModel filter);

    String importClipperAutomatedCases(InputStream inputStream, Long businessUnitId, Long userId);

    ClipperVariatedGraphAggregatedModel getClipperVariationGraph(ClipperFilter filter);
}
