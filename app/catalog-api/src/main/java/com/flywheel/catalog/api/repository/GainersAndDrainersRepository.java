package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.gaineranddrainer.BasicAspModel;
import com.flywheel.catalog.api.model.gaineranddrainer.RetailGainerAndDrainerModel;
import com.flywheel.commons.filter.RetailGainersAndDrainersFilter;

import java.util.List;

/**
 * @author akhawar
 */

public interface GainersAndDrainersRepository {

    List<RetailGainerAndDrainerModel> fetchGainersAndDrainers(RetailGainersAndDrainersFilter filter);

    List<BasicAspModel> fetchAspForBasicByAsinIds(List<Long> asinIds, RetailGainersAndDrainersFilter filter);
    
    String createTempDimensionFilterTable(String optionalJoin, Long businessUnit, String clientAccountCondition, String profitabilityFilter, String profitabilityJoin);
}
