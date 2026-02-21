package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.model.sov.SovDataModel;
import com.flywheel.commons.filter.SovReportFilter;

import java.util.List;

public interface BaseSovDataRepository {
    List<SovDataModel> getWeightedBrandSovDataModels(SovReportFilter filter);
    List<SfrDateRangeModel> getSfrDateRanges(final String region);
}
