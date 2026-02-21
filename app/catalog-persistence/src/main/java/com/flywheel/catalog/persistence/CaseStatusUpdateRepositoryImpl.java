package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.casegroup.CaseStatusUpdateModel;
import com.flywheel.catalog.api.repository.CaseStatusUpdateRepository;
import com.flywheel.catalog.persistence.entity.CaseStatusUpdateEntity;
import com.flywheel.catalog.persistence.mapper.CaseStatusUpdatePersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Repository
public class CaseStatusUpdateRepositoryImpl extends AbstractRepositoryImpl<CaseStatusUpdateEntity, CaseStatusUpdateModel>
        implements CaseStatusUpdateRepository {

    @Autowired
    private CaseStatusUpdatePersistenceMapper mapper;

    @Override
    public AbstractPersistenceMapper<CaseStatusUpdateEntity, CaseStatusUpdateModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return null;
    }

    @Override
    public Boolean deleteByBusinessUnit(Long businessUnitId) {
        Query query = getMasterEntityManager().createNamedQuery(CaseStatusUpdateEntity.DELETE_EMAIL_SETTINGS_BY_BU);
        int deletedCount = query.setParameter("businessUnitId", businessUnitId).executeUpdate();
        return deletedCount > 0;
    }

    @Override
    public List<CaseStatusUpdateModel> getCaseStatusUpdates(Long businessUnitId) {
        TypedQuery<CaseStatusUpdateEntity> getQuery = getReplicaEntityManager()
                .createNamedQuery(CaseStatusUpdateEntity.GET_EMAIL_SETTINGS_BY_BU, CaseStatusUpdateEntity.class);
        getQuery.setParameter("businessUnitId", businessUnitId);
        List<CaseStatusUpdateEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            return mapper.toModels(recordsFetched);
        } else {
            return new ArrayList<>();
        }
    }
}
