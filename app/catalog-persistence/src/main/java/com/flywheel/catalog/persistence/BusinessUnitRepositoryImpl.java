package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.repository.BusinessUnitRepository;
import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

/**
 * @author nauzeb.akhtar
 */

@Repository
public class BusinessUnitRepositoryImpl extends AbstractRepositoryImpl<BusinessUnitEntity, BusinessUnitModel>
        implements BusinessUnitRepository {

    @Autowired
    private BusinessUnitPersistenceMapper mapper;

    @Override
    public AbstractPersistenceMapper<BusinessUnitEntity, BusinessUnitModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return null;
    }
}
