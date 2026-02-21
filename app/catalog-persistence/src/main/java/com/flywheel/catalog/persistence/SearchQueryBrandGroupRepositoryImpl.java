package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.brandgrouping.SearchQueryBrandGroupModel;
import com.flywheel.catalog.api.model.sov.BrandGroupingModel;
import com.flywheel.catalog.api.model.sov.SovBrandAsinModel;
import com.flywheel.catalog.api.model.sov.SovDataModel;
import com.flywheel.catalog.api.repository.SearchQueryBrandGroupRepository;
import com.flywheel.catalog.persistence.entity.brandgrouping.SearchQueryBrandGroupEntity;
import com.flywheel.catalog.persistence.mapper.brandgrouping.SearchQueryBrandGroupPersistenceMapper;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class SearchQueryBrandGroupRepositoryImpl extends AbstractRepositoryImpl<SearchQueryBrandGroupEntity, SearchQueryBrandGroupModel>
        implements SearchQueryBrandGroupRepository {

    @Autowired
    private SearchQueryBrandGroupPersistenceMapper mapper;

    @Override
    public AbstractPersistenceMapper<SearchQueryBrandGroupEntity, SearchQueryBrandGroupModel> getMapper() {
        return mapper;
    }

    @Override
    public CriteriaQuery createCriteriaQuery(AbstractFilter filter, String sortAttribute, Boolean orderAscending, Boolean addSorting, Root root, CriteriaQuery query) {
        return query;
    }

    @Override
    public boolean findGroupByNameAndBusinessUnit(Long businessUnitId, String name) {
        TypedQuery<SearchQueryBrandGroupEntity> getQuery = getReplicaEntityManager().createNamedQuery(SearchQueryBrandGroupEntity.GROUP_BY_NAME_AND_BUSINESS_UNIT_ID,
                SearchQueryBrandGroupEntity.class);
        getQuery.setParameter("buId", businessUnitId);
        getQuery.setParameter("gName", name);
        List<SearchQueryBrandGroupEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public List<SovBrandAsinModel> getAllGroupDetails(Long groupId, int size) {

            final String groupedQuery = "select dsbc.BRAND brand,dsbc.ID brandId,tsqbg.COLOR groupColor,tsqbg.ID groupId,tsqbg.GROUP_NAME groupName from T_SEARCH_QUERY_BRAND_GROUP tsqbg\n" +
                    "join T_BRAND_GROUP_DETAIL tbgd on tsqbg.ID=tbgd.SEARCH_QUERY_BRAND_GROUP_ID\n" +
                    "join DIM_SOV_BRAND_COUNTRY dsbc on tbgd.DIM_SOV_BRAND_COUNTRY_ID = dsbc.ID\n" +
                    "where tsqbg.id = :groupId group by dsbc.BRAND, dsbc.id,tsqbg.COLOR,tsqbg.ID,tsqbg.GROUP_NAME;";

            Query query = getReplicaEntityManager().createNativeQuery(groupedQuery);
            query.setParameter("groupId", groupId);

            List<Object[]> objects =  query.getResultList();
            List<SovBrandAsinModel> dataModels = new ArrayList<>();

            objects.forEach(row -> dataModels.add(new SovBrandAsinModel(row[0].toString(),Long.parseLong(row[1].toString()),row[2].toString(),Long.parseLong(row[3].toString()),row[4].toString(),size)));

            return  dataModels;
    }

    @Override
    public boolean findGroupByColorAndBusinessUnit(Long businessUnitId, String color){

        TypedQuery<SearchQueryBrandGroupEntity> getQuery = getReplicaEntityManager().createNamedQuery(SearchQueryBrandGroupEntity.GROUP_BY_COLOR_AND_BUSINESS_UNIT_ID,
                SearchQueryBrandGroupEntity.class);

        getQuery.setParameter("buId", businessUnitId);
        getQuery.setParameter("color", color);
        List<SearchQueryBrandGroupEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean findGroupByColor(Long Id, String color){
        TypedQuery<SearchQueryBrandGroupEntity> getQuery = getReplicaEntityManager().createNamedQuery(SearchQueryBrandGroupEntity.GROUP_BY_COLOR,
                SearchQueryBrandGroupEntity.class);
        getQuery.setParameter("color", color);
        List<SearchQueryBrandGroupEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            if (recordsFetched.get(0).getId().equals(Id)){
                return false;
            }else {
                return true;
            }
        } else {
            return false;
        }
    }

    @Override
    public boolean findGroupByName(Long buId,Long Id, String name){
        TypedQuery<SearchQueryBrandGroupEntity> getQuery = getReplicaEntityManager().createNamedQuery(SearchQueryBrandGroupEntity.GROUP_BY_NAME_AND_BUSINESS_UNIT_ID,
                SearchQueryBrandGroupEntity.class);
        getQuery.setParameter("buId", buId);
        getQuery.setParameter("gName", name);
        List<SearchQueryBrandGroupEntity> recordsFetched = getQuery.getResultList();
        if (recordsFetched.size() > 0) {
            if (recordsFetched.get(0).getId().equals(Id)){
                return false;
            }else {
                return true;
            }
        } else {
            return false;
        }
    }

    public Map<String, BrandGroupingModel> getGroupedBrands(int bu, List<String> brandsList){
        Map<String, BrandGroupingModel> brandGroupMap = new HashMap<>();

        if(brandsList.size()>0) {
            String groupedBrandsQuery = "select DSBC.BRAND,TSQBG.GROUP_NAME, TSQBG.COLOR,TSQBG.ID \n" +
                    "FROM T_SEARCH_QUERY_BRAND_GROUP TSQBG\n" +
                    "inner join T_BRAND_GROUP_DETAIL TBGD on TSQBG.id = TBGD.SEARCH_QUERY_BRAND_GROUP_ID\n" +
                    "inner join DIM_SOV_BRAND_COUNTRY DSBC on TBGD.DIM_SOV_BRAND_COUNTRY_ID = DSBC.ID\n" +
                    "where TSQBG.BUSINESS_UNIT_ID = :bu \n" +
                    "AND lower(DSBC.BRAND) in (:brands) \n" +
                    "group by DSBC.BRAND, DSBC.id,TSQBG.GROUP_NAME, TSQBG.ID, TSQBG.COLOR;";


            Query query = getReplicaEntityManager().createNativeQuery(groupedBrandsQuery);
            query.setParameter("bu", bu);
            query.setParameter("brands", brandsList.stream().map(String::toLowerCase).collect(Collectors.toList()));
            List<Object[]> groupedBrands = query.getResultList();


            groupedBrands.forEach(
                    g -> {
                        if (g != null)
                            brandGroupMap.putIfAbsent(g[0].toString(), new BrandGroupingModel(g[1].toString(), g[2].toString(), Long.parseLong(g[3].toString())));
                        else
                            brandGroupMap.putIfAbsent(g[0].toString(), new BrandGroupingModel(null, null, null));
                    }
            );
        }
        return brandGroupMap;
    }
}
