package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.api.service.ProfitabilityBusinessUnitValueService;
import com.flywheel.catalog.api.service.ProfitabilityNetPPMService;
import com.flywheel.catalog.resource.mapper.ChangeReportEmailResourceMapper;
import com.flywheel.catalog.resource.mapper.profitability.ProfitabilityNetPpmResourceMapper;
import com.flywheel.catalog.resource.mapper.profitability.ProfitabilityNetPpmTotalResourceMapper;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityBusinessUnitValueResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ProfitabilityNetPPMFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ContextConfiguration(classes={com.flywheel.catalog.resource.ProfitabilityNetPPMResourceTest.TestConfiguration.class})
public class ProfitabilityNetPPMResourceTest extends AbstractTestNGSpringContextTests {
        /**
         * This is the configuration for the Spring context within which the unit tests will run.
         * NOTE: initially the mock objects are "dumb" implementations that are only used to satisfy
         * reference requirements. Smarter implementations WILL be required to satisfy the requirements
         * of more unit tests.
         */
        @Configuration
        @PropertySource(value = {"classpath:TestConfigurationProperties.properties"})
        static class TestConfiguration {
            // create mock or real objects needed by the test subject
            @MockBean
            private ProfitabilityNetPPMService netPPMService;

            @MockBean
            private ProfitabilityNetPpmResourceMapper profitabilityNetPpmResourceMapper;

            @MockBean
            public FlywheelUserDetails flywheelUserDetails;

            @MockBean
            public ProfitabilityNetPPMFilter netPpmFilter;

            @MockBean
            ProfitabilityBusinessUnitValueService service;

            @MockBean
            ProfitabilityNetPpmTotalResourceMapper profitabilityNetPpmTotalResourceMapper;

            @Bean
            @Qualifier("asynchWebConcurrentTaskExecutor")
            public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor() {
                return Mockito.mock(ConcurrentTaskExecutor.class);
            }
            // the test subject
            @Bean
            public ProfitabilityNetPPMResource ProfitabilityNetPPMResource() {
                return new ProfitabilityNetPPMResource();
            }
        }

        // make the test subject available from the context to the tests
        @Autowired
        private ProfitabilityNetPPMResource subject;

    @Autowired
    public FlywheelUserDetails flywheelUserDetails;

    @Autowired
    public ProfitabilityNetPPMFilter netPpmFilter;

    @Autowired
    ProfitabilityNetPPMService service;

    @Autowired
    ProfitabilityNetPpmTotalResourceMapper profitabilityNetPpmTotalResourceMapper;

        // get a reference to the asynchWebConcurrentTaskExecutor directly from the context
        // we'll use this to validate WebAsyncTask results to assert that those tasks will
        // run on the expected executor
        @Autowired
        @Qualifier("asynchWebConcurrentTaskExecutor")
        private ConcurrentTaskExecutor executor;

        /**
         * Simply tests that the Injected references are available
         */
        @Test
        public void testInstantiation() {
            Assert.assertNotNull(subject);
        }

        @Test
        public void testProfitabilityNetPPMExport() throws IOException {
            WebAsyncTask<UploadedFileResourceModel> result = subject.export(netPpmFilter, flywheelUserDetails);
            Assert.assertNotNull(result);

            // validate that the correct executor wil be used
            Assert.assertEquals(result.getExecutor(), executor);
        }

    @DataProvider
    public Object[][] allDataProvider() {

        ProfitabilityNetPPMFilter profitabilityNetPPMFilter = new ProfitabilityNetPPMFilter();
        profitabilityNetPPMFilter.setBusinessUnitId(39L);
        return new Object[][] {
                {       profitabilityNetPPMFilter,
                        createFlywheelUserDetails(Collections.singletonList(Long.valueOf(39L))),
                        HttpStatus.OK}
        };
    }

    @Test(dataProvider = "allDataProvider")
    public void testGetAllAsin(
            final ProfitabilityNetPPMFilter profitabilityNetPPMFilter,
            final FlywheelUserDetails flywheelUserDetails,
            final HttpStatus expectedStatus) throws Exception {

            PaginationList<ProfitabilityNetPpmModel> model = new PaginationList<>();
        when(service.findAll(Mockito.any())).thenReturn(model);
        ResponseEntity<?> response = subject.getAllAsinData(profitabilityNetPPMFilter,flywheelUserDetails);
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
