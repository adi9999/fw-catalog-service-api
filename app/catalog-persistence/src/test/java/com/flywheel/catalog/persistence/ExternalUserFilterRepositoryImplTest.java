package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.filter.ExternalUserFilterModel;
import com.flywheel.catalog.persistence.entity.filter.ExternalUserFilterEntity;
import com.flywheel.catalog.persistence.mapper.filter.ExternalUserFilterPersistenceMapper;
import com.flywheel.commons.datatype.ExternalFilterSection;
import com.flywheel.commons.datatype.ExternalFilterType;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.junit.Assert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExternalUserFilterRepositoryImplTest {

    @InjectMocks
    private ExternalUserFilterRepositoryImpl externalUserFilterRepository;

    @Mock
    private static EntityManager entityManager;

    @Mock
    private ExternalUserFilterPersistenceMapper mapper;

    @Mock
    private Environment environment;

    @Mock
    AbstractRepositoryImpl abstractRepository;

    @BeforeEach
    public void setup() throws IllegalAccessException {
        MockitoAnnotations.initMocks(this);  }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(externalUserFilterRepository);
    }

    @Test
    public void testFindAllByBusinessUnit(){
        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);

        ExternalUserFilterEntity m1 = new ExternalUserFilterEntity();
        ExternalUserFilterEntity m2 = new ExternalUserFilterEntity();
        List<ExternalUserFilterEntity> expectedList = Arrays.asList(m1, m2);

        ExternalUserFilterModel n1 = new ExternalUserFilterModel();
        ExternalUserFilterModel n2 = new ExternalUserFilterModel();
        List<ExternalUserFilterModel> expectedList1 = Arrays.asList(n1, n2);

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);
        when(mapper.toModels(Mockito.anyList())).thenReturn(expectedList1);

        List<ExternalUserFilterModel> actualList =  externalUserFilterRepository.findAllByBusinessUnit(26L);
        Assert.assertNotNull(actualList);
        Assert.assertEquals(expectedList1,actualList);
    }

    @Test
    public void testFindAllByBusinessUnitZeroSizeList(){
        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);

        List<ExternalUserFilterEntity> expectedList = new ArrayList<>();
        List<ExternalUserFilterModel> expectedList1 = new ArrayList<>();

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        List<ExternalUserFilterModel> actualList =  externalUserFilterRepository.findAllByBusinessUnit(26L);
        Assert.assertNotNull(actualList);
        Assert.assertEquals(expectedList1,actualList);
    }

    @Test
    public void testFindByBuLabelSectionType(){
        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);

        ExternalUserFilterEntity m1 = new ExternalUserFilterEntity();
        List<ExternalUserFilterEntity> expectedList = Arrays.asList(m1);
        ExternalUserFilterModel n1 = new ExternalUserFilterModel();

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);
        var object = new ExternalUserFilterEntity();
        when(mapper.toModel(expectedList.get(0))).thenReturn(n1);

        ExternalUserFilterModel actualList =
                externalUserFilterRepository.findByBuLabelSectionType(471, "Priority Keyword", ExternalFilterSection.SEARCH, ExternalFilterType.STATIC);
        Assert.assertNotNull(actualList);
        Assert.assertEquals(n1,actualList);
    }

    @Test
    public void testFindByBuLabelSectionTypeZeroSizeList(){
        String[] activeProfiles = {"local"};
        TypedQuery query = mock(TypedQuery.class);


        List<ExternalUserFilterEntity> expectedList = new ArrayList<>();

        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(Mockito.anyString(),Mockito.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedList);

        ExternalUserFilterModel actualList =
                externalUserFilterRepository.findByBuLabelSectionType(471, "Priority Keyword", ExternalFilterSection.SEARCH, ExternalFilterType.STATIC);
        Assert.assertNull(actualList);
    }

}

