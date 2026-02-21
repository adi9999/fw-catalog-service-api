package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sov.BrandGroupingModel;
import com.flywheel.catalog.persistence.entity.brandgrouping.SearchQueryBrandGroupEntity;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import org.springframework.core.env.Environment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SearchQueryBrandGroupRepositoryImplTest {

    @InjectMocks
    SearchQueryBrandGroupRepositoryImpl searchQueryBrandGroupRepository;

    @Mock
    private Environment environment;

    @Mock
    AbstractRepositoryImpl abstractRepository;

    @Mock
    private EntityManager entityManager;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(searchQueryBrandGroupRepository);
    }

    @Test
    public void findGroupByNameAndBusinessUnitTrue(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);
        Boolean expected = true;
        List<SearchQueryBrandGroupEntity> expectedList = new ArrayList<>();
        SearchQueryBrandGroupEntity searchQueryBrandGroupEntity = new SearchQueryBrandGroupEntity();
        expectedList.add(searchQueryBrandGroupEntity);

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        Boolean actual =  searchQueryBrandGroupRepository.findGroupByNameAndBusinessUnit(1L,"zarar");
        Assert.assertEquals(expected,actual);
    }

    @Test
    public void findGroupByNameAndBusinessUnitFalse(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);
        Boolean expected = false;
        List<SearchQueryBrandGroupEntity> expectedList = new ArrayList<>();
        SearchQueryBrandGroupEntity searchQueryBrandGroupEntity;

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        Boolean actual =  searchQueryBrandGroupRepository.findGroupByNameAndBusinessUnit(1L,"zarar");
        Assert.assertEquals(expected,actual);
    }

    @Test
    public void findGroupByColorAndBusinessUnitTrue(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);
        Boolean expected = true;
        List<SearchQueryBrandGroupEntity> expectedList = new ArrayList<>();
        SearchQueryBrandGroupEntity searchQueryBrandGroupEntity = new SearchQueryBrandGroupEntity();
        expectedList.add(searchQueryBrandGroupEntity);

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        Boolean actual =  searchQueryBrandGroupRepository.findGroupByColorAndBusinessUnit(1L,"Blue");
        Assert.assertEquals(expected,actual);
    }

    @Test
    public void findGroupByColorAndBusinessUnitFalse(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);
        Boolean expected = false;
        List<SearchQueryBrandGroupEntity> expectedList = new ArrayList<>();
        SearchQueryBrandGroupEntity searchQueryBrandGroupEntity;

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        Boolean actual =  searchQueryBrandGroupRepository.findGroupByColorAndBusinessUnit(1L,"Blue");
        Assert.assertEquals(expected,actual);
    }

    @Test
    public void findGroupByColorTrue(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);
        Boolean expected = true;
        List<SearchQueryBrandGroupEntity> expectedList = new ArrayList<>();
        SearchQueryBrandGroupEntity searchQueryBrandGroupEntity = new SearchQueryBrandGroupEntity();
        searchQueryBrandGroupEntity.setId(2L);
        expectedList.add(searchQueryBrandGroupEntity);

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        Boolean actual =  searchQueryBrandGroupRepository.findGroupByColor(1L,"Green");
        Assert.assertEquals(expected,actual);
    }

    @Test
    public void findGroupByColorFalse(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);
        Boolean expected = false;
        List<SearchQueryBrandGroupEntity> expectedList = new ArrayList<>();
        SearchQueryBrandGroupEntity searchQueryBrandGroupEntity;

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        Boolean actual =  searchQueryBrandGroupRepository.findGroupByColor(1L,"Green");
        Assert.assertEquals(expected,actual);
    }

    @Test
    public void findGroupByNameTrue(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);
        Boolean expected = true;
        List<SearchQueryBrandGroupEntity> expectedList = new ArrayList<>();
        SearchQueryBrandGroupEntity searchQueryBrandGroupEntity = new SearchQueryBrandGroupEntity();
        searchQueryBrandGroupEntity.setId(2L);
        expectedList.add(searchQueryBrandGroupEntity);

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        Boolean actual =  searchQueryBrandGroupRepository.findGroupByName(1L,1L,"John");
        Assert.assertEquals(expected,actual);
    }

    @Test
    public void findGroupByNameFalse(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);
        Boolean expected = false;
        List<SearchQueryBrandGroupEntity> expectedList = new ArrayList<>();
        SearchQueryBrandGroupEntity searchQueryBrandGroupEntity;

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        Boolean actual =  searchQueryBrandGroupRepository.findGroupByName(1L,1L,"Chris");
        Assert.assertEquals(expected,actual);
    }

    @Test
    public void getGroupedBrands(){
        Query query = mock(Query.class);
        String[] activeProfiles = {"local"};
        List<Object> list = new ArrayList<>();
        List<String> brand = new ArrayList<>();
        brand.add("Sapphire");
        brand.add("Khaadi");
        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNativeQuery(Mockito.anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        Map<String, BrandGroupingModel> actualList = searchQueryBrandGroupRepository.getGroupedBrands(1, brand);
        Assert.assertNotNull(actualList);
    }
}