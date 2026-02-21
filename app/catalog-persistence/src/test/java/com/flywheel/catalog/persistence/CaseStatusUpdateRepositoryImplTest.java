package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.casegroup.CaseStatusUpdateModel;
import com.flywheel.catalog.api.model.poandinventorytracker.POMetricModel;
import com.flywheel.catalog.persistence.entity.CaseStatusUpdateEntity;
import com.flywheel.catalog.persistence.mapper.CaseStatusUpdatePersistenceMapper;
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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CaseStatusUpdateRepositoryImplTest {

    @InjectMocks
    private CaseStatusUpdateRepositoryImpl caseStatusUpdateRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private CaseStatusUpdatePersistenceMapper mapper;

    @Mock
    private Environment environment;

    @Mock
    AbstractRepositoryImpl abstractRepository;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(caseStatusUpdateRepository);
    }

    @Test
    public void deleteByBusinessUnitTrue(){
        Boolean expectedValue = true;
        Query query = mock(Query.class);
        when(entityManager.createNamedQuery(CaseStatusUpdateEntity.DELETE_EMAIL_SETTINGS_BY_BU)).thenReturn(query);
        when(query.setParameter(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.setParameter(Mockito.anyString(),Mockito.any()).executeUpdate()).thenReturn(2);
        Boolean retValue = caseStatusUpdateRepository.deleteByBusinessUnit(1L);
        Assert.assertEquals(expectedValue,retValue);
    }
    @Test
    public void deleteByBusinessUnitFalse(){
        Boolean expectedValue = false;
        Query query = mock(Query.class);
        when(entityManager.createNamedQuery(CaseStatusUpdateEntity.DELETE_EMAIL_SETTINGS_BY_BU)).thenReturn(query);
        when(query.setParameter(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.setParameter(Mockito.anyString(),Mockito.any()).executeUpdate()).thenReturn(0);
        Boolean retValue = caseStatusUpdateRepository.deleteByBusinessUnit(1L);
        Assert.assertEquals(expectedValue,retValue);
    }

    @Test
    public void getStatusUpdate(){

        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);

        CaseStatusUpdateEntity m1 = new CaseStatusUpdateEntity();
        CaseStatusUpdateEntity m2 = new CaseStatusUpdateEntity();
        List<CaseStatusUpdateEntity> expectedList = Arrays.asList(m1, m2);

        CaseStatusUpdateModel n1 = new CaseStatusUpdateModel();
        CaseStatusUpdateModel n2 = new CaseStatusUpdateModel();
        List<CaseStatusUpdateModel> expectedList1 = Arrays.asList(n1, n2);

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);
        when(mapper.toModels(Mockito.anyList())).thenReturn(expectedList1);

        List<CaseStatusUpdateModel> actualList =  caseStatusUpdateRepository.getCaseStatusUpdates(1L);
        Assert.assertNotNull(actualList);
        Assert.assertEquals(expectedList1,actualList);
    }
}
