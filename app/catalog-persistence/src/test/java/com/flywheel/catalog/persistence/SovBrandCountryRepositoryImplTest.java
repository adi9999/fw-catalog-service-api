package com.flywheel.catalog.persistence;

import com.flywheel.commons.repository.impl.AbstractRepositoryImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import org.testng.Assert;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SovBrandCountryRepositoryImplTest {

    @InjectMocks
    SovBrandCountryRepositoryImpl sovBrandCountryRepository;

    @Mock
    private Environment enviroment;

    @Mock
    private static EntityManager entityManager;

    @Test
    public void testInstantation(){
        Assert.assertNotNull(sovBrandCountryRepository);
    }

    @Test
    public void getBrandIdsTest(){
        Query query = mock(Query.class);
        String[] activeProfiles = {"local"};
        List<Object> list = new ArrayList<>();

        List<String> brandsList = new ArrayList<>();
        brandsList.add("! BIG DREAM");

        when(enviroment.getActiveProfiles()).thenReturn(activeProfiles);
        when(entityManager.createNativeQuery(Mockito.anyString())).thenReturn(query);
        when(query.getResultList()).thenReturn(list);

        Map<String,Long> actualresult = sovBrandCountryRepository.getBrandIds(26, brandsList);

        Assert.assertNotNull(actualresult);
    }

    @Test
    public void getQueryTest(){

        String expectedQuery = "select DSBC.brand, DSBC.id FROM DIM_SOV_BRAND_COUNTRY DSBC\n" +
                "inner join T_COUNTRY TC on TC.CODE = DSBC.COUNTRY\n" +
                "inner join T_CLIENT_COUNTRY TCC on TC.ID = TCC.COUNTRY_ID\n" +
                "inner join T_BUSINESS_UNIT TBU on TCC.ID = TBU.CLIENT_COUNTRY_ID\n" +
                "where TBU.id = 26 and password(brand) in (password('! BIG DREAM'))";

        List<String> brandsList = new ArrayList<>();
        brandsList.add("! BIG DREAM");
        String actualQuery = sovBrandCountryRepository.getQuery(26, brandsList);

        Assert.assertEquals(actualQuery, expectedQuery);
    }
}
