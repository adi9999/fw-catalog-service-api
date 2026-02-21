package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.catalog.api.repository.ProfitabilityBusinessUnitValueRepository;
import com.flywheel.catalog.persistence.entity.profitability.ProfitabilityBusinessUnitValueEntity;
import com.flywheel.catalog.persistence.mapper.ProfitabilityBusinessUnitValuePersistenceMapper;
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
 *
 * @author z.tariq
 *
 */

@Repository
public class ProfitabilityBusinessUnitValueRepositoryImpl extends AbstractRepositoryImpl<ProfitabilityBusinessUnitValueEntity, ProfitabilityBusinessUnitValueModel>
        implements ProfitabilityBusinessUnitValueRepository {

    @Autowired
    ProfitabilityBusinessUnitValuePersistenceMapper profitabilityBusinessUnitValuePersistenceMapper;

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return query;
    }

    @Override
    public AbstractPersistenceMapper<ProfitabilityBusinessUnitValueEntity, ProfitabilityBusinessUnitValueModel> getMapper() {
        return profitabilityBusinessUnitValuePersistenceMapper;
    }

    @Override
    public ProfitabilityBusinessUnitValueModel getBusinessUnitValues(Long businessUnitId) {
        TypedQuery<ProfitabilityBusinessUnitValueEntity> getQuery = getReplicaEntityManager()
                .createNamedQuery(ProfitabilityBusinessUnitValueEntity.GET_PROFITABILITY_BUSINESS_UNIT_VALUES_BY_BU, ProfitabilityBusinessUnitValueEntity.class);
        getQuery.setParameter("businessUnitId", businessUnitId);
        List<ProfitabilityBusinessUnitValueEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            return profitabilityBusinessUnitValuePersistenceMapper.toModel(recordsFetched.get(0));
        } else {
            return null;
        }
    }
}
