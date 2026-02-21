package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.sov.ReverseSovModel;
import com.flywheel.catalog.api.service.ReverseSovService;
import com.flywheel.commons.context.TransactionContext;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.filter.ReverseSovReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;


@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes={ReverseSovResourceTest.TestConfiguration.class})
public class ReverseSovResourceTest extends AbstractTestNGSpringContextTests {

    @PropertySource(value = {"classpath:TestConfigurationProperties.properties"})
    static class TestConfiguration {

        @MockBean
        public FlywheelUserDetails flywheelUserDetails;

        @Bean
        @Qualifier("asynchWebConcurrentTaskExecutor")
        public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor() {
            return Mockito.mock(ConcurrentTaskExecutor.class);
        }
        // the test subject
        @Bean
        public ReverseSovResource reverseSovResource() { return new ReverseSovResource();
        }


        @MockBean
        public ReverseSovService service;


    }

    // make the test subject available from the context to the tests
    @Autowired
    private ReverseSovResource subject;

    @Autowired
    public ReverseSovService service;

    @Autowired
    private FlywheelUserDetails flywheelUserDetails;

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
    public void testGetReverseSovData() throws IOException {
        TransactionContext context = new TransactionContext(Collections.singletonList(1L),
                Collections.singletonList("1"), "test");
        TransactionContextFilter.setUserContext(context);

        flywheelUserDetails = new FlywheelUserDetails();
        flywheelUserDetails.setBusinessUnitIds(Collections.singletonList(1L));

        ReverseSovReportFilter reverseSovFilter = new ReverseSovReportFilter();

        reverseSovFilter.setStartDate(new Date().toString());
        reverseSovFilter.setEndDate(new Date().toString());
        reverseSovFilter.setFrequency(Interval.DAILY);
        reverseSovFilter.setBusinessUnitId(1L);
        reverseSovFilter.setPlacements(new ArrayList<>());
        reverseSovFilter.setPagingAttributes(new PagingAttributes());

        ReverseSovModel model = new ReverseSovModel();
        model.setKeywords(new ArrayList<>());
        Mockito.when(service.getReverseSovDataByFilter(any())).thenReturn(model);

        ResponseEntity<?> response = subject.getReverseSovData(reverseSovFilter);
        org.testng.Assert.assertNotNull(response);
        org.testng.Assert.assertEquals(response.getStatusCode(), HttpStatus.OK);

    }

    @Test
    public void testGetBrandFilterData() throws IOException {
        TransactionContext context = new TransactionContext(Collections.singletonList(1L),
                Collections.singletonList("1"), "test");
        TransactionContextFilter.setUserContext(context);

        flywheelUserDetails = new FlywheelUserDetails();
        flywheelUserDetails.setBusinessUnitIds(Collections.singletonList(1L));

        List<String> brands = new ArrayList<>();
        brands.add("test");

        Mockito.when(service.getBrandFilterData(any())).thenReturn(brands);

        ResponseEntity<?> response = subject.getBrandFilterData(1L);
        org.testng.Assert.assertNotNull(response);
        org.testng.Assert.assertEquals(response.getStatusCode(), HttpStatus.OK);
    }

    @Test
    public void testGetSegmentedBrands() throws IOException {
        TransactionContext context = new TransactionContext(Collections.singletonList(1L),
                Collections.singletonList("1"), "test");
        TransactionContextFilter.setUserContext(context);

        flywheelUserDetails = new FlywheelUserDetails();
        flywheelUserDetails.setBusinessUnitIds(Collections.singletonList(1L));

        List<String> brands = new ArrayList<>();
        brands.add("test");
        Mockito.when(service.getSegmentedBrandFilterData(any())).thenReturn(brands);

        ResponseEntity<?> response = subject.getSegmentedBrands(1L, flywheelUserDetails);
        org.testng.Assert.assertNotNull(response);
        org.testng.Assert.assertEquals(response.getStatusCode(), HttpStatus.OK);

    }

    @Test
    public void testGetReverseSovDataFileURL() {
        final ReverseSovReportFilter filter = new ReverseSovReportFilter();
        WebAsyncTask<UploadedFileResourceModel> result = subject.getReverseSovDataFileURL(filter);
        org.junit.Assert.assertNotNull(result);
        org.junit.Assert.assertEquals(result.getExecutor(), executor);

        // validate the timeout properties are correctly obtained
        org.junit.Assert.assertEquals(result.getTimeout(), Long.valueOf(900000L));
    }

}

