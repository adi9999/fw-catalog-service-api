package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.gaineranddrainer.RetailGainerAndDrainerBySegmentModel;
import com.flywheel.catalog.api.model.gaineranddrainer.RetailGainerAndDrainerModel;
import com.flywheel.commons.filter.RetailGainersAndDrainersFilter;
import com.flywheel.commons.filter.RoundupReportFilter;

import java.util.List;
import java.util.Map;

/**
 * @author akhawar
 */

public interface GainersAndDrainersService {

    List<RetailGainerAndDrainerModel> getRetailGainersAndDrainersByAsins(RetailGainersAndDrainersFilter filter);

    List<RetailGainerAndDrainerBySegmentModel> getRetailGainersAndDrainersBySegmentation(RetailGainersAndDrainersFilter filter);
}
