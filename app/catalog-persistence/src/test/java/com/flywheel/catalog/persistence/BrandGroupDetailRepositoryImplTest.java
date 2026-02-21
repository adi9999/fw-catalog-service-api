package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.brandgrouping.BrandGroupDetailModel;
import com.flywheel.catalog.api.model.brandgrouping.SearchQueryBrandGroupModel;
import com.flywheel.catalog.api.model.brandgrouping.SovBrandCountryModel;
import com.flywheel.catalog.persistence.entity.brandgrouping.BrandGroupDetailEntity;
import com.flywheel.catalog.persistence.entity.brandgrouping.SearchQueryBrandGroupEntity;
import com.flywheel.catalog.persistence.entity.brandgrouping.SovBrandCountryEntity;
import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.catalog.persistence.mapper.brandgrouping.BrandGroupDetailPersistenceMapper;
import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.junit.Before;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import org.testng.Assert;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Collections;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BrandGroupDetailRepositoryImplTest {

    @InjectMocks
    BrandGroupDetailRepositoryImpl brandGroupDetailRepository;

    @Mock
    Environment environment;

    @Mock
    private static EntityManager entityManager;

    @Mock
    private BrandGroupDetailPersistenceMapper mapper;

    @Mock
    AbstractRepositoryImpl abstractRepository;

    @Before
    public void setup(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInstantation(){
        Assert.assertNotNull(brandGroupDetailRepository);
    }

    @Test
    public void brandsAlreadyGroupedTest() {
        String[] env = {"local"};
        TypedQuery typedQuery = mock(TypedQuery.class);
        when(environment.getActiveProfiles()).thenReturn(env);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(anyString(), any())).thenReturn(typedQuery);

        BrandGroupDetailEntity brandGroupDetailEntity = new BrandGroupDetailEntity();
        brandGroupDetailEntity.setId(1L);
        brandGroupDetailEntity.setActive(true);

        when(typedQuery.getResultList()).thenReturn(Collections.singletonList(brandGroupDetailEntity));

        Long brandId = 682783L;
        Long buId = 26L;

        boolean result = brandGroupDetailRepository.brandsAlreadyGrouped(brandId, buId);

        Assert.assertTrue(result);
    }

    @Test
    public void deleteBrandGroupDetailsByGroupIdTest() {
        Boolean expectedResult = true;

        Query query = mock(Query.class);

        when(entityManager.createNamedQuery(BrandGroupDetailEntity.DELETE_ALL_BRAND_GROUP_DETAIL_ROWS_BY_GROUP_ID)).thenReturn(query);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        when(query.setParameter(anyString(), any()).executeUpdate()).thenReturn(2);

        Boolean actualvalue = brandGroupDetailRepository.deleteBrandGroupDetailsByGroupId(1L);

        Assert.assertEquals(expectedResult, actualvalue);
    }

    @Test
    public void brandGroupDetailsByGroupIdTest() {
        String[] activeProfiles = {"local"};
        TypedQuery typedQuery = mock(TypedQuery.class);
        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(anyString(),any())).thenReturn(typedQuery);

        BrandGroupDetailEntity brandGroupDetailEntity = new BrandGroupDetailEntity();
        brandGroupDetailEntity.setId(1L);
        brandGroupDetailEntity.setActive(true);
        when(typedQuery.getResultList()).thenReturn(Collections.singletonList(brandGroupDetailEntity));

        BrandGroupDetailModel brandGroupDetailModel = new BrandGroupDetailModel();
        brandGroupDetailModel.setId(1L);
        brandGroupDetailModel.setActive(true);
        brandGroupDetailModel.setSovBrandCountry(new SovBrandCountryModel());

        when(brandGroupDetailRepository.BrandGroupDetailsByGroupId(1L)).thenReturn(Collections.singletonList(brandGroupDetailModel));
        List<BrandGroupDetailModel> result = brandGroupDetailRepository.BrandGroupDetailsByGroupId(1L);

        Assert.assertNotNull(result);
        Assert.assertEquals(result.get(0).getId(), brandGroupDetailModel.getId());
        Assert.assertEquals(result.get(0).getActive(), brandGroupDetailModel.getActive());
    }

    @Test
    public void brandGroupDetailsByCountryIdTest() {
        String[] activeProfiles = {"local"};
        TypedQuery typedQuery = mock(TypedQuery.class);
        when(environment.getActiveProfiles()).thenReturn(activeProfiles);
        when(abstractRepository.getReplicaEntityManager()).thenReturn(entityManager);
        when(abstractRepository.getReplicaEntityManager().createNamedQuery(anyString(),any())).thenReturn(typedQuery);

        BrandGroupDetailEntity brandGroupDetailEntity = new BrandGroupDetailEntity();
        brandGroupDetailEntity.setId(1L);
        brandGroupDetailEntity.setActive(true);
        when(typedQuery.getResultList()).thenReturn(Collections.singletonList(brandGroupDetailEntity));

        BrandGroupDetailModel brandGroupDetailModel = new BrandGroupDetailModel();
        brandGroupDetailModel.setId(1L);
        brandGroupDetailModel.setActive(true);
        brandGroupDetailModel.setSovBrandCountry(new SovBrandCountryModel());

        when(brandGroupDetailRepository.BrandGroupDetailsByCountryId(1L, 2L)).thenReturn(brandGroupDetailModel);
        BrandGroupDetailModel result = brandGroupDetailRepository.BrandGroupDetailsByCountryId(1L, 2L);

        Assert.assertNotNull(result);
        Assert.assertEquals(result.getId(), brandGroupDetailModel.getId());
        Assert.assertEquals(result.getActive(), brandGroupDetailModel.getActive());
    }
}
