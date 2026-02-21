package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.api.model.sellingpartnerapi.SellingPartnerAuthModel;
import com.flywheel.catalog.api.repository.SellingPartnerAuthRepository;
import com.flywheel.catalog.persistence.entity.PoGoldenDataEntity;
import com.flywheel.catalog.persistence.entity.SellingPartnerAuthEntity;
import com.flywheel.catalog.persistence.mapper.PoGoldenDataPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.SellingPartnerAuthPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.HashMap;
import java.util.Map;

@Repository
public class SellingPartnerAuthRepositoryImpl extends AbstractRepositoryImpl<SellingPartnerAuthEntity, SellingPartnerAuthModel> implements SellingPartnerAuthRepository {

    @Autowired
    private SellingPartnerAuthPersistenceMapper mapper;

    @Override
    public Map<Long, SellingPartnerAuthModel> getSellingPartnerAuthMap(Long clientAccountId) {
        Map<Long, SellingPartnerAuthModel> recordsFetched = new HashMap<Long, SellingPartnerAuthModel>();

        if (clientAccountId != null) {
            TypedQuery<SellingPartnerAuthEntity> getQuery = getReplicaEntityManager()
                    .createNamedQuery(SellingPartnerAuthEntity.GET_SELLING_PARTNER_CLIENT_ACCOUNTS,
                            SellingPartnerAuthEntity.class);

            getQuery.setParameter("clientAccountID", clientAccountId);

            getQuery.getResultList().stream().forEach(x -> {

                recordsFetched.put(x.getClientAccountID(), mapper.toModel(x));
            });
        }

        return recordsFetched;
    }

    @Override
    public AbstractPersistenceMapper<SellingPartnerAuthEntity, SellingPartnerAuthModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return query;
    }
}
