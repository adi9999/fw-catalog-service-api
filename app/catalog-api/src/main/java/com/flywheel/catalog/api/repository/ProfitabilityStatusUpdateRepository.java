package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.commons.repository.AbstractRepository;

/**
 * @author nauzeb.akhtar
 */
public interface ProfitabilityStatusUpdateRepository extends AbstractRepository<ProfitabilityStatusUpdateModel> {

    /**
     * returns profitability status Email Settings w.r.t Business Unit
     * @param businessUnitId
     * @return
     */
    ProfitabilityStatusUpdateModel getProfitabilityStatusUpdates(Long businessUnitId);
}
