package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.service.ProfitabilityBusinessUnitValueService;
import com.flywheel.catalog.resource.mapper.profitability.ProfitabilityBusinessUnitValueResourceMapper;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityBusinessUnitValueResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ContextConfiguration(classes={ProfitabilityBusinessUnitValueResourceTest.TestConfiguration.class})
public class ProfitabilityBusinessUnitValueResourceTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private ProfitabilityBusinessUnitValueResource profitabilityBusinessUnitValueResource;

    @Autowired
    private ProfitabilityBusinessUnitValueResourceMapper profitabilityBusinessUnitValueResourceMapper;

    @DataProvider
    public Object[][] updateDataProvider() {

        ProfitabilityBusinessUnitValueResourceModel profitabilityBusinessUnitValueResourceModel = new ProfitabilityBusinessUnitValueResourceModel();
        profitabilityBusinessUnitValueResourceModel.setBusinessUnitId(Long.valueOf(42L));
        return new Object[][] {
                {       profitabilityBusinessUnitValueResourceModel,
                        createFlywheelUserDetails(Collections.singletonList(Long.valueOf(42L))),
                        HttpStatus.OK}
        };
    }

    @Test(dataProvider = "updateDataProvider")
    public void testUpdate(
            final ProfitabilityBusinessUnitValueResourceModel profitabilityBusinessUnitValueResourceModel,
            final FlywheelUserDetails flywheelUserDetails,
            final HttpStatus expectedStatus) throws Exception {

        ResponseEntity<?> response = profitabilityBusinessUnitValueResource.updateBusinessUnitLevelValue(profitabilityBusinessUnitValueResourceModel, flywheelUserDetails);
        Assert.assertEquals(response.getStatusCode(), expectedStatus);
    }

    @DataProvider
    public Object[][] getDataProvider() {

       return new Object[][] {
                {
                    26L,
                    createFlywheelUserDetails(Arrays.asList(26L))
                }
        };
    }

    @Test(dataProvider = "getDataProvider")
    public void testGetBusinessUnitValues(final Long businessUnitId,final FlywheelUserDetails userDetails)
    {
        Mockito.doReturn(getProfitabilityResourceObject()).when(profitabilityBusinessUnitValueResourceMapper).toResourceModel(any());
        ResponseEntity<?> response = profitabilityBusinessUnitValueResource.getProfitabilityStatusUpdates(businessUnitId, userDetails);
        Assert.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    private ProfitabilityBusinessUnitValueResourceModel getProfitabilityResourceObject() {
        ProfitabilityBusinessUnitValueResourceModel profitabilityBusinessUnitValueResourceModel = new ProfitabilityBusinessUnitValueResourceModel();
        profitabilityBusinessUnitValueResourceModel.setBusinessUnitId(26L);
        profitabilityBusinessUnitValueResourceModel.setNetPpmBasePercentage(0.0);
        profitabilityBusinessUnitValueResourceModel.setNetPpmFreightPercentage(0.0);
        profitabilityBusinessUnitValueResourceModel.setNetPpmDAPercentage(0.0);
        profitabilityBusinessUnitValueResourceModel.setNetPpmEstimateShipping(0.0);
        profitabilityBusinessUnitValueResourceModel.setContributionProfitBasePercentage(0.0);
        profitabilityBusinessUnitValueResourceModel.setContributionProfitFreightPercentage(0.0);
        profitabilityBusinessUnitValueResourceModel.setContributionProfitDAPercentage(0.0);
        profitabilityBusinessUnitValueResourceModel.setContributionProfitEstimateShipping(0.0);
        return profitabilityBusinessUnitValueResourceModel;
    }


    public static class TestConfiguration {
        @Bean
        public ProfitabilityBusinessUnitValueService keywordService() {
            ProfitabilityBusinessUnitValueService mock = Mockito.mock(ProfitabilityBusinessUnitValueService.class);
            return mock;
        }

        @Bean
        public ProfitabilityBusinessUnitValueResource profitabilityBusinessUnitValueResource() {
            return new ProfitabilityBusinessUnitValueResource();
        }

        @MockBean
        private ProfitabilityBusinessUnitValueResourceMapper profitabilityBusinessUnitValueResourceMapper;

    }
    private static FlywheelUserDetails createFlywheelUserDetails(final List<Long> buIds) {
            FlywheelUserDetails flywheelUserDetails = new FlywheelUserDetails();
            flywheelUserDetails.setBusinessUnitIds(buIds);
            flywheelUserDetails.setOrganizationIds(Collections.singletonList(1L));
            Map<Long, Set<Long>> buOrgs = new HashMap<>();
            flywheelUserDetails.getBusinessUnitIds().forEach(bu -> {
                buOrgs.put(bu, Set.of(1L));
            });
            flywheelUserDetails.setBusinessUnitOrganizations(buOrgs);
            return flywheelUserDetails;
    }
}
