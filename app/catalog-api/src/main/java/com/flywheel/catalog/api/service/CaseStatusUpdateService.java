package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.catalog.api.model.casegroup.CaseStatusUpdateModel;
import com.flywheel.commons.service.AbstractService;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */
public interface CaseStatusUpdateService extends AbstractService<CaseStatusUpdateModel> {

    /**
     * Save Case Status Update notification information based on business unit and client account
     *
     * @param models
     * @param businessUnitId
     */
    void saveCaseStatusUpdate(List<CaseStatusUpdateModel> models,Long businessUnitId, Long userId);

    /**
     * returns Case status Email Settings w.r.t Business Unit
     * @param businessUnitId
     * @return
     */
    List<CaseStatusUpdateModel> getCaseStatusUpdates(Long businessUnitId);

}
