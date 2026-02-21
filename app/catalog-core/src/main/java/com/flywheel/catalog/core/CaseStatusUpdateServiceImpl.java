package com.flywheel.catalog.core;


import com.flywheel.catalog.api.model.casegroup.CaseStatusUpdateModel;
import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.repository.BusinessUnitRepository;
import com.flywheel.catalog.api.repository.CaseStatusUpdateRepository;
import com.flywheel.catalog.api.repository.ClientAccountRepository;
import com.flywheel.catalog.api.service.CaseStatusUpdateService;
import com.flywheel.commons.exception.business.AutomatedCaseException;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Service
public class CaseStatusUpdateServiceImpl extends AbstractServiceImpl<CaseStatusUpdateModel>
        implements CaseStatusUpdateService {

    @Autowired
    private CaseStatusUpdateRepository repository;

    @Autowired
    private ClientAccountRepository clientAccountRepository;

    @Autowired
    private BusinessUnitRepository businessUnitRepository;

    @Override
    public AbstractRepository<CaseStatusUpdateModel> getRepository() {
        return repository;
    }

    @Override
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public void saveCaseStatusUpdate(List<CaseStatusUpdateModel> models, Long businessUnitId, Long userId) {

        BusinessUnitModel businessUnitModel;

        businessUnitModel = businessUnitRepository.findById(businessUnitId);

        if(businessUnitModel==null)
        {
            throw new AutomatedCaseException(String.format(FlywheelErrorMessages.DOES_NOT_EXIST,"businessUnitId"));
        }

        repository.deleteByBusinessUnit(businessUnitId);

        models.forEach(model ->{
            model.setBusinessUnit(businessUnitModel);
            model.setCreatedBy(userId);
        });

        repository.bulkCreate(models,models.size());
    }

    @Override
    /*
     * Forced to use Transactional annotation here due to underlying dependency on Hibernate.
     * Hibernate requires a single session to be preserved to be able to lazy load the relevant entities later.
     * Using Transactional annotation only to ensure that the session is preserved for any lazy loading later.
     * Consider refactoring by either using native queries in favor of Hibernate/JPA or use explicit DTO Projection
     * in JPA query to avoid having to use a Transactional annotation redundantly here.
     * As an Example DTO Projection, please check BudgetRepositoryImpl#getMaxFlightEndByBudgetarySegment method.
     * */
    @Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
    public List<CaseStatusUpdateModel> getCaseStatusUpdates(Long businessUnitId) {
        return repository.getCaseStatusUpdates(businessUnitId);
    }
}
