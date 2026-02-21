package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.service.RetailDashboardService;
import com.flywheel.catalog.resource.mapper.RetailDashboard.AvailabilityStatusTrendResourceMapper;
import com.flywheel.catalog.resource.mapper.RetailDashboard.ChangesLevelASINSummaryResourceMapper;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;

@ContextConfiguration(classes={RetialDashboardResourceTest.TestConfiguration.class})
public class RetialDashboardResourceTest extends AbstractTestNGSpringContextTests {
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
        private RetailDashboardService retailService;

        @MockBean
        private AvailabilityStatusTrendResourceMapper availabilityTrendMapper;

        @MockBean
        private ChangesLevelASINSummaryResourceMapper asinSummaryMapper;

        @MockBean
        public FlywheelUserDetails flywheelUserDetails;

        @MockBean
        public ChangeReportFilter changeReportFilter;

        @Bean
        @Qualifier("asynchWebConcurrentTaskExecutor")
        public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor() {
            return Mockito.mock(ConcurrentTaskExecutor.class);
        }
        // the test subject
        @Bean
        public RetailDashboardResource retailDashboardResource() {
            return new RetailDashboardResource();
        }
    }

    // make the test subject available from the context to the tests
    @Autowired
    private RetailDashboardResource subject;

    // get a reference to the asynchWebConcurrentTaskExecutor directly from the context
    // we'll use this to validate WebAsyncTask results to assert that those tasks will
    // run on the expected executor
    @Autowired
    @Qualifier("asynchWebConcurrentTaskExecutor")
    private ConcurrentTaskExecutor executor;

    @Autowired
    private FlywheelUserDetails flywheelUserDetails;

    @Autowired
    private ChangeReportFilter changeReportFilter;


    /**
     * Simply tests that the Injected references are available
     */
    @Test
    public void testInstantiation() {
        Assert.assertNotNull(subject);
    }

    @Test
    public void testExportBuyBoxWinners() throws IOException {
        WebAsyncTask<UploadedFileResourceModel> result = subject.exportChangeReport(changeReportFilter, flywheelUserDetails);
        Assert.assertNotNull(result);

        // validate that the correct executor wil be used
        Assert.assertEquals(result.getExecutor(), executor);

        // validate that the timeout was correctly obtained from properties
        Assert.assertEquals(1000L, result.getTimeout().longValue());
    }

}
