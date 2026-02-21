package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.brandgrouping.BusinessUnitBrandColorModel;
import com.flywheel.catalog.persistence.entity.brandgrouping.BusinessUnitBrandColorEntity;
import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.catalog.persistence.mapper.brandgrouping.BusinessUnitBrandColorPersistenceMapperImpl;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.flywheel.commons.filter.ChangeReportFilter;
import org.junit.Assert;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class BusinessUnitBrandColorRepositoryImplTest {

    @InjectMocks
    private BusinessUnitBrandColorRepositoryImpl repository;


    @Mock
    private JdbcTemplate redshiftTemplate;

    @Mock
    AbstractRepositoryImpl abstractRepository;

    @Mock
    EntityManager entityManager;

    @Mock
    Environment environment;

    @Mock
    Query query;

    @Mock
    AbstractFilter filter;

    @Mock
    Root root;

    @Mock
    CriteriaQuery criteriaQuery;

    @Mock
    BusinessUnitBrandColorPersistenceMapperImpl businessUnitBrandColorPersistenceMapper;

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(repository);
    }

    @Test
    public void testCreateCriteriaQuery() {
        CriteriaQuery response =repository.createCriteriaQuery(filter,"TestSortAttribut",true,true,root,criteriaQuery);
        Assert.assertNotNull(response);
    }

    @Test
    public void testFindByBrandAndBU() {
        String[] activeProfiles = {"local"};
        TypedQuery typedQuery = mock(TypedQuery.class);
        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(anyString(),any())).thenReturn(typedQuery);
        BusinessUnitBrandColorEntity businessUnitBrandColorEntity = new BusinessUnitBrandColorEntity();
        businessUnitBrandColorEntity.setId(1l);
        businessUnitBrandColorEntity.setActive(true);
        businessUnitBrandColorEntity.setColor("White");
        BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
        businessUnitEntity.setId(1L);
        businessUnitBrandColorEntity.setBusinessUnit(businessUnitEntity);
        when(typedQuery.getResultList()).thenReturn(Collections.singletonList(businessUnitBrandColorEntity));
        BusinessUnitBrandColorModel businessUnitBrandColorModel = new BusinessUnitBrandColorModel();
        businessUnitBrandColorModel.setId(1L);
        businessUnitBrandColorModel.setColor("TestColor");
        when(repository.findByBrandAndBU(1l,2L)).thenReturn(Collections.singletonList(businessUnitBrandColorModel));
        List<BusinessUnitBrandColorModel> list =repository.findByBrandAndBU(1l,2L);
        Assert.assertNotNull(list);
        Assert.assertEquals(1,list.size());
        Assert.assertEquals("TestColor",list.get(0).getColor());

    }

    @Test
    public void testFindByColorAndBU() {
        String[] activeProfiles = {"local"};
        TypedQuery typedQuery = mock(TypedQuery.class);
        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(anyString(),any())).thenReturn(typedQuery);
        BusinessUnitBrandColorEntity businessUnitBrandColorEntity = new BusinessUnitBrandColorEntity();
        businessUnitBrandColorEntity.setId(1l);
        businessUnitBrandColorEntity.setActive(true);
        businessUnitBrandColorEntity.setColor("White");
        when(typedQuery.getResultList()).thenReturn(Collections.singletonList(businessUnitBrandColorEntity));
        boolean response =repository.findByColorAndBU("TestColor",2L);
        Assert.assertTrue(response);
    }

    @Test
    public void testGetStoreBrandColor() {
        List<Long> brandsList = new ArrayList<>();
        brandsList.add(1L);
        String[] activeProfiles = {"local"};
        List<Object[]> brandColor = new ArrayList<>() ;
        Object[] colors = {"testColor1","testColor2"};
        brandColor.add(colors);
        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        Query query = mock(Query.class);
        when(query.getResultList()).thenReturn(brandColor);
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        Map<String, String> brandColorMap  =repository.getStoreBrandColor(brandsList,2);
        Assert.assertEquals(1L,brandColorMap.size());
        Assert.assertNotNull(brandColorMap);
    }
}