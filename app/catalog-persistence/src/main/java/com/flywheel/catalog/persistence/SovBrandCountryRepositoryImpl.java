package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.brandgrouping.SovBrandCountryModel;
import com.flywheel.catalog.api.model.sov.BrandGroupingModel;
import com.flywheel.catalog.api.repository.SovBrandCountryRepository;
import com.flywheel.catalog.persistence.entity.brandgrouping.SovBrandCountryEntity;
import com.flywheel.catalog.persistence.mapper.brandgrouping.SovBrandCountryPersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.Query;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class SovBrandCountryRepositoryImpl extends AbstractRepositoryImpl<SovBrandCountryEntity, SovBrandCountryModel>
        implements SovBrandCountryRepository {


    @Autowired
    private SovBrandCountryPersistenceMapper mapper;

    @Override
    public AbstractPersistenceMapper<SovBrandCountryEntity, SovBrandCountryModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return query;
    }

    @Override
    public Map<String, Long> getBrandIds(int bu, List<String> brandsList){
        Map<String, Long> brandIdMap = new HashMap<>();
        if(brandsList.size()>0) {

            String brandIdQuery = getQuery(bu, brandsList);
            Query query = getReplicaEntityManager().createNativeQuery(brandIdQuery);
            List<Object[]> groupedBrands = query.getResultList();

            groupedBrands.forEach(
                    g -> {
                        if (g != null)
                            brandIdMap.putIfAbsent(g[0].toString(), Long.parseLong(g[1].toString()));
                    }
            );
        }
        return brandIdMap;
    }

    public String getQuery(int bu, List<String> brandsList){
        String brands = brandsList.stream().map(x -> String.format("password('%s')", x.replaceAll("'","''").replaceAll("\\\\","\\\\\\\\"))).
                collect(Collectors.joining(","));

        String brandIdQuery = "select DSBC.brand, DSBC.id FROM DIM_SOV_BRAND_COUNTRY DSBC\n" +
                "inner join T_COUNTRY TC on TC.CODE = DSBC.COUNTRY\n" +
                "inner join T_CLIENT_COUNTRY TCC on TC.ID = TCC.COUNTRY_ID\n" +
                "inner join T_BUSINESS_UNIT TBU on TCC.ID = TBU.CLIENT_COUNTRY_ID\n" +
                "where TBU.id = %d and password(brand) in (%s)";

        return String.format(brandIdQuery, bu, brands);
    }
}
