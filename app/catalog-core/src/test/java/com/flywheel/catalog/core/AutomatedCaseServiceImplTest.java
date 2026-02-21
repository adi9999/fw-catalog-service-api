package com.flywheel.catalog.core;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.casecreator.AutomatedCaseExportModel;
import com.flywheel.catalog.api.model.casecreator.CaseTypeModel;
import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.api.repository.AutomatedCaseRepository;
import com.flywheel.catalog.api.repository.CaseTypeRepository;
import com.flywheel.catalog.api.service.AutomatedCaseService;
import com.flywheel.catalog.api.service.WorkFlowLabsService;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.MySqlTransactionHandlerImpl;
import org.apache.commons.io.IOUtils;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ContextConfiguration(classes = AutomatedCaseServiceImplTest.Context.class)
public class AutomatedCaseServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    AutomatedCaseService automatedCaseService;

    public static class Context {

        @Bean
        @Qualifier("MySqlTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new MySqlTransactionHandlerImpl();
        }

        @Bean
        public AutomatedCaseRepository repository() {
            AutomatedCaseRepository automatedCaseRepository = Mockito.mock(AutomatedCaseRepository.class);

            AutomatedCaseModel model = getAutomatedCaseModel();
            when(automatedCaseRepository.findById(any())).thenReturn(model);

            AutomatedCaseModel updatedModel = getAutomatedCaseModel();
            when(automatedCaseRepository.update(any())).thenReturn(updatedModel);

            List<AutomatedCaseExportModel> automatedCaseExportModelList = getAutomatedCaseExportModelList();
            when(automatedCaseRepository.exportAutomatedCase(any())).thenReturn(automatedCaseExportModelList);

            return automatedCaseRepository;

        }

        @Bean
        public AsinRepository asinRepository() {
            AsinRepository asinRepository = Mockito.mock(AsinRepository.class);

            AsinModel asinModel = getAsinModel();
            when(asinRepository.findById(any())).thenReturn(asinModel);

            return asinRepository;
        }

        @Bean
        public CaseTypeRepository caseTypeRepository() {
            CaseTypeRepository caseTypeRepository = Mockito.mock(CaseTypeRepository.class);

            CaseTypeModel caseTypeModel = getCaseTypeModel();
            when(caseTypeRepository.findById(any())).thenReturn(caseTypeModel);

            return caseTypeRepository;
        }

        @Bean
        public AutomatedCaseService automatedCaseService() throws ExecutionException, InterruptedException {
            AutomatedCaseServiceImpl automatedCaseService = new AutomatedCaseServiceImpl();
            AutomatedCaseServiceImpl automatedCaseServiceImpl = Mockito.spy(automatedCaseService);

            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/report/import/flywheel.csv").when(automatedCaseServiceImpl).invokingLambda(any(String.class));
            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/report/export/fileToBeUploaded.csv").when(automatedCaseServiceImpl).invokingLambda(any(File.class), any(String.class));
            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/report/import/flywheel.csv").when(automatedCaseServiceImpl).invokingLambda(any(File.class), any(String.class), any(String.class));
            Mockito.doReturn(getAutomatedCaseModel()).when(automatedCaseServiceImpl).superCreate(any(AutomatedCaseModel.class));

            return automatedCaseServiceImpl;
        }

        @Bean
        public WorkFlowLabsService workFlowLabsService() {
            WorkFlowLabsService workFlowLabsService = Mockito.mock(WorkFlowLabsService.class);

            return workFlowLabsService;
        }

        @Bean
        public CacheManager redisCacheManager() {
            CacheManager cacheManager = Mockito.mock(CacheManager.class);

            return cacheManager;
        }

        private AutomatedCaseModel getAutomatedCaseModel() {

            AutomatedCaseModel model = new AutomatedCaseModel();
            model.setId(319L);
            model.setAsin(getAsinModel());
            model.setFrequencyId(611818L);
            model.setActive(true);
            return model;
        }

        private AsinModel getAsinModel() {

            AsinModel model = new AsinModel();
            model.setId(3232L);
            model.setAsin("0030924774");
            model.setAsinTitle("Holt Science & Technology: Interactive Reader Study Guide Grade 6 Life Science");
            model.setActive(true);
            model.setDeleted(false);
            return model;
        }

        private CaseTypeModel getCaseTypeModel() {

            CaseTypeModel model = new CaseTypeModel();
            model.setType("ASIN has an Andon Cord");
            model.setActive(true);
            model.setLanguage("The ASIN(s) below currently have an Andon Cord making them unavailable on site. Could you please let us know why an Andon Cord has been pulled and what we need to do to immediately resolve the issue? We kindly appreciate you expediting this URGENT request. [INSERT ASIN(s)]");
            model.setLocation("Manage My Catalog > Item Availability");
            return model;
        }

        private List<AutomatedCaseExportModel> getAutomatedCaseExportModelList() {

            List<AutomatedCaseExportModel> modelList = new ArrayList<>();
            AutomatedCaseExportModel model = new AutomatedCaseExportModel();
            model.setBusinessUnit("3M");
            model.setClientAccount("3M");
            model.setCaseType("Automatic Submission - Suppressed Buy Box");
            model.setCaseFrequency("Tuesday, Thursday, Sunday");
            model.setLastSubmitted("2020-01-20 05:11:58");
            model.setAsin("B073XR4X72");
            model.setSubjectLine("ASIN Inventory is displaying 'Limited Stock' in BB");
            model.setCaseLanguage("Could you reinstate the buy box for the ASIN(s) listed below? We should own the buy box for this ASIN and currently we do not. Reinstating the buy box for our ASIN(s) will offer a better customer experience. Please see this case to completion and confirm that the changes will be maintained. Thank you for your help!");
            model.setCorrectValue("B00004Z4BB,B00004Z4CP,B084B8PBHG,B0062TNT1K,B01G7C9NES,B00004Z4DI,B01IOQVTQA,B084B8351C,B001EJMS4M");
            model.setValueCurrentlyShowing("B06XRJ2H71,B00125PS5Y,B00004Z4BB,B00004Z4CP,B084B8PBHG,B0062TNT1K,B00004Z4DU,B008WZZ11S,B01G7C9NES,B07Q2GTB4C,B00004Z4DI,B01IOQVTQA,B084B8351C,B001EJMS4M,B000A3DQGW,B01J1RO59E");
            modelList.add(model);
            return modelList;
        }

    }

    @Test
    public void testCreate() throws IOException {

        InputStream inputStream =
                IOUtils.toInputStream("some test data for my input stream", "UTF-8");

        try {
            AutomatedCaseModel model = automatedCaseService.create(inputStream, "test.png", 117100L, 94L, 611817, 2016L);

            Assert.assertNotNull(model);

            verify(automatedCaseService, times(1)).create(any(), any(), any(), any(), any(), any());

            Assert.assertEquals(model.getActive(), (Boolean) true);

            Assert.assertEquals(model.getFrequencyId(), (Long) 611818L);

        } catch (Exception exception) {
            exception.printStackTrace();
        } finally {
            inputStream.close();
        }
    }

    @Test
    public void testDeleteById() {

        Boolean isDeleted = automatedCaseService.deleteById(101L, 2016L);

        Assert.assertNotNull(isDeleted);

        Assert.assertEquals(isDeleted, (Boolean) true);
    }

    @Test
    public void testMarkToggle() {

        AutomatedCaseModel automatedCaseModel = automatedCaseService.markToggle(1L, true, 2016L);

        Assert.assertNotNull(automatedCaseModel);

        Assert.assertEquals(automatedCaseModel.getActive(), (Boolean) true);

        Assert.assertEquals(automatedCaseModel.getFrequencyId(), (Long) 611818L);
    }

    @Test
    public void testChangeFrequency() {

        AutomatedCaseModel automatedCaseModel = automatedCaseService.changeFrequency(1L, 611817, 2016L);

        Assert.assertNotNull(automatedCaseModel);

        Assert.assertEquals(automatedCaseModel.getFrequencyId(), (Long) 611818L);

        Assert.assertEquals(automatedCaseModel.getActive(), (Boolean) true);

    }

    @Test
    public void testExportAutomatedCase() {

        String fileURL = automatedCaseService.exportAutomatedCase(39L);

        Assert.assertNotNull(fileURL);

        verify(automatedCaseService, times(1)).exportAutomatedCase(any());

        Assert.assertTrue(fileURL.contains(".csv"), "file not made");
        Assert.assertTrue(fileURL.contains("flywheel-csv-files"), "file not made");
        Assert.assertTrue(fileURL.contains("https://s3.amazonaws.com"), "file not made");
    }

    @Test
    public void testImportAutomatedCases() throws IOException {

        InputStream inputStream =
                IOUtils.toInputStream("some test data for my input stream", "UTF-8");

        try {
            String fileURL = automatedCaseService.importAutomatedCases(inputStream, 39L, 1089L);

            Assert.assertNotNull(fileURL);

            verify(automatedCaseService, times(1)).importAutomatedCases(any(), any(), any());

            Assert.assertTrue(fileURL.contains(".csv"), "file not made");
            Assert.assertTrue(fileURL.contains("flywheel-csv-files"), "file not made");
            Assert.assertTrue(fileURL.contains("https://s3.amazonaws.com"), "file not made");

        } catch (Exception exception) {
            exception.printStackTrace();
        } finally {
            inputStream.close();
        }
    }
}