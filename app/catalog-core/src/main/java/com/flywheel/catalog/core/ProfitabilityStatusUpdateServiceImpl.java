package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.catalog.api.repository.BusinessUnitRepository;
import com.flywheel.catalog.api.repository.ProfitabilityStatusUpdateRepository;
import com.flywheel.catalog.api.service.ProfitabilityStatusUpdateService;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;

/**
 * @author nauzeb.akhtar
 */

@Service
public class ProfitabilityStatusUpdateServiceImpl extends AbstractServiceImpl<ProfitabilityStatusUpdateModel>
        implements ProfitabilityStatusUpdateService {

    @Autowired
    private BusinessUnitRepository businessUnitRepository;

    @Autowired
    private ProfitabilityStatusUpdateRepository repository;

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
    public ProfitabilityStatusUpdateModel getProfitabilityStatusUpdates(Long businessUnitId) {
        return repository.getProfitabilityStatusUpdates(businessUnitId);
    }

    @Override
    //TODO: need to get rid of Hibernate and split between read and write parts
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public ProfitabilityStatusUpdateModel saveProfitabilityStatusUpdate(ProfitabilityStatusUpdateModel model,Long businessUnitID, Long userId) {

        ProfitabilityStatusUpdateModel existingModel = repository.getProfitabilityStatusUpdates(businessUnitID);
        if(existingModel!= null)
        {
            if(model.getNetPpmWeekly()!=null)
                existingModel.setNetPpmWeekly(model.getNetPpmWeekly());
            if(model.getContributionProfitWeekly()!=null)
                existingModel.setContributionProfitWeekly(model.getContributionProfitWeekly());
            existingModel.setModifiedBy(userId);
            existingModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
            return repository.update(existingModel);
        }
        else {
            model.setBusinessUnit(businessUnitRepository.findById(businessUnitID));
            model.setCreatedBy(userId);
            return repository.create(model);
        }

    }

    @Override
    public AbstractRepository<ProfitabilityStatusUpdateModel> getRepository() {
        return repository;
    }
}
