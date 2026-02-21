package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.catalog.api.repository.ProfitabilityStatusUpdateRepository;
import com.flywheel.catalog.persistence.entity.profitability.ProfitabilityStatusUpdateEntity;
import com.flywheel.catalog.persistence.mapper.ProfitabilityStatusUpdatePersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Repository
public class ProfitabilityStatusUpdateRepositoryImpl extends AbstractRepositoryImpl<ProfitabilityStatusUpdateEntity, ProfitabilityStatusUpdateModel>
        implements ProfitabilityStatusUpdateRepository {

    @Autowired
    private ProfitabilityStatusUpdatePersistenceMapper mapper;

    @Override
    public ProfitabilityStatusUpdateModel getProfitabilityStatusUpdates(Long businessUnitId) {
        TypedQuery<ProfitabilityStatusUpdateEntity> getQuery = getReplicaEntityManager()
                .createNamedQuery(ProfitabilityStatusUpdateEntity.GET_PROFITABILITY_EMAIL_BY_BU, ProfitabilityStatusUpdateEntity.class);
        getQuery.setParameter("businessUnitId", businessUnitId);
        List<ProfitabilityStatusUpdateEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            return mapper.toModel(recordsFetched.get(0));
        } else {
            return null;
        }
    }

    @Override
    public AbstractPersistenceMapper<ProfitabilityStatusUpdateEntity, ProfitabilityStatusUpdateModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return null;
    }
}
