package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.catalog.api.repository.BusinessUnitRepository;
import com.flywheel.catalog.api.repository.ProfitabilityStatusUpdateRepository;
import com.flywheel.catalog.api.service.ProfitabilityStatusUpdateService;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ContextConfiguration(classes={ProfitabilityStatusUpdateServiceImplTest.TestConfiguration.class})
public class ProfitabilityStatusUpdateServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    ProfitabilityStatusUpdateService profitabilityStatusUpdateService;

    @Autowired
    ProfitabilityStatusUpdateRepository profitabilityStatusUpdateRepository;

    @Autowired
    BusinessUnitRepository businessUnitRepository;

    @Test
    public void getProfitabilityStatusUpdatesTest() throws Exception {

        Long expectedId = 26L;
        ProfitabilityStatusUpdateModel profitabilityStatusUpdateModel = new ProfitabilityStatusUpdateModel();
        profitabilityStatusUpdateModel.setBusinessUnit(new BusinessUnitModel());
        profitabilityStatusUpdateModel.getBusinessUnit().setId(26L);

        when(profitabilityStatusUpdateRepository.getProfitabilityStatusUpdates(any())).thenReturn(profitabilityStatusUpdateModel);

        ProfitabilityStatusUpdateModel actual = profitabilityStatusUpdateService.getProfitabilityStatusUpdates(26L);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());
    }

    @DataProvider
    public Object[][] saveProfitabilityStatusUpdateDataProvider() {

        ProfitabilityStatusUpdateModel profitabilityStatusUpdateModel = new ProfitabilityStatusUpdateModel();
        profitabilityStatusUpdateModel.setBusinessUnit(new BusinessUnitModel());
        profitabilityStatusUpdateModel.getBusinessUnit().setId(26L);
        profitabilityStatusUpdateModel.setNetPpmWeekly("25");
        profitabilityStatusUpdateModel.setContributionProfitWeekly("25");

        return new Object[][] {
                {       profitabilityStatusUpdateModel,
                        26L,
                        42L
                }
        };
    }

    @Test(dataProvider = "saveProfitabilityStatusUpdateDataProvider")
    public void saveProfitabilityStatusUpdateTest(
            final ProfitabilityStatusUpdateModel profitabilityStatusUpdateModel,
            final Long businessUnitId,
            final Long userId) throws Exception {

        Long expectedId = 26L;
        ProfitabilityStatusUpdateModel profitabilityStatusUpdateModel1 = new ProfitabilityStatusUpdateModel();
        profitabilityStatusUpdateModel1.setBusinessUnit(new BusinessUnitModel());
        profitabilityStatusUpdateModel1.getBusinessUnit().setId(26L);

        when(profitabilityStatusUpdateRepository.getProfitabilityStatusUpdates(any())).thenReturn(new ProfitabilityStatusUpdateModel());
        when(profitabilityStatusUpdateRepository.update(any())).thenReturn(profitabilityStatusUpdateModel1);
        ProfitabilityStatusUpdateModel actual = profitabilityStatusUpdateService.saveProfitabilityStatusUpdate(profitabilityStatusUpdateModel, businessUnitId , userId);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());
    }

    @Test(dataProvider = "saveProfitabilityStatusUpdateDataProvider")
    public void saveProfitabilityStatusUpdateNullTest(
            final ProfitabilityStatusUpdateModel profitabilityStatusUpdateModel,
            final Long businessUnitId,
            final Long userId) throws Exception {

        Long expectedId = 26L;
        ProfitabilityStatusUpdateModel profitabilityStatusUpdateModel1 = new ProfitabilityStatusUpdateModel();
        profitabilityStatusUpdateModel1.setBusinessUnit(new BusinessUnitModel());
        profitabilityStatusUpdateModel1.getBusinessUnit().setId(26L);

        when(profitabilityStatusUpdateRepository.getProfitabilityStatusUpdates(any())).thenReturn(null);
        when(businessUnitRepository.findById(anyLong())).thenReturn(profitabilityStatusUpdateModel.getBusinessUnit());
        when(profitabilityStatusUpdateRepository.create(any())).thenReturn(profitabilityStatusUpdateModel1);

        ProfitabilityStatusUpdateModel actual = profitabilityStatusUpdateService.saveProfitabilityStatusUpdate(profitabilityStatusUpdateModel, businessUnitId , userId);
        Assert.assertEquals(expectedId,actual.getBusinessUnit().getId());
    }


    public static class TestConfiguration {

        @Bean
        @Qualifier("MySqlTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new MySqlTransactionHandlerImpl();
        }

        @Bean
        public ProfitabilityStatusUpdateService profitabilityStatusUpdateService() {
            return new ProfitabilityStatusUpdateServiceImpl();
        }

        @MockBean
        private ProfitabilityStatusUpdateRepository profitabilityStatusUpdateRepository;

        @MockBean
        private BusinessUnitRepository businessUnitRepository;

    }
}
