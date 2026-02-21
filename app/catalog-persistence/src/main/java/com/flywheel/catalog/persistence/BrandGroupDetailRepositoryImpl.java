package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.brandgrouping.BrandGroupDetailModel;
import com.flywheel.catalog.api.repository.BrandGroupDetailRepository;
import com.flywheel.catalog.persistence.entity.brandgrouping.BrandGroupDetailEntity;
import com.flywheel.catalog.persistence.mapper.brandgrouping.BrandGroupDetailPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.TypedQuery;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.List;

@Repository
public class BrandGroupDetailRepositoryImpl extends AbstractRepositoryImpl<BrandGroupDetailEntity, BrandGroupDetailModel>
        implements BrandGroupDetailRepository {

    @Autowired
    private BrandGroupDetailPersistenceMapper mapper;

    @Override
    public AbstractPersistenceMapper<BrandGroupDetailEntity, BrandGroupDetailModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return query;
    }

    @Override
    public boolean brandsAlreadyGrouped(Long brandId, Long businessUnit) {
        TypedQuery<BrandGroupDetailEntity> getQuery = getReplicaEntityManager().createNamedQuery(BrandGroupDetailEntity.BRAND_ALREADY_GROUPED,
                BrandGroupDetailEntity.class);
        getQuery.setParameter("buId", businessUnit);
        getQuery.setParameter("brandId", brandId);
        List<BrandGroupDetailEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean deleteBrandGroupDetailsByGroupId(Long id) {

    Query query = getMasterEntityManager()
            .createNamedQuery(BrandGroupDetailEntity.DELETE_ALL_BRAND_GROUP_DETAIL_ROWS_BY_GROUP_ID);
    int deletedCount = query.setParameter("id", id).executeUpdate();

		return deletedCount > 0;
    }

    @Override
    public List<BrandGroupDetailModel> BrandGroupDetailsByGroupId(Long groupId) {
        TypedQuery<BrandGroupDetailEntity> getQuery = getReplicaEntityManager().createNamedQuery(BrandGroupDetailEntity.BRANDS_BY_GROUP_ID,
                BrandGroupDetailEntity.class);
        getQuery.setParameter("id", groupId);
        List<BrandGroupDetailEntity> recordsFetched = getQuery.getResultList();

        if (recordsFetched.size() > 0) {
            return mapper.toModels(recordsFetched);
        } else {
            return null;
        }
    }

    @Override
    public BrandGroupDetailModel BrandGroupDetailsByCountryId(Long businessUnitId,Long brandCountryId) {
        TypedQuery<BrandGroupDetailEntity> getQuery = getReplicaEntityManager().createNamedQuery(BrandGroupDetailEntity.BRAND_ALREADY_GROUPED,
                BrandGroupDetailEntity.class);
        getQuery.setParameter("buId", businessUnitId);
        getQuery.setParameter("brandId", brandCountryId);
        List<BrandGroupDetailEntity> recordsFetched = getQuery.getResultList();

        if (recordsFetched.size() > 0) {
            return mapper.toModel(recordsFetched.get(0));
        } else {
            return null;
        }
    }

    @Override
    public void bulkDeleteBrandGroupDetailsById(List<Long> ids) {

        Query query = getMasterEntityManager().createNamedQuery(BrandGroupDetailEntity.DELETE_BRANDS_BY_IDS);
        query.setParameter("ids", ids).executeUpdate();
    }
}
