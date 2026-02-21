package com.flywheel.catalog.core;


import com.flywheel.catalog.api.model.retailhomepage.RetailHomePageModel;
import com.flywheel.catalog.api.repository.RetailHomePageRepository;
import com.flywheel.catalog.api.service.RetailHomePageService;
import com.flywheel.commons.datatype.*;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.filter.RetailHomePageFilter;
import com.flywheel.commons.filter.TypeValueByNameFilter;
import com.flywheel.commons.filter.TypeValueFilter;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Arrays;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
/**
 * @author abdullah aziz
 */


@ContextConfiguration(classes = RetailHomePageServiceImplTest.Context.class)
public class RetailHomePageServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    RetailHomePageService retailHomePageService;

    public static class Context {

        @MockBean
        private RetailHomePageRepository retailHomePageRepository;

        @Bean
        public RetailHomePageService RetailHomePageService() {
            RetailHomePageServiceImpl retailHomePageService = new RetailHomePageServiceImpl();
            RetailHomePageServiceImpl retailHomePageServiceImpl = Mockito.spy(retailHomePageService);

            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/report/export/flywheel.csv").when(retailHomePageServiceImpl).invokingLambda( any(String.class));

            return retailHomePageServiceImpl;
        }
    }

    @Autowired
    private RetailHomePageRepository repository;

    @DataProvider
    public Object[] testData() {
        return new Object[] {
                new RetailHomePageFilter() {{

                    setAsinIds(Arrays.asList(10L,20L,30L));
                    setAvailabilityGroup("");
                    setBusinessUnitId(39L);
                    setCalculationType(CalculationType.AVERAGE);
                    setClientAccountIds(Arrays.asList(70L,80L,90L));
                    setClientAccountType(ClientAccountType.VENDOR);
                    setClientCategory(ClientAccountCategory.PREMIUM);
                    setCurrencyCode("USD");
                    setDistributorView("Manufacturing");
                    setEndDate("2020-12-26");
                    setExportType(RoundupExportType.DETAIL);
                    setFytdStartDate("2020-12-20");
                    setInterval(Interval.DAILY);
                    setIsLastWeekOrMonth(Boolean.TRUE);
                    setLastYearEndDate("2020-11-20");
                    setLastYearStartDate("2019-11-20");
                    setLfytdStartDate("2019-11-20");
                    setMaxDailyDate("2020-11-31");
                    setMaxMonthlyDate("2020-12-26");
                    setMaxWeeklyDate("2020-12-26");
                    setObsoleteAsinTypeId(3820L);
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("lwCogs");
                    }});
                    setPreviousPeriodEndDate("2020-11-20");
                    setPreviousPeriodStartDate("2019-11-10");
                    setPriorityAsinSegmentId(351L);
                    setReportingMetric(ReportingMetric.SHIPPED_UNITS);
                    setRequiresMtd(Boolean.TRUE);
                    setSegmentationByNameFilters(Arrays.asList(new TypeValueByNameFilter("ST_1", Arrays.asList("SV_1","SV_2","SV_3")), new TypeValueByNameFilter("ST_2", Arrays.asList("SV_7","SV_8","SV_9"))));
                    setSegmentationFilters(Arrays.asList(new TypeValueFilter(487L, Arrays.asList(351L))));
                    setSegmentStatus(SegmentStatus.SEGMENTED);
                    setShowCogs(Boolean.TRUE);
                    setStartDate("2020-12-20");
                }}
        };
    }

    @BeforeClass
    public void setUp() {

        Mockito.when(repository.fetchMaxDate(any())).thenReturn("date");
        PaginationList<RetailHomePageModel>paginationList = new PaginationList<RetailHomePageModel>();
        Mockito.when(repository.getRetailHomePageData(any())).thenReturn(paginationList);

    }
    @Test(dataProvider = "testData")
    public void testExportRetailHomePage(RetailHomePageFilter filter) {

        String fileUrl  = retailHomePageService.exportRetailHomePage(filter);

        Assert.assertNotNull(fileUrl);

        verify(retailHomePageService,times(1)).exportRetailHomePage(any());

        Assert.assertTrue(fileUrl.contains(".csv"),"file not made");
        Assert.assertTrue(fileUrl.contains("/report/export"),"file not made");
        Assert.assertTrue(fileUrl.contains("flywheel-csv-files"),"file not made");
        Assert.assertTrue(fileUrl.contains("https://s3.amazonaws.com"),"file not made");
    }

    @Test(dataProvider = "testData")
    public void testGetHomePageData(RetailHomePageFilter filter) {

        PaginationList<RetailHomePageModel> paginationListOutput  = retailHomePageService.getHomePageData(filter);

        Assert.assertNotNull(paginationListOutput);

        verify(retailHomePageService,times(1)).getHomePageData(any());

        PaginationList<RetailHomePageModel>paginationList = new PaginationList<RetailHomePageModel>();

        Assert.assertEquals(paginationList.getMeta().getPageCount(),paginationListOutput.getMeta().getPageCount(),"Wrong count");
        Assert.assertEquals(paginationList.getMeta().getPageSize(),paginationListOutput.getMeta().getPageSize(),"Wrong size");

    }


    @Test(dataProvider = "testData")
    public void testFetchMaxDate(RetailHomePageFilter filter) {


        String data  = retailHomePageService.fetchMaxDate(filter);

        Assert.assertNotNull(data);
        verify(retailHomePageService,times(1)).fetchMaxDate(any());
        Assert.assertEquals(data,"date","Wrong output");
    }

}
