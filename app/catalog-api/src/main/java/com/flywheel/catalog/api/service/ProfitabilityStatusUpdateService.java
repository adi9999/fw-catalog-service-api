package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.commons.service.AbstractService;

/**
 * @author nauzeb.akhtar
 */
public interface ProfitabilityStatusUpdateService extends AbstractService<ProfitabilityStatusUpdateModel> {

    /**
     * returns profitability status Email Settings w.r.t Business Unit
     * @param businessUnitId
     * @return
     */
    ProfitabilityStatusUpdateModel getProfitabilityStatusUpdates(Long businessUnitId);

    /**
     * Save profitability Status Update notification information based on business unit
     *
     * @param model
     * @param businessUnitId
     * @param userId
     */
    ProfitabilityStatusUpdateModel saveProfitabilityStatusUpdate(ProfitabilityStatusUpdateModel model, Long businessUnitId, Long userId);

}
