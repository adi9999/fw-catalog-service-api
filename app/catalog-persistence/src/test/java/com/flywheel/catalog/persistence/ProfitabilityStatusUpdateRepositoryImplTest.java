package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.catalog.persistence.entity.profitability.ProfitabilityStatusUpdateEntity;
import com.flywheel.catalog.persistence.mapper.ProfitabilityStatusUpdatePersistenceMapper;
import com.flywheel.commons.filter.AbstractFilter;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.junit.Assert;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.core.env.Environment;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProfitabilityStatusUpdateRepositoryImplTest {

    @InjectMocks
    ProfitabilityStatusUpdateRepositoryImpl profitabilityStatusUpdateRepository;

    @Mock
    private Environment environment;

    @Mock
    AbstractRepositoryImpl abstractRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    ProfitabilityStatusUpdatePersistenceMapper profitabilityStatusUpdatePersistenceMapper;

    @Mock
    CriteriaQuery<Object> query;

    @Mock
    Root<Object> mockARoot;

    @Mock
    AbstractFilter filter;

    @BeforeMethod
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(profitabilityStatusUpdateRepository);
    }

    @Test
    public void getProfitabilityStatusUpdatesTest() {
        Long businessUnitId = 26L;
        Long expectedId = 26L;
        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);

        List<ProfitabilityStatusUpdateEntity> profitabilityStatusUpdateEntities = new ArrayList<>();
        ProfitabilityStatusUpdateEntity profitabilityStatusUpdateEntity = new ProfitabilityStatusUpdateEntity();
        profitabilityStatusUpdateEntities.add(profitabilityStatusUpdateEntity);

        ProfitabilityStatusUpdateModel profitabilityStatusUpdateModel = new ProfitabilityStatusUpdateModel();
        profitabilityStatusUpdateModel.setBusinessUnit(new BusinessUnitModel());
        profitabilityStatusUpdateModel.getBusinessUnit().setId(26L);

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(entityManager.createNamedQuery(Mockito.anyString(), any())).thenReturn(query);
        when(query.setParameter(Mockito.anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(profitabilityStatusUpdateEntities);
        when(profitabilityStatusUpdatePersistenceMapper.toModel(any())).thenReturn(profitabilityStatusUpdateModel);

        ProfitabilityStatusUpdateModel actual = profitabilityStatusUpdateRepository.getProfitabilityStatusUpdates(businessUnitId);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());

        when(query.getResultList()).thenReturn(new ArrayList<>());
        actual = profitabilityStatusUpdateRepository.getProfitabilityStatusUpdates(businessUnitId);
        Assert.assertEquals(null,actual);

    }

    @Test
    public void getMapperTest() {
        profitabilityStatusUpdateRepository.getMapper();
    }

    @Test
    public void getCreateCriteriaQueryTest() {
       CriteriaQuery result= profitabilityStatusUpdateRepository.createCriteriaQuery(filter,"asc", true, false, mockARoot, query);
       Assert.assertEquals(null, result);
    }

}
