package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.casegroup.CaseStatusUpdateModel;
import com.flywheel.commons.repository.AbstractRepository;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */
public interface CaseStatusUpdateRepository extends AbstractRepository<CaseStatusUpdateModel> {

    /**
     * Delete All the Email settings based on business unit and client account
     * @param businessUnitId
     */
    Boolean deleteByBusinessUnit(Long businessUnitId);

    /**
     * returns Case status Email Settings w.r.t Business Unit
     * @param businessUnitId
     * @return
     */
    List<CaseStatusUpdateModel> getCaseStatusUpdates(Long businessUnitId);
}
