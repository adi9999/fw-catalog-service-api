package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.commons.repository.AbstractRepository;

/**
 *
 * @author z.tariq
 *
 */

public interface ProfitabilityBusinessUnitValueRepository extends AbstractRepository<ProfitabilityBusinessUnitValueModel> {

    /**
     * returns profitability BU level values w.r.t Business Unit
     * @param businessUnitId
     * @return
     */
    ProfitabilityBusinessUnitValueModel getBusinessUnitValues(Long businessUnitId);
}
