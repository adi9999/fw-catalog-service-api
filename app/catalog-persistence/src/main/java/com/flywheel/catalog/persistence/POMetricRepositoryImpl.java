package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.poandinventorytracker.POMetricModel;
import com.flywheel.catalog.api.repository.POMetricRepository;
import com.flywheel.catalog.persistence.entity.POMetricEntity;
import com.flywheel.catalog.persistence.mapper.POMetricPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

/**
 *
 * @author nauzeb.akhtar
 *
 */

@Repository
public class POMetricRepositoryImpl extends AbstractRepositoryImpl<POMetricEntity, POMetricModel> implements POMetricRepository {

    @Autowired
    private POMetricPersistenceMapper mapper;

    @Override
    public AbstractPersistenceMapper<POMetricEntity, POMetricModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return query;
    }
}
