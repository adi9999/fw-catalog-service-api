package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.flywheel.catalog.api.model.casecreator.AutomatedCaseDataModel;
import com.flywheel.catalog.api.model.casecreator.AutomatedCaseExportModel;
import com.flywheel.catalog.api.model.casecreator.CaseFrequencyModel;
import com.flywheel.catalog.api.model.casecreator.CaseNotificationTypeModel;
import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.catalog.api.repository.AutomatedCaseRepository;
import com.flywheel.catalog.config.IntegrationTestConfiguration;
import com.flywheel.catalog.persistence.mapper.AutomatedCasePersistenceMapper;
import com.flywheel.catalog.persistence.mapper.AutomatedCasePersistenceMapperImpl;
import com.flywheel.commons.filter.AutomatedCaseFilter;
import com.flywheel.commons.filter.PagingAttributes;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.Assert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.context.testng.AbstractTransactionalTestNGSpringContextTests;
import org.springframework.transaction.annotation.Transactional;
import org.testng.annotations.Ignore;
import org.testng.annotations.Test;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@ContextConfiguration(
        classes = {IntegrationTestConfiguration.class,AutomatedCaseRepositoryImplT.TestConfiguration.class})
@Transactional
public class AutomatedCaseRepositoryImplT extends AbstractTransactionalTestNGSpringContextTests {

    @Resource
    private AutomatedCaseRepository automatedCaseRepository;

    @Autowired
    private AutomatedCasePersistenceMapper mapper;

    @Configuration
    public static class TestConfiguration {
        @Bean
        public String activeProfile(){
            return "DEV";
        }

        @Bean
        public AutomatedCaseRepository automatedCaseRepository() {
            return new AutomatedCaseRepositoryImpl();
        }

        @Bean
        public AutomatedCasePersistenceMapper automatedCasePersistenceMapper() {
            return new AutomatedCasePersistenceMapperImpl();
        }

    }

    @Test
    public void exportAutomatedCaseQuery()throws JsonProcessingException {

        final String expectedQuery = "SELECT DISTINCT TBU.NAME BUSINESS_UNIT, TCA.NAME CLIENT_ACCOUNT, COALESCE(TCT.TYPE , ' ') CASE_TYPE, COALESCE(TCOD.SUBJECT, ' ') SUBJECT_LINE, COALESCE(BL.Code , ' ')  CASE_FREQUENCY, COALESCE(TAC.LAST_SUBMITTED_TIME, ' ') LAST_SUBMITTED_TIME, COALESCE(TA.ASIN, ' ') ASIN, COALESCE(TCT.LANGUAGE, ' ') CASE_LANGUAGE, COALESCE(TCOD.COMPARISON_VALUE, ' ') CORRECT_VALUE, COALESCE(TCOD.OTHER_DETAILS, ' ') VALUE_CURENTLY_SHOWING FROM T_AUTOMATED_CASES TAC INNER JOIN T_ASIN TA ON TAC.ASIN_ID = TA.ID INNER JOIN T_CASE_TYPE TCT ON TAC.CASE_TYPE_ID = TCT.ID INNER JOIN T_BUSINESS_UNIT_CLIENT_ACCOUNT TBUCA ON TBUCA.CLIENT_ACCOUNT_ID = TA.client_account_id LEFT JOIN ( SELECT TD.ASIN_ID, TD.OTHER_DETAILS, TD.COMPARISON_VALUE, TCLD.CASE_TYPE_ID, TCLD.SUBJECT, result.CREATED_ON FROM T_CASE_OTHER_DETAILS TD JOIN (SELECT TCOD.ASIN_ID, TCLD.CASE_TYPE_ID, max(TCOD.CREATED_ON) CREATED_ON FROM T_CASE_OTHER_DETAILS TCOD JOIN T_ASIN T on TCOD.ASIN_ID = T.ID JOIN T_BUSINESS_UNIT_CLIENT_ACCOUNT BUCA on T.client_account_id = BUCA.CLIENT_ACCOUNT_ID JOIN T_CASE_LANGUAGE_DETAIL TCLD on TCLD.ID = TCOD.CASE_LANGUAGE_DETAIL_ID AND TCLD.BUSINESS_UNIT_ID = BUCA.BUSINESS_UNIT_ID WHERE BUCA.BUSINESS_UNIT_ID = 39 and T.is_deleted = 'N' and T.is_active = 'Y' GROUP BY TCOD.ASIN_ID, TCLD.CASE_TYPE_ID ) result ON result.ASIN_ID = TD.ASIN_ID AND result.CREATED_ON = TD.CREATED_ON JOIN T_CASE_LANGUAGE_DETAIL TCLD ON TCLD.ID = TD.CASE_LANGUAGE_DETAIL_ID) TCOD ON TCOD.ASIN_ID = TAC.ASIN_ID AND TCOD.CASE_TYPE_ID = TAC.CASE_TYPE_ID AND TCOD.CREATED_ON > TAC.CREATED_ON INNER JOIN T_BUSINESS_UNIT TBU ON TBUCA.BUSINESS_UNIT_ID = TBU.ID INNER JOIN T_CLIENT_ACCOUNT TCA ON TCA.ID = TBUCA.CLIENT_ACCOUNT_ID INNER JOIN BASE_Lookups BL ON BL.ID = TAC.CADENCE WHERE TBU.ID = 39 AND BL.IsDeleted = 'N' AND TBU.IS_DELETED = 'N' AND TCA.IS_ACTIVE = 'Y' AND TA.is_active = 'Y' AND TA.is_deleted = 'N' AND TAC.IS_DELETED = 'N' ORDER BY TAC.ID;";
        AutomatedCaseRepositoryImpl repository = new AutomatedCaseRepositoryImpl();

        String query = repository.getExportAutomatedCasesQuery(39L);

        Assert.assertEquals(expectedQuery, query);
    }

    @Test
    public void getCaseFrequencyQuery(){
        final String expectedQuery = "SELECT BL.ID, BL.Code FROM BASE_Lookups BL\n" +
                "    JOIN BASE_LookupCategories BLC on BL.LookupCatID = BLC.ID\n" +
                "    WHERE BLC.Code = 'Case Automation Cadence' AND BL.IsDeleted = false AND BLC.IsDeleted = false";

        AutomatedCaseRepositoryImpl repository = new AutomatedCaseRepositoryImpl();

        String query = repository.getCaseFrequencyQuery();

        Assert.assertEquals(expectedQuery, query);
    }

    @Test
    public void getCaseNotificationTypesQuery()
    {
        final String expectedQuery = "SELECT BL.ID, BL.Code FROM BASE_Lookups BL\n" +
                "    JOIN BASE_LookupCategories BLC on BL.LookupCatID = BLC.ID\n" +
                "    WHERE BLC.Code = 'Status Update Type' AND BL.IsDeleted = false AND BLC.IsDeleted = false";

        AutomatedCaseRepositoryImpl repository = new AutomatedCaseRepositoryImpl();

        String query = repository.getCaseNotificationTypesQuery();

        Assert.assertEquals(expectedQuery, query);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    public void getAutomatedCaseModel(){

        AutomatedCaseModel model = automatedCaseRepository.getAutomatedCaseModel(285297L,98L);
        Assert.assertNotNull(model);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    @Transactional
    public void getAutomatedCaseDataModelByBU(){
        AutomatedCaseFilter filter = new AutomatedCaseFilter();

        List<Long> asins = new ArrayList<>();

        filter.setAsinIds(asins);
        filter.setBusinessUnitId(39L);
        PagingAttributes pagingAttrs =new PagingAttributes();
        pagingAttrs.setPage(1);
        pagingAttrs.setPageSize(5);
        pagingAttrs.setOrderAscending(false);
        pagingAttrs.setOrderAttribute("caseType");

        filter.setPagingAttributes(pagingAttrs);

        Pair<Long, List<AutomatedCaseDataModel>> models = automatedCaseRepository.getAutomatedCaseDataModelByBU(filter);
        Assert.assertNotNull(models);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    @Transactional
    public void exportAutomatedCase(){
        List<AutomatedCaseExportModel>  models = automatedCaseRepository.exportAutomatedCase(39L);
        Assert.assertNotNull(models);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    @Transactional
    public void getCaseNotificationTypes(){
        List<CaseNotificationTypeModel>  models = automatedCaseRepository.getCaseNotificationTypes();
        Assert.assertNotNull(models);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    @Transactional
    public void getCaseFrequency(){
        List<CaseFrequencyModel>  models = automatedCaseRepository.getCaseFrequency();
        Assert.assertNotNull(models);
    }
}
