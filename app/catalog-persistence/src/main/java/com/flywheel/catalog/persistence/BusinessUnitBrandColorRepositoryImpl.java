package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.brandgrouping.BusinessUnitBrandColorModel;
import com.flywheel.catalog.api.model.sov.BrandGroupingModel;
import com.flywheel.catalog.api.repository.BusinessUnitBrandColorRepository;
import com.flywheel.catalog.persistence.entity.brandgrouping.BrandGroupDetailEntity;
import com.flywheel.catalog.persistence.entity.brandgrouping.BusinessUnitBrandColorEntity;
import com.flywheel.catalog.persistence.mapper.brandgrouping.BusinessUnitBrandColorPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author nauzeb.akhtar
 */

@Repository
public class BusinessUnitBrandColorRepositoryImpl extends AbstractRepositoryImpl<BusinessUnitBrandColorEntity, BusinessUnitBrandColorModel>
        implements BusinessUnitBrandColorRepository {

    @Autowired
    private BusinessUnitBrandColorPersistenceMapper mapper;

    @Override
    public AbstractPersistenceMapper<BusinessUnitBrandColorEntity, BusinessUnitBrandColorModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return query;
    }

    @Override
    public List<BusinessUnitBrandColorModel> findByBrandAndBU(Long brandCountryId, Long businessUnit) {
        TypedQuery<BusinessUnitBrandColorEntity> getQuery = getReplicaEntityManager().createNamedQuery(BusinessUnitBrandColorEntity.FIND_BY_BU_AND_BRAND_COUNTRY,
                BusinessUnitBrandColorEntity.class);
        getQuery.setParameter("buId", businessUnit);
        getQuery.setParameter("brandId", brandCountryId);
        List<BusinessUnitBrandColorEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            return mapper.toModels(recordsFetched);
        } else {
            return null;
        }
    }

    @Override
    public boolean findByColorAndBU(String color, Long businessUnit) {
        TypedQuery<BusinessUnitBrandColorEntity> getQuery = getReplicaEntityManager().createNamedQuery(BusinessUnitBrandColorEntity.FIND_BY_BU_AND_COLOR,
                BusinessUnitBrandColorEntity.class);
        getQuery.setParameter("buId", businessUnit);
        getQuery.setParameter("color", color);
        List<BusinessUnitBrandColorEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            return true;
        } else {
            return false;
        }
    }

    public Map<String, String> getStoreBrandColor(List<Long> brandsList,int bu){
        Map<String, String> brandColorMap = new HashMap<>();
        String brandIds = brandsList.stream().map(x -> String.format("%d", x)).
                collect(Collectors.joining(","));
        if(brandsList.size()>0) {
            String brandColorQuery = "select DSBC.BRAND,TBUBC.COLOR FROM T_BUSINESS_UNIT_BRAND_COLOR TBUBC\n" +
                    "inner join DIM_SOV_BRAND_COUNTRY DSBC on TBUBC.DIM_SOV_BRAND_COUNTRY_ID = DSBC.ID\n" +
                    "where BUSINESS_UNIT_ID = %d and DIM_SOV_BRAND_COUNTRY_ID in (%s);";

            brandColorQuery = String.format(brandColorQuery, bu, brandIds);

            Query query = getReplicaEntityManager().createNativeQuery(brandColorQuery);
            List<Object[]> brandColor = query.getResultList();


            brandColor.forEach(
                    g -> {
                        if (g != null && g[1]!=null && g[1].toString()!=null)
                            brandColorMap.putIfAbsent(g[0].toString(), g[1].toString());
                    }
            );
        }
        return brandColorMap;

    }
}
