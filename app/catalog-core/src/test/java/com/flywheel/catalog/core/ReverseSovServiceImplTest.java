package com.flywheel.catalog.core;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.sov.*;
import com.flywheel.catalog.api.repository.ReverseSovRepository;
import com.flywheel.catalog.api.service.ReverseSovService;
import com.flywheel.commons.aws.S3Proxy;
import com.flywheel.commons.datatype.*;
import com.flywheel.commons.filter.ReverseSovReportFilter;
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

import java.io.File;
import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;

@ContextConfiguration(classes = {ReverseSovServiceImplTest.Context.class})
public class ReverseSovServiceImplTest extends AbstractTestNGSpringContextTests {

    private static final String JSON_INPUT = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":true,\"orderAttribute\":\"avgSearchFrequencyRank\"},\"interval\":\"WEEKLY\",\"lowerLimit\":0,\"midLimit\":25,\"midUpperLimit\":75,\"upperLimit\":100,\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2021-08-14T19:00:00.000Z\",\"endDate\":\"2021-11-13T18:59:59.999Z\"},\"startDate\":\"2021-08-15\",\"endDate\":\"2021-11-13\",\"businessUnitId\":39,\"keywords\":[],\"frequency\":\"WEEKLY\",\"placements\":[\"SP ATF\"],\"BrandsWithinBU\":true,\"brands\":[\"KRAVE\",\"5th Avenue\"]}";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Autowired
    private ReverseSovService reverseSovService;

    @Autowired
    private ReverseSovRepository reverseSovRepository;

    @DataProvider(name = "dataProviderForReverseSovDataModel")
    public Object[][] dataProviderForReverseSovDataModel() {
        Map<String, Object> row1 = new HashMap<>();
        row1.put("keyword", "testKeyword1");
        row1.put("placement", "testPlacement1");
        row1.put("hour", 1);
        row1.put("sum_share", new BigDecimal("1.23"));
        row1.put("date", new java.sql.Date(new Date().getTime()));
        row1.put("search_frequency_rank", 1L);
        row1.put("category_rank", 1);
        row1.put("brand_rank", 1);

        Map<String, Object> row2 = new HashMap<>();
        row2.put("keyword", "testKeyword2");
        row2.put("placement", "testPlacement2");
        row2.put("hour", 2);
        row2.put("sum_share", new BigDecimal("2.34"));
        row2.put("date", new java.sql.Date(new Date().getTime()));
        row2.put("search_frequency_rank", 2L);
        row2.put("category_rank", 2);
        row2.put("brand_rank", 2);

        return new Object[][]{{row1}, {row2}};
    }


    static class Context {
        @MockBean
        public ReverseSovRepository reverseSovRepository;

        @MockBean
        public ReverseSovReportFilter reverseSovReportFilter;

        @MockBean
        S3Proxy s3Proxy;

        @Bean
        public ReverseSovService reveseSovService() {
            ReverseSovServiceImpl reverseSovService = new ReverseSovServiceImpl();
            ReverseSovServiceImpl reverseSovServiceImpl = Mockito.spy(reverseSovService);

            ReverseSovModel dataModel = new ReverseSovModel();
            dataModel.setKeywords(getReverseSovKeywordGroupingModel());
            List<String> dateTime = new ArrayList<>();
            dataModel.setDateTime(dateTime);
            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/reverse_sov_report/export/2021/3/3/REVERSE_SOV_20210303_1614770116581.csv").when(reverseSovServiceImpl).uploadToS3Bucket(any(File.class), anyString(), anyString(), anyString(), anyString());

            return reverseSovServiceImpl;
        }
    }

    @BeforeClass
    public void setUp() {
        Mockito.when(reverseSovRepository.getReverseSovDataByFilter(any(ReverseSovReportFilter.class))).thenReturn(getReverseSovDataModel());
    }

    private List<ReverseSovDataModel> getReverseSovDataModel() {
        List<ReverseSovDataModel> reverseSovDataModels = new ArrayList<>();
        Map<String, Object> row = new HashMap<>();
        row.put("keyword", "candy");
        row.put("placement", "organic");
        row.put("hour", 1);
        //row.put("startDate", new Date());
        ReverseSovDataModel model = new ReverseSovDataModel(row);
        reverseSovDataModels.add(model);

        return reverseSovDataModels;
    }

    private static List<ReverseSovKeywordGroupingModel> getReverseSovKeywordGroupingModel() {
        List<ReverseSovKeywordGroupingModel> reverseSovKeywordGroupingModels = new ArrayList<>();

        ReverseSovKeywordGroupingModel model = new ReverseSovKeywordGroupingModel();
        model.setKeyword("candy");
        model.setAvgSearchFrequencyRank(2L);
        model.setPlacements(getReverseSovPlacementGroupingModel());

        reverseSovKeywordGroupingModels.add(model);
        return reverseSovKeywordGroupingModels;
    }

    private static List<ReverseSovPlacementGroupingModel> getReverseSovPlacementGroupingModel() {
        List<ReverseSovPlacementGroupingModel> reverseSovPlacementGroupingModelList = new ArrayList<>();
        ReverseSovPlacementGroupingModel model = new ReverseSovPlacementGroupingModel();
        model.setPlacement("Organic");
        SortedMap<String, String> datesAndShares = new TreeMap<>();
        model.setDatesAndShares(datesAndShares);
        reverseSovPlacementGroupingModelList.add(model);
        return reverseSovPlacementGroupingModelList;
    }

    @Test(dataProvider = "dataProviderForReverseSovDataModel")
    public void getReverseSovDataByFilter(Map<String, Object> row) throws JsonProcessingException {

        final ReverseSovReportFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReverseSovReportFilter.class);

        ReverseSovDataModel dataModel = new ReverseSovDataModel(row);
        List<ReverseSovDataModel> expectedDataModels = Arrays.asList(dataModel);

        testGetReverseSovDataByFilter(filter, expectedDataModels);

        filter.setPagingAttributes(filter.getPagingAttributes().setOrderAttribute("keyword"));
        testGetReverseSovDataByFilter(filter, expectedDataModels);

        filter.setPagingAttributes(filter.getPagingAttributes().setOrderAttribute("keyword"));
        filter.setPagingAttributes(filter.getPagingAttributes().setOrderAscending(Boolean.FALSE));
        testGetReverseSovDataByFilter(filter, expectedDataModels);

        filter.setPagingAttributes(filter.getPagingAttributes().setOrderAttribute("candy"));
        filter.setPagingAttributes(filter.getPagingAttributes().setOrderAscending(Boolean.TRUE));
        testGetReverseSovDataByFilter(filter, expectedDataModels);

        filter.setPagingAttributes(filter.getPagingAttributes().setOrderAscending(Boolean.FALSE));
        testGetReverseSovDataByFilter(filter, expectedDataModels);

        filter.setFrequency(Interval.HOURLY);
        testGetReverseSovDataByFilter(filter, expectedDataModels);
    }

    private void testGetReverseSovDataByFilter(ReverseSovReportFilter filter, List<ReverseSovDataModel> expectedDataModels) {
        Mockito.when(reverseSovRepository.getReverseSovDataByFilter(filter)).thenReturn(expectedDataModels);

        ReverseSovModel actualModel = reverseSovService.getReverseSovDataByFilter(filter);

        Assert.assertNotNull(actualModel);
    }

    @Test(dataProvider = "dataProviderForReverseSovDataModel")
    public void getReverseSovDataFileUrl(Map<String, Object> row) throws JsonProcessingException {
        final ReverseSovReportFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReverseSovReportFilter.class);

        ReverseSovDataModel dataModel = new ReverseSovDataModel(row);
        List<ReverseSovDataModel> expectedDataModels = Arrays.asList(dataModel);

        Mockito.when(reverseSovRepository.getReverseSovDataByFilter(filter)).thenReturn(expectedDataModels);

        String url = reverseSovService.getReverseSovDataFileUrl(filter);

        Assert.assertNotNull(url);
        Assert.assertEquals(url, "https://s3.amazonaws.com/flywheel-csv-files/reverse_sov_report/export/2021/3/3/REVERSE_SOV_20210303_1614770116581.csv");
    }
}
