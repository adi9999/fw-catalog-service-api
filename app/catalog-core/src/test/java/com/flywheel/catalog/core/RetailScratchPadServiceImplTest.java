package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.scratchpad.RetailAsinLevelScratchpadModel;
import com.flywheel.catalog.api.model.scratchpad.RetailScratchPadModel;
import com.flywheel.catalog.api.model.scratchpad.RetailScratchpadDataModel;
import com.flywheel.catalog.api.repository.RetailScratchPadRepository;
import com.flywheel.catalog.api.service.RetailScratchPadService;
import com.flywheel.commons.datatype.*;
import com.flywheel.commons.filter.RetailScratchPadFilter;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.RedshiftTransactionHandlerImpl;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;

@ContextConfiguration(classes = RetailScratchPadServiceImplTest.Context.class)
public class RetailScratchPadServiceImplTest  extends AbstractTestNGSpringContextTests {

    @Autowired
    RetailScratchPadService retailScratchPadService;

    public static class Context {

        @Bean
        @Qualifier("RedshiftTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new RedshiftTransactionHandlerImpl();
        }

        @Bean
        public RetailScratchPadService retailScratchPadService() {
            return new RetailScratchPadServiceImpl();
        }

        @Bean
        public RetailScratchPadRepository retailScratchPadRepository(){

            RetailScratchPadRepository retailScratchPadRepository = Mockito.mock(RetailScratchPadRepository.class);

            Mockito.when(retailScratchPadRepository.getScratchPadData(any(RetailScratchPadFilter.class))).thenReturn(getRetailScratchPadModel());
            Mockito.when(retailScratchPadRepository.getScratchPadDataAggBU(any(RetailScratchPadFilter.class),any(String.class))).thenReturn(getRetailScratchPadModel());
            Mockito.when(retailScratchPadRepository.getAsinScratchpadData(any(RetailScratchPadFilter.class))).thenReturn(getRetailAsinLevelScratchPadModel());
            Mockito.when(retailScratchPadRepository.getAsinScratchpadDataAggBU(any(RetailScratchPadFilter.class),any(String.class))).thenReturn(getRetailAsinLevelScratchPadModel());


            return retailScratchPadRepository;
        }

        private List<RetailScratchPadModel> getRetailScratchPadModel(){
            List <RetailScratchPadModel> scratchPadModels = new ArrayList<>();

            RetailScratchPadModel model1 = new RetailScratchPadModel();

            model1.setDownloadDate("2023-02-19");
            model1.setShippedRevenue("119257.2");
            model1.setShippedCogs("103700.14");
            model1.setShippedUnits("12003.0");
            model1.setAverageSellingPrice("9.94");

            scratchPadModels.add(model1);

            return scratchPadModels;
        }

        private List<RetailAsinLevelScratchpadModel> getRetailAsinLevelScratchPadModel(){
            List <RetailAsinLevelScratchpadModel> asinLevelScratchpadModels = new ArrayList<>();

            RetailAsinLevelScratchpadModel model1 = new RetailAsinLevelScratchpadModel();

            model1.setDownloadDate("2023-02-19");
            model1.setShippedRevenue(119257.2);
            model1.setShippedCogs(103700.14);
            model1.setShippedUnits(12003.0);
            model1.setAverageSellingPrice(9.94);

            asinLevelScratchpadModels.add(model1);

            return asinLevelScratchpadModels;
        }

    }

    @DataProvider
    public Object[] testDataProvider() {
        return new Object[]{
                new RetailScratchPadFilter() {{
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setDistributorView("Manufacturing");
                    setClientAccountIds(new ArrayList<Long>(Arrays.asList(-1L)));
                    setStartDate("2020-12-01");
                    setEndDate("2020-12-31");
                    setBusinessUnitId(26l);
                    setInterval(Interval.WEEKLY);
                    setRetailerPlatform("AMAZON RETAIL");
                    setRequiresAsinLevel(false);
                    setRequiresProfitability(false);
                    setAsinIds(new ArrayList<Long>(Arrays.asList(314850L)));
                    setObsoleteAsinTypeId(3820L);
                }}
        };
    }

    @Test(dataProvider = "testDataProvider")
    public void testGetScratchPadData(RetailScratchPadFilter filter) {

        RetailScratchpadDataModel data = retailScratchPadService.getScratchPadData(filter);
        Assert.assertNotNull(data);

    }

    @Test(dataProvider = "testDataProvider")
    public void testGetScratchPadAggBUData(RetailScratchPadFilter filter) {

        RetailScratchpadDataModel data = retailScratchPadService.getScratchPadDataAggBUs(filter,"26,389");
        Assert.assertNotNull(data);

    }

    @Test(dataProvider = "testDataProvider")
    public void testGetAsinLevelScratchpadData(RetailScratchPadFilter filter) {

        List<RetailAsinLevelScratchpadModel> data = retailScratchPadService.getAsinLevelScratchpadData(filter);
        Assert.assertNotNull(data);

    }

    @Test(dataProvider = "testDataProvider")
    public void testGetAsinLevelAggBuScratchpadData(RetailScratchPadFilter filter) {

        List<RetailAsinLevelScratchpadModel> data = retailScratchPadService.getAsinLevelScratchpadDataAggBU(filter,"26,389");
        Assert.assertNotNull(data);

    }
}
