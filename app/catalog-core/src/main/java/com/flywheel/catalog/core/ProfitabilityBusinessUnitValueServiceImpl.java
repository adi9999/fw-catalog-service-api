package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.catalog.api.repository.BusinessUnitRepository;
import com.flywheel.catalog.api.repository.ProfitabilityBusinessUnitValueRepository;
import com.flywheel.catalog.api.service.ProfitabilityBusinessUnitValueService;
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
 *
 * @author z.tariq
 *
 */

@Service
public class ProfitabilityBusinessUnitValueServiceImpl extends AbstractServiceImpl<ProfitabilityBusinessUnitValueModel>
        implements ProfitabilityBusinessUnitValueService {

    @Autowired
    private ProfitabilityBusinessUnitValueRepository repository;

    @Autowired
    private BusinessUnitRepository businessUnitRepository;

    @Override
    public AbstractRepository<ProfitabilityBusinessUnitValueModel> getRepository() {
        return repository;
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
    public ProfitabilityBusinessUnitValueModel getBusinessUnitValues(Long businessUnitId) {
        return repository.getBusinessUnitValues(businessUnitId);
    }

    @Override
    //TODO: Need to split read and write - get rid of hibernate
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public ProfitabilityBusinessUnitValueModel updateBusinessUnitValue(ProfitabilityBusinessUnitValueModel model, Long businessUnitId, Long userId) {
        ProfitabilityBusinessUnitValueModel existingModel = repository.getBusinessUnitValues(businessUnitId);
        if(existingModel!= null)
        {
                if(model.getNetPpmBasePercentage()!=null)
                existingModel.setNetPpmBasePercentage(model.getNetPpmBasePercentage()/100);
                else
                existingModel.setNetPpmBasePercentage(model.getNetPpmBasePercentage());
                if(model.getNetPpmFreightPercentage()!=null)
                existingModel.setNetPpmFreightPercentage(model.getNetPpmFreightPercentage()/100);
                else
                existingModel.setNetPpmFreightPercentage(model.getNetPpmFreightPercentage());
                if(model.getNetPpmDAPercentage()!=null)
                existingModel.setNetPpmDAPercentage(model.getNetPpmDAPercentage()/100);
                else
                existingModel.setNetPpmDAPercentage(model.getNetPpmDAPercentage());
                existingModel.setNetPpmEstimateShipping(model.getNetPpmEstimateShipping());
                if(model.getContributionProfitBasePercentage()!=null)
                existingModel.setContributionProfitBasePercentage(model.getContributionProfitBasePercentage()/100);
                else
                existingModel.setContributionProfitBasePercentage(model.getContributionProfitBasePercentage());
                if(model.getContributionProfitFreightPercentage()!=null)
                existingModel.setContributionProfitFreightPercentage(model.getContributionProfitFreightPercentage()/100);
                else
                existingModel.setContributionProfitFreightPercentage(model.getContributionProfitFreightPercentage());
                if(model.getContributionProfitDAPercentage()!=null)
                existingModel.setContributionProfitDAPercentage(model.getContributionProfitDAPercentage()/100);
                else
                existingModel.setContributionProfitDAPercentage(model.getContributionProfitDAPercentage());
                existingModel.setContributionProfitEstimateShipping(model.getContributionProfitEstimateShipping());
            existingModel.setModifiedBy(userId);
            existingModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
            return repository.update(existingModel);
        }
        else {
            model.setBusinessUnit(businessUnitRepository.findById(businessUnitId));
            if(model.getNetPpmBasePercentage()!=null)
            model.setNetPpmBasePercentage(model.getNetPpmBasePercentage()/100);
            else
                model.setNetPpmBasePercentage(model.getNetPpmBasePercentage());
            if(model.getNetPpmFreightPercentage()!=null)
            model.setNetPpmFreightPercentage(model.getNetPpmFreightPercentage()/100);
            else
                model.setNetPpmFreightPercentage(model.getNetPpmFreightPercentage());
            if(model.getNetPpmDAPercentage()!=null)
            model.setNetPpmDAPercentage(model.getNetPpmDAPercentage()/100);
            else
                model.setNetPpmDAPercentage(model.getNetPpmDAPercentage());
            model.setNetPpmEstimateShipping(model.getNetPpmEstimateShipping());
            if(model.getContributionProfitBasePercentage()!=null)
            model.setContributionProfitBasePercentage(model.getContributionProfitBasePercentage()/100);
            else
                model.setContributionProfitBasePercentage(model.getContributionProfitBasePercentage());
            if(model.getContributionProfitFreightPercentage()!=null)
            model.setContributionProfitFreightPercentage(model.getContributionProfitFreightPercentage()/100);
            else
                model.setContributionProfitFreightPercentage(model.getContributionProfitFreightPercentage());
            if(model.getContributionProfitDAPercentage()!=null)
            model.setContributionProfitDAPercentage(model.getContributionProfitDAPercentage()/100);
            else
                model.setContributionProfitDAPercentage(model.getContributionProfitDAPercentage());
            model.setContributionProfitEstimateShipping(model.getContributionProfitEstimateShipping());
            model.setCreatedBy(userId);
            return repository.create(model);
        }
    }
}
