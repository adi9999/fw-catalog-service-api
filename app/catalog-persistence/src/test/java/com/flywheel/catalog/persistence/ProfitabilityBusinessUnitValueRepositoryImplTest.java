package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.catalog.persistence.entity.profitability.ProfitabilityBusinessUnitValueEntity;
import com.flywheel.catalog.persistence.mapper.ProfitabilityBusinessUnitValuePersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import javax.persistence.criteria.CriteriaQuery;
import org.junit.Assert;
import org.junit.Before;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import org.junit.Test;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProfitabilityBusinessUnitValueRepositoryImplTest {

    @InjectMocks
    ProfitabilityBusinessUnitValueRepositoryImpl profitabilityBusinessUnitValueRepository;

    @Mock
    private Environment environment;

    @Mock
    AbstractRepositoryImpl abstractRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private AbstractFilter filter;

    @Mock
    private Root root;

    @Mock
    private CriteriaQuery query;

    @Mock
    ProfitabilityBusinessUnitValuePersistenceMapper profitabilityBusinessUnitValuePersistenceMapper;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(profitabilityBusinessUnitValueRepository);
    }

    @Test
    public void getBusinessUnitValuesTest() {
        Long businessUnitId = 26L;
        Long expectedId = 26L;
        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);

        List<ProfitabilityBusinessUnitValueEntity> profitabilityBusinessUnitValueEntities = new ArrayList<>();
        ProfitabilityBusinessUnitValueEntity profitabilityBusinessUnitValueEntity = new ProfitabilityBusinessUnitValueEntity();
        profitabilityBusinessUnitValueEntities.add(profitabilityBusinessUnitValueEntity);

        ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel = new ProfitabilityBusinessUnitValueModel();
        profitabilityBusinessUnitValueModel.setBusinessUnit(new BusinessUnitModel());
        profitabilityBusinessUnitValueModel.getBusinessUnit().setId(26L);

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(), any())).thenReturn(query);
        when(query.setParameter(Mockito.anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(profitabilityBusinessUnitValueEntities);
        when(profitabilityBusinessUnitValuePersistenceMapper.toModel(any())).thenReturn(profitabilityBusinessUnitValueModel);

        ProfitabilityBusinessUnitValueModel actual = profitabilityBusinessUnitValueRepository.getBusinessUnitValues(businessUnitId);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());
    }

    @Test
    public void getBusinessUnitValuesNullTest() {
        Long businessUnitId = 26L;
        Long expectedId = 26L;
        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);

        List<ProfitabilityBusinessUnitValueEntity> profitabilityBusinessUnitValueEntities = new ArrayList<>();

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(), any())).thenReturn(query);
        when(query.setParameter(Mockito.anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(profitabilityBusinessUnitValueEntities);

        ProfitabilityBusinessUnitValueModel actual = profitabilityBusinessUnitValueRepository.getBusinessUnitValues(businessUnitId);
        Assert.assertNull(actual);
    }

    @Test
    public void testCreateCriteriaQuery() {
        String sortAttribute = "attribute";
        Boolean orderAscending = true;
        Boolean addSorting = false;

        CriteriaQuery result = profitabilityBusinessUnitValueRepository.createCriteriaQuery(filter, sortAttribute, orderAscending, addSorting, root, query);

        Assert.assertEquals("The returned CriteriaQuery should be the same as the one passed to the method", result.toString(), query.toString());
    }

    @Test
    public void testGetMapper() {
        AbstractPersistenceMapper<ProfitabilityBusinessUnitValueEntity, ProfitabilityBusinessUnitValueModel> result = profitabilityBusinessUnitValueRepository.getMapper();
        Assert.assertEquals("The returned mapper should be the same as the one in the repository", result, profitabilityBusinessUnitValuePersistenceMapper);
    }

}
