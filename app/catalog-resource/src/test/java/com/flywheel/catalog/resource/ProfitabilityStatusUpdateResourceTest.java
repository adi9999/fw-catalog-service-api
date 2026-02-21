package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.service.ProfitabilityStatusUpdateService;
import com.flywheel.catalog.resource.mapper.profitability.ProfitabilityStatusUpdateResourceMapper;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityStatusUpdateResourceModel;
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

@ContextConfiguration(classes={ProfitabilityStatusUpdateResourceTest.TestConfiguration.class})
public class ProfitabilityStatusUpdateResourceTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private ProfitabilityStatusUpdateResource profitabilityStatusUpdateResource;

    @Autowired
    private ProfitabilityStatusUpdateResourceMapper profitabilityStatusUpdateResourceMapper;

    public static class TestConfiguration {
        @Bean
        public ProfitabilityStatusUpdateService profitabilityStatusUpdateService() {
            ProfitabilityStatusUpdateService mock = Mockito.mock(ProfitabilityStatusUpdateService.class);
            return mock;
        }

        @Bean
        public ProfitabilityStatusUpdateResource profitabilityStatusUpdateResource() {
            return new ProfitabilityStatusUpdateResource();
        }

        @MockBean
        private ProfitabilityStatusUpdateResourceMapper profitabilityStatusUpdateResourceMapper;

    }

    @Test
    public void testGetProfitabilityStatusUpdates() {

        ResponseEntity<?> response = profitabilityStatusUpdateResource.getProfitabilityStatusUpdates(42L, createFlywheelUserDetails(Collections.singletonList(Long.valueOf(42L))));
        Assert.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @DataProvider
        public Object[][] saveProfitabilityStatusUpdateDataProvider() {

        ProfitabilityStatusUpdateResourceModel profitabilityStatusUpdateResourceModel = new ProfitabilityStatusUpdateResourceModel();
        profitabilityStatusUpdateResourceModel.setBusinessUnitId(Long.valueOf(42L));
            return new Object[][] {
                    {       profitabilityStatusUpdateResourceModel,
                            createFlywheelUserDetails(Collections.singletonList(Long.valueOf(42L))),
                            HttpStatus.CREATED}
            };
        }

        @Test(dataProvider = "saveProfitabilityStatusUpdateDataProvider")
        public void testSaveProfitabilityStatusUpdate(
                final ProfitabilityStatusUpdateResourceModel profitabilityStatusUpdateResourceModel,
                final FlywheelUserDetails flywheelUserDetails,
                final HttpStatus expectedStatus) throws Exception {

            ResponseEntity<?> response = profitabilityStatusUpdateResource.saveProfitabilityStatusUpdate(profitabilityStatusUpdateResourceModel, flywheelUserDetails);
            Assert.assertEquals(response.getStatusCode(), expectedStatus);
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
