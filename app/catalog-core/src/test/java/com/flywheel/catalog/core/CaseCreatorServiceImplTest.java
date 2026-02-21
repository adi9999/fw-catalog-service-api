package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.casecreator.CaseCreatorModel;
import com.flywheel.catalog.api.model.casecreator.CaseCreatorRequestModel;
import com.flywheel.catalog.api.model.casecreator.CaseGroupModel;
import com.flywheel.catalog.api.model.casecreator.CaseTypeModel;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.CaseCreatorService;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.MySqlTransactionHandlerImpl;
import org.apache.commons.io.IOUtils;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/*
 * @author mabdullahaziz
 */

@ContextConfiguration(classes={CaseCreatorServiceImplTest.Context.class})
public class CaseCreatorServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private CaseCreatorService service;

    @Autowired
    private CaseCreatorServiceImpl serviceImpl;

    @Autowired
    private CaseGroupRepository caseGroupRepository;

    @Autowired
    private CaseTypeRepository caseTypeRepository;

    @Autowired
    private AsinRepository asinRepository;

    @Autowired
    private CaseLanguageDetailRepository caseLanguageDetailRepository;

    @Autowired
    private CaseLanguageDetailAsinRepository caseLanguageDetailAsinRepository;

    @Autowired
    private CaseTypeInputFieldRepository caseTypeInputFieldRepository;

    @Autowired
    private CaseTypeInputFieldValueRepository caseTypeInputFieldValueRepository;

    static class Context {

        @Bean
        @Qualifier("MySqlTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new MySqlTransactionHandlerImpl();
        }

        @Bean
        public CaseCreatorService sovDataService() {
            CaseCreatorServiceImpl service = new CaseCreatorServiceImpl();
            CaseCreatorServiceImpl serviceImpl = Mockito.spy(service);

            Charset charset = Charset.forName("ISO-8859-1");

            ByteBuffer text = charset.encode("https://s3.amazonaws.com/flywheel-csv-files/casecreator/export/flywheel.csv");

            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/casecreator/export/flywheel.csv").when(serviceImpl).uploadFile(any(File.class), any(String.class), any(String.class));
            Mockito.doNothing().when(serviceImpl).importCase(any(CaseCreatorRequestModel.class), any(Long.class), any(String.class));
            Mockito.doReturn(text).when(serviceImpl).invokingLambda(any(String.class));
            return serviceImpl;
        }

        @MockBean
        public CaseGroupRepository caseGroupRepository;

        @MockBean
        public CaseTypeRepository caseTypeRepository;

        @MockBean
        public AsinRepository asinRepository;

        @MockBean
        public CaseLanguageDetailRepository caseLanguageDetailRepository;

        @MockBean
        public CaseLanguageDetailAsinRepository caseLanguageDetailAsinRepository;

        @MockBean
        public  CaseTypeInputFieldRepository caseTypeInputFieldRepository;

        @MockBean
        public CaseTypeInputFieldValueRepository caseTypeInputFieldValueRepository;
    }

    List<CaseGroupModel> getCaseGroups(){
        List<CaseGroupModel> models = new ArrayList<>();

        CaseGroupModel model = new CaseGroupModel();
        model.setGroup("Availability");
        model.setId(1L);
        CaseTypeModel typeModel = new CaseTypeModel();
        typeModel.setType("ASIN has Lost the Buy Box (LBB)");
        typeModel.setId(2L);
        typeModel.setCaseTypeInputFields(new ArrayList<>());
        List<CaseTypeModel> typesList = new ArrayList<>();
        typesList.add(typeModel);
        model.setCaseTypes(typesList);
        models.add(model);
        return models;
    }

    @BeforeClass
    public void setUp() {
        Mockito.when(caseGroupRepository.findAll()).thenReturn(getCaseGroups());


    }

    @Test()
    public void getAllCaseCreatorData() {
        List<CaseCreatorModel> rows  = service.getAllCaseCreatorData();
        Assert.assertNotNull(rows);


        verify(caseGroupRepository,times(1)).findAll();

        Assert.assertEquals(rows.get(0).getCaseGroup(),"Availability","Incorrect Case");

    }

    @Deprecated
    @Test
    public void createAutomatedCasesExport(){
        String url  = service.createAutomatedCasesExport(39L);
        Assert.assertNotNull(url);
        Assert.assertEquals(url,"https://s3.amazonaws.com/flywheel-csv-files/casecreator/export/flywheel.csv","Incorrect URL");

    }

    @Deprecated
    @Test
    public void saveCaseCreatorData(){
        InputStream inputStream =
                null;
        inputStream = IOUtils.toInputStream("some test data for my input stream", "UTF-8");

        service.saveCaseCreatorData(inputStream , "Hello", new CaseCreatorRequestModel(),0L);

    }
}
