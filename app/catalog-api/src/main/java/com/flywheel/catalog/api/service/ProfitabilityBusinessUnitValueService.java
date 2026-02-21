package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.commons.service.AbstractService;

/**
 *
 * @author z.tariq
 *
 */


public interface ProfitabilityBusinessUnitValueService extends AbstractService<ProfitabilityBusinessUnitValueModel> {

    /**
     * returns profitability BU level values w.r.t Business Unit
     * @param businessUnitId
     * @return
     */
    ProfitabilityBusinessUnitValueModel getBusinessUnitValues(Long businessUnitId);

    /**
     * updates profitability BU level values w.r.t Business Unit
     * @param userId
     * @param model
     * @param businessUnitId
     * @return
     */
    ProfitabilityBusinessUnitValueModel updateBusinessUnitValue(ProfitabilityBusinessUnitValueModel model, Long businessUnitId, Long userId);
}
