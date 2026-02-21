package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.clipper.*;
import com.flywheel.commons.filter.ClipperFilter;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

import java.util.List;
/**
 * @author nauzeb.akhtar
 */

public interface ClipperRepository {

    /**
     *
     * @param filter
     * @return all the metrics for top grid
     */
  //  public ClipperTopGridModel getTopGridData(ClipperFilter filter);

    public ClipperTimeGraphTopGridModel getTimeGraphTopGridData(ClipperFilter filter);

    public Boolean createClipperCase(List<Long> asins, List<Long> caseTypes, Integer cadence, Long businessUnitId, Long userId);

//    public Boolean updateCaseforAllAsins(Boolean pauseCases, Boolean deleteCases, Long businessUnitId);
//
//    public Boolean updateClipperCase(List<ClipperAsinsModel> clipperAsinsModels);

    List<String> getClientAccounts(Long businessUnitId);

    /**
     *
     * @param filter
     * @return data for clipper graph based on filter applied
     */
    List<ClipperGraphModel> getClipperGraph(ClipperFilter filter);

    List<ClipperTimeGraphModel> getClipperTimeGraph(ClipperFilter filter);

    List<ClipperVariatedGraphModel> getClipperVariationGraph(ClipperFilter filter);

    List<ClipperCaseLogModel> getCaseLogData(ClipperFilter filter);

    Pair<String, MapSqlParameterSource> getCaseLogQuery(ClipperFilter filter);

}
