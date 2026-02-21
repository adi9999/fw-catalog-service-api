package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmTotalModel;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.ProfitabilityNetPPMService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.filter.ProfitabilityNetPPMFilter;
import org.apache.commons.lang3.tuple.Pair;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@ContextConfiguration(classes = ProfitabilityNetPPMServiceImplTest.Context.class)
public class ProfitabilityNetPPMServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    ProfitabilityNetPPMService netPPMService;

    @Autowired
    ProfitabilityNetPPMRepository netPPMRepository;

    private static List<ProfitabilityNetPpmModel> testData = Arrays.asList(
            new ProfitabilityNetPpmModel() {{
                setAsin("AAAAAAAAAA");
                setBrand("First Item");
                setProductTitle("First Item");
                setSubcategory("First Item");
                setSegment("First Item");
                setAverageSalePrice(100.0);
                setCost(100.0);
                setPpu(100.0);
                setBase(100.0);
                setFreight(100.0);
                setDa(100.0);
                setNet_ppu(100.0);
                setNet_ppm(100.0);
                setVcAccount("First Item");
                setNetPpuGrossProfit(100.0);
                setShippedUnits(100L);
                setNetPpmAmz(100.0);
            }},
            new ProfitabilityNetPpmModel() {{
                setAsin("BBBBBBBBBB");
                setBrand("Second Item");
                setProductTitle("Second Item");
                setSubcategory("Second Item");
                setSegment("Second Item");
                setAverageSalePrice(200.0);
                setCost(200.0);
                setPpu(200.0);
                setBase(200.0);
                setFreight(200.0);
                setDa(200.0);
                setNet_ppu(200.0);
                setNet_ppm(200.0);
                setVcAccount("Second Item");
                setNetPpuGrossProfit(200.0);
                setShippedUnits(300L);
                setNetPpmAmz(200.0);
            }},
            new ProfitabilityNetPpmModel() {{
                setAsin("CCCCCCCCCC");
                setBrand("Third Item");
                setProductTitle("Third Item");
                setSubcategory("Third Item");
                setSegment("Third Item");
                setAverageSalePrice(300.0);
                setCost(300.0);
                setPpu(300.0);
                setBase(300.0);
                setFreight(300.0);
                setDa(300.0);
                setNet_ppu(300.0);
                setNet_ppm(300.0);
                setVcAccount("Third Item");
                setNetPpuGrossProfit(300.0);
                setShippedUnits(300L);
                setNetPpmAmz(300.0);
            }}
    );
    public static class Context{

        @Bean
        ProfitabilityNetPPMRepository netPPMRepository(){
            ProfitabilityNetPPMRepository netPPMRepository = Mockito.mock(ProfitabilityNetPPMRepository.class);
            var model = getProfitabilityModel();

            when(netPPMRepository.generateAllDataQuery(any(ProfitabilityNetPPMFilter.class))).thenReturn(preparedDataSql());

            when(netPPMRepository.findAll(any())).thenReturn(testData);

            when(netPPMRepository.getTotalRowData(any(ProfitabilityNetPPMFilter.class))).thenReturn(model);

            return netPPMRepository;
        }

        @Bean
        public ProfitabilityNetPPMService netPPMService() {
            ProfitabilityNetPPMServiceImpl netPPMService = new ProfitabilityNetPPMServiceImpl();
            ProfitabilityNetPPMServiceImpl netPPMServiceImpl = Mockito.spy(netPPMService);

            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/netppm/export/flywheel.csv").when(netPPMServiceImpl).invokingExportLambda(any(String.class));

            return netPPMServiceImpl;
        }

        private ProfitabilityNetPpmTotalModel getProfitabilityModel()
        {
            ProfitabilityNetPpmTotalModel model = new ProfitabilityNetPpmTotalModel();
            model.setTotalAverageSalePrice(12.77);
            model.setTotalBase(1.38);
            model.setTotalCost(10.59);
            model.setTotalDa(0.2);
            model.setTotalFreight(0.53);
            model.setTotalNetPpmAmz(26.48);
            model.setTotalNet_ppm(33.59);
            model.setTotalNet_ppu(4.29);
            model.setTotalPpu(2.18);
            model.setTotalPpuGrossProfit(13713529.83);
            model.setTotalShippedUnits(3196627L);

            return model;
        }
    }

    @DataProvider(name = "testDataProviderForGetAllData")
    public Object[][] createFilters() {
        List<String> attributes = Arrays.asList(
                "asin",
                "brand",
                "productTitle",
                "subcategory",
                "segment",
                "averageSalePrice",
                "cost",
                "ppu",
                "base",
                "freight",
                "da",
                "net_ppu",
                "net_ppm",
                "vcAccount",
                "netPpuGrossProfit",
                "shippedUnits",
                "netPpmAmz"
        );

        List<Object> filters = new ArrayList<>();

        for (String attribute : attributes) {
            filters.add(createFilter(attribute, true));
            filters.add(createFilter(attribute, false));
        }

        Object[][] result = new Object[filters.size()][];
        for (int i = 0; i < filters.size(); i++) {
            result[i] = new Object[]{filters.get(i)};
        }

        return result;
    }

    private ProfitabilityNetPPMFilter createFilter(String orderAttribute, boolean orderAscending) {
        return new ProfitabilityNetPPMFilter() {{
            setAsinIds(new ArrayList<>());
            setBusinessUnitId(39L);
            setPagingAttributes(new PagingAttributes() {{
                setPage(1);
                setPageSize(100);
                setOrderAscending(orderAscending);
                setOrderAttribute(orderAttribute);
            }});
        }};
    }

    @Test(dataProvider = "testDataProviderForGetAllData")
    public void TestProfitabilityNetPPMGetAllData(ProfitabilityNetPPMFilter filter) {

        List<ProfitabilityNetPpmModel> profitabilityNetPpmModels = new ArrayList<>();
        when(netPPMRepository.findAll(any())).thenReturn(testData);

        PaginationList<ProfitabilityNetPpmModel> actual = netPPMService.findAll(filter);

        Assert.assertNotNull(actual);

    }

    @Test(dataProvider = "testDataProviderForGetAllData")
    public void TestProfitabilityGetTotalRowData(ProfitabilityNetPPMFilter filter)
    {
        var model = netPPMService.getTotalRowData(filter);
        Assert.assertNotNull(model);
    }

    public static Pair<String, MapSqlParameterSource> preparedDataSql() {
        MapSqlParameterSource parameterSource = new MapSqlParameterSource();
        parameterSource.addValue("profitability", "High");
        parameterSource.addValue("distributorView", "Manufacturing");
        parameterSource.addValue("sellingProgramName", "AMAZON_RETAIL");
        parameterSource.addValue("businessUnitId", 1L);
        return Pair.of("", parameterSource);
    }

}
