package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.client.ClientAccountModel;
import com.flywheel.catalog.api.repository.ClientAccountRepository;
import com.flywheel.catalog.persistence.entity.client.ClientAccountEntity;
import com.flywheel.catalog.persistence.mapper.client.ClientAccountPersistenceMapper;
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
public class ClientAccountRepositoryImpl extends AbstractRepositoryImpl<ClientAccountEntity, ClientAccountModel>
        implements ClientAccountRepository {

    @Autowired
    private ClientAccountPersistenceMapper mapper;

    @Override
    public AbstractPersistenceMapper<ClientAccountEntity, ClientAccountModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return null;
    }
}
