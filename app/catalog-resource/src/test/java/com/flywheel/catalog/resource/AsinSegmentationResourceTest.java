package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.service.AsinSegmentationDetailService;
import com.flywheel.catalog.resource.mapper.segmentation.AsinSegmentationDetailResourceMapper;
import com.flywheel.catalog.resource.mapper.segmentation.AsinSegmentationResourceMapper;
import com.flywheel.catalog.resource.mapper.segmentation.AsinSegmentationTypeFragmentResourceMapper;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RunWith(SpringJUnit4ClassRunner.class)
public class AsinSegmentationResourceTest {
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
        @Bean
        @Qualifier("asynchWebConcurrentTaskExecutor")
        public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor() {
            return Mockito.mock(ConcurrentTaskExecutor.class);
        }

        // instantiate an unused ConcurrentTaskExecutor so that the qualifier used in the
        // real ConcurrentTaskExecutor injection can be tested
        @MockBean
        public ConcurrentTaskExecutor junkConcurrentTaskExecutor;

        @MockBean
        public AsinSegmentationDetailService asinSegmentationDetailService;

        @MockBean
        public AsinSegmentationResourceMapper asinSegmentationMapper;

        @MockBean
        public AsinSegmentationDetailResourceMapper asinSegmentationDetailMapper;

        @MockBean
        public AsinSegmentationTypeFragmentResourceMapper fragmentResourceMapper;

        @MockBean
        public FlywheelUserDetails flywheelUserDetails;

        // the test subject
        @Bean
        public AsinSegmentationResource asinSegmentationResource() {
            return new AsinSegmentationResource();
        }
    }

    // make the test subject available from the context to the tests
    @Autowired
    private AsinSegmentationResource subject;

    // make the AsinSegmentationDetailService available to assert its call count
    @Autowired
    private AsinSegmentationDetailService asinSegmentationDetailService;

    @Autowired
    private FlywheelUserDetails flywheelUserDetails;

    // get a reference to the asynchWebConcurrentTaskExecutor directly from the context
    // we'll use this to validate WebAsyncTask results to assert that those tasks will
    // run on the expected executor
    @Autowired
    @Qualifier("asynchWebConcurrentTaskExecutor")
    private ConcurrentTaskExecutor executor;

    @Test
    public void testAsynchWebExecutorInstantiation() {
        Assert.assertNotNull(subject);
    }

//    /**
//     * A simple test to demonstrate what properties Mockito provides to assert on.
//     */
//    @Test
//    public void testCreate() {
//        final int modelsCount = 10;
//        List<AsinSegmentationDetailResourceModel> asinSegmentationDetailResourceModels = new ArrayList<>(modelsCount);
//        for(int index=0; index<modelsCount; ++index) {
//            AsinSegmentationDetailResourceModel asinSegmentationDetailResourceModel = new AsinSegmentationDetailResourceModel();
//            asinSegmentationDetailResourceModel.setActive(Boolean.TRUE);
//            asinSegmentationDetailResourceModel.setAsinId(Long.valueOf(1000 + index));
//            asinSegmentationDetailResourceModel.setAsinSegmentationValueId(Long.valueOf(2000 + index));
//            asinSegmentationDetailResourceModel.setId(Long.valueOf(index));
//
//            asinSegmentationDetailResourceModels.add(asinSegmentationDetailResourceModel);
//        }
//
//        ResponseEntity<?> result = subject.create(asinSegmentationDetailResourceModels, flywheelUserDetails);
//        Assert.assertNotNull(result);
//        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
//
//        // assert that the AsinSegmentationDetailService got called for each AsinSegmentationDetailResourceModel
//        Mockito.verify(asinSegmentationDetailService, Mockito.times(modelsCount)).upsert(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong());
//    }
//
//    @Test
//    public void testCreateZeroLength() {
//        List<AsinSegmentationDetailResourceModel> asinSegmentationDetailResourceModels = new ArrayList<>(0);
//
//        ResponseEntity<?> result = subject.create(asinSegmentationDetailResourceModels, flywheelUserDetails);
//        Assert.assertNotNull(result);
//        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
//    }

    @Test
    public void testExportAsinSegmentation() {
        final AsinSegmentationFilter filter = new AsinSegmentationFilter();

        WebAsyncTask<UploadedFileResourceModel> result = subject.exportAsinSegmentation(filter, flywheelUserDetails);
        Assert.assertNotNull(result);
        Assert.assertEquals(result.getExecutor(), executor);

        // validate the timeout properties are correctly obtained
        Assert.assertEquals(result.getTimeout(), Long.valueOf(900000L));
    }

    @Test
    public void testImportAsinSegmentation() throws IOException {
        MultipartFile file = null;
        Long businessUnitId = 0L;

        WebAsyncTask<String> result = subject.importAsinSegmentation(file, businessUnitId, flywheelUserDetails);
        Assert.assertNotNull(result);
        Assert.assertEquals(result.getExecutor(), executor);

        // validate the timeout properties are correctly obtained
        Assert.assertEquals(result.getTimeout(), Long.valueOf(900000L));
    }
}
