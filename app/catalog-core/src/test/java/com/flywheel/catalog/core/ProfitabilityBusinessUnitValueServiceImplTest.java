package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.catalog.api.repository.BusinessUnitRepository;
import com.flywheel.catalog.api.repository.ProfitabilityBusinessUnitValueRepository;
import com.flywheel.catalog.api.service.ProfitabilityBusinessUnitValueService;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.MySqlTransactionHandlerImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@ContextConfiguration(classes={ProfitabilityBusinessUnitValueServiceImplTest.TestConfiguration.class})
public class ProfitabilityBusinessUnitValueServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    ProfitabilityBusinessUnitValueService profitabilityBusinessUnitValueService;


    @Autowired
    ProfitabilityBusinessUnitValueRepository repository;

    @Autowired
    BusinessUnitRepository businessUnitRepository;


    @DataProvider
    public Object[][] updateNonNullDataProvider() {

        ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel = new ProfitabilityBusinessUnitValueModel();
        profitabilityBusinessUnitValueModel.setBusinessUnit(new BusinessUnitModel());
        profitabilityBusinessUnitValueModel.getBusinessUnit().setId(26L);
        profitabilityBusinessUnitValueModel.setNetPpmEstimateShipping(1.0);
        profitabilityBusinessUnitValueModel.setNetPpmBasePercentage(1.0);
        profitabilityBusinessUnitValueModel.setNetPpmDAPercentage(1.0);
        profitabilityBusinessUnitValueModel.setNetPpmFreightPercentage(1.0);
        profitabilityBusinessUnitValueModel.setContributionProfitBasePercentage(1.0);
        profitabilityBusinessUnitValueModel.setContributionProfitDAPercentage(1.0);
        profitabilityBusinessUnitValueModel.setContributionProfitEstimateShipping(1.0);
        profitabilityBusinessUnitValueModel.setContributionProfitFreightPercentage(1.0);


        return new Object[][] {
                {       profitabilityBusinessUnitValueModel,
                        26L,
                        42L
                }
        };
    }

    @DataProvider
    public Object[][] updateNullDataProvider() {

        ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel = new ProfitabilityBusinessUnitValueModel();
        profitabilityBusinessUnitValueModel.setBusinessUnit(new BusinessUnitModel());
        profitabilityBusinessUnitValueModel.getBusinessUnit().setId(26L);
        profitabilityBusinessUnitValueModel.setNetPpmEstimateShipping(null);
        profitabilityBusinessUnitValueModel.setNetPpmBasePercentage(null);
        profitabilityBusinessUnitValueModel.setNetPpmDAPercentage(null);
        profitabilityBusinessUnitValueModel.setNetPpmFreightPercentage(null);
        profitabilityBusinessUnitValueModel.setContributionProfitBasePercentage(null);
        profitabilityBusinessUnitValueModel.setContributionProfitDAPercentage(null);
        profitabilityBusinessUnitValueModel.setContributionProfitEstimateShipping(null);
        profitabilityBusinessUnitValueModel.setContributionProfitFreightPercentage(null);


        return new Object[][] {
                {       profitabilityBusinessUnitValueModel,
                        26L,
                        42L
                }
        };
    }

    public ProfitabilityBusinessUnitValueModel getProfitabilityBusinessValueModel(){
        ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel = new ProfitabilityBusinessUnitValueModel();
        profitabilityBusinessUnitValueModel.setBusinessUnit(new BusinessUnitModel());
        profitabilityBusinessUnitValueModel.getBusinessUnit().setId(26L);
        profitabilityBusinessUnitValueModel.setNetPpmEstimateShipping(1.0);
        profitabilityBusinessUnitValueModel.setNetPpmBasePercentage(1.0);
        profitabilityBusinessUnitValueModel.setNetPpmDAPercentage(1.0);
        profitabilityBusinessUnitValueModel.setNetPpmFreightPercentage(1.0);
        profitabilityBusinessUnitValueModel.setContributionProfitBasePercentage(1.0);
        profitabilityBusinessUnitValueModel.setContributionProfitDAPercentage(1.0);
        profitabilityBusinessUnitValueModel.setContributionProfitEstimateShipping(1.0);
        profitabilityBusinessUnitValueModel.setContributionProfitFreightPercentage(1.0);

        return profitabilityBusinessUnitValueModel;
    }

    @Test(dataProvider = "updateNonNullDataProvider")
    public void updateBusinessUnitValueNonNullTest(
            final ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel,
            final Long businessUnitId,
            final Long userId) throws Exception {

        Long expectedId = 26L;

       profitabilityBusinessUnitValueService.getRepository(); // just to add test case coverage
       when(repository.getBusinessUnitValues(any())).thenReturn(new ProfitabilityBusinessUnitValueModel());
       when(repository.update(any())).thenReturn(getProfitabilityBusinessValueModel());
        ProfitabilityBusinessUnitValueModel actual = profitabilityBusinessUnitValueService.updateBusinessUnitValue(profitabilityBusinessUnitValueModel, businessUnitId , userId);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());
    }

    @Test(dataProvider = "updateNullDataProvider")
    public void updateBusinessUnitValueNullTest(
            final ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel,
            final Long businessUnitId,
            final Long userId) throws Exception {

        Long expectedId = 26L;

        when(repository.getBusinessUnitValues(any())).thenReturn(new ProfitabilityBusinessUnitValueModel());
        when(repository.update(any())).thenReturn(getProfitabilityBusinessValueModel());
        ProfitabilityBusinessUnitValueModel actual = profitabilityBusinessUnitValueService.updateBusinessUnitValue(profitabilityBusinessUnitValueModel, businessUnitId , userId);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());
    }


    @Test(dataProvider = "updateNonNullDataProvider")
    public void createNonNullBusinessUnitValueTest(
            final ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel,
            final Long businessUnitId,
            final Long userId) throws Exception {

        Long expectedId = 26L;
        ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel1 = new ProfitabilityBusinessUnitValueModel();
        profitabilityBusinessUnitValueModel1.setBusinessUnit(new BusinessUnitModel());
        profitabilityBusinessUnitValueModel1.getBusinessUnit().setId(26L);

        when(repository.getBusinessUnitValues(any())).thenReturn(null);
        when(repository.create(any())).thenReturn(profitabilityBusinessUnitValueModel1);

        ProfitabilityBusinessUnitValueModel actual = profitabilityBusinessUnitValueService.updateBusinessUnitValue(profitabilityBusinessUnitValueModel, businessUnitId , userId);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());
    }


    @Test(dataProvider = "updateNullDataProvider")
    public void createNullBusinessUnitValueTest(
            final ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel,
            final Long businessUnitId,
            final Long userId) throws Exception {

        Long expectedId = 26L;
        ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel1 = new ProfitabilityBusinessUnitValueModel();
        profitabilityBusinessUnitValueModel1.setBusinessUnit(new BusinessUnitModel());
        profitabilityBusinessUnitValueModel1.getBusinessUnit().setId(26L);

        when(repository.getBusinessUnitValues(any())).thenReturn(null);
        when(repository.create(any())).thenReturn(profitabilityBusinessUnitValueModel1);

        ProfitabilityBusinessUnitValueModel actual = profitabilityBusinessUnitValueService.updateBusinessUnitValue(profitabilityBusinessUnitValueModel, businessUnitId , userId);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());
    }

    @Test
    public void testGetBusinessUnitValues()
    {
        ProfitabilityBusinessUnitValueModel profitabilityBusinessUnitValueModel = new ProfitabilityBusinessUnitValueModel();
        profitabilityBusinessUnitValueModel.setBusinessUnit(new BusinessUnitModel());
        profitabilityBusinessUnitValueModel.getBusinessUnit().setId(26L);
        profitabilityBusinessUnitValueModel.setNetPpmEstimateShipping(1.0);
        profitabilityBusinessUnitValueModel.setNetPpmBasePercentage(2.0);
        profitabilityBusinessUnitValueModel.setNetPpmDAPercentage(3.0);
        profitabilityBusinessUnitValueModel.setNetPpmFreightPercentage(4.0);
        profitabilityBusinessUnitValueModel.setContributionProfitBasePercentage(5.0);
        profitabilityBusinessUnitValueModel.setContributionProfitDAPercentage(6.0);
        profitabilityBusinessUnitValueModel.setContributionProfitEstimateShipping(7.0);
        profitabilityBusinessUnitValueModel.setContributionProfitFreightPercentage(8.0);

        when(repository.getBusinessUnitValues(any())).thenReturn(profitabilityBusinessUnitValueModel);

        var returnedModel = profitabilityBusinessUnitValueService.getBusinessUnitValues(26L);
        Assert.assertEquals(returnedModel,profitabilityBusinessUnitValueModel);
    }

    public static class TestConfiguration {

        @Bean
        @Qualifier("MySqlTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new MySqlTransactionHandlerImpl();
        }

        @Bean
        public ProfitabilityBusinessUnitValueService profitabilityBusinessUnitValueService() {
            return new ProfitabilityBusinessUnitValueServiceImpl();
        }

        @MockBean
        private ProfitabilityBusinessUnitValueRepository repository;

        @MockBean
        private BusinessUnitRepository businessUnitRepository;
        
    }
}
