package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.scratchpad.RetailAsinLevelScratchpadModel;
import com.flywheel.catalog.api.model.scratchpad.RetailScratchPadModel;
import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.datatype.ClientAccountType;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.dbquery.RetailScratchPadDBQuery;
import com.flywheel.commons.filter.RetailScratchPadFilter;
import com.flywheel.commons.filter.TypeValueFilter;

import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.junit.Assert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.*;

public class RetailScratchPadRepositoryImplTest {

    @InjectMocks
    private RetailScratchPadRepositoryImpl repository;

    @Mock
    private JdbcTemplate redshiftTemplate;

    @Mock
    private NamedParameterJdbcTemplate redshiftNamedParameterJdbcTemplate;

    @BeforeMethod
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(repository);
    }
    private int expectedSize = 1;

    @Test
    public void testGetScratchPadData() {
        RetailScratchPadFilter filter = new RetailScratchPadFilter();
        filter.setBusinessUnitId(1L);
        filter.setInterval(Interval.DAILY);
        filter.setStartDate("2020-12-24");
        filter.setEndDate("2021-01-06");
        filter.setSegmentationFilters(Arrays.asList(new TypeValueFilter(487L, Arrays.asList(351L))));
        filter.setClientCategory(ClientAccountCategory.BASIC);
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());

        List<RetailScratchPadModel> list = repository.getScratchPadData(filter);
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataBySellerAndIntervalMonthly() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.SELLER, Interval.MONTHLY,null));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataBySellerAndIntervalWeekly() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.SELLER, Interval.WEEKLY,null));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataBySellerAndIntervalDaily() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.SELLER, Interval.DAILY,null));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataBySellerAndInvalidInterval() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.SELLER, Interval.QUARTERLY ,null));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }


    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndIntervalMonthly() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.MONTHLY,ClientAccountCategory.HYBRID));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndIntervalWeekly() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.WEEKLY,ClientAccountCategory.HYBRID));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndIntervalDaily() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.DAILY,ClientAccountCategory.HYBRID));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndInvalidInterval() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.QUARTERLY,ClientAccountCategory.HYBRID));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndCategoryHybridAndIntervalMonthly() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.MONTHLY,ClientAccountCategory.PREMIUM));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }
    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndCategoryHybridAndIntervalWeekly() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.WEEKLY,ClientAccountCategory.PREMIUM));
        Assert.assertNotNull(list);
        Assert.assertEquals( expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndCategoryHybridAndIntervalDaily() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.DAILY,ClientAccountCategory.PREMIUM));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndCategoryHybridAndInvalidInterval() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.QUARTERLY,ClientAccountCategory.PREMIUM));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndCategoryBasicAndIntervalMonthly() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.MONTHLY,ClientAccountCategory.BASIC));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndCategoryBasicAndIntervalWeekly() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.WEEKLY,ClientAccountCategory.BASIC));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndCategoryBasicAndIntervalDaily() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(),  Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.DAILY,ClientAccountCategory.BASIC));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetAsinScratchpadDataByAccountTypeVendorAndCategoryBasicAndInvalidInterval() {
        Mockito.when(redshiftNamedParameterJdbcTemplate.queryForList(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(preparedData());
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadData(getFilter(ClientAccountType.VENDOR, Interval.QUARTERLY,ClientAccountCategory.BASIC));
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    @Test
    public void testGetScratchPadDataAggBU() {
        Mockito.when(redshiftTemplate.queryForList(Mockito.anyString())).thenReturn(preparedData());
        Mockito.when(redshiftNamedParameterJdbcTemplate.update(Mockito.anyString(), Mockito.any(MapSqlParameterSource.class))).thenReturn(1);
        List<RetailScratchPadModel> list = repository.getScratchPadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.DAILY,ClientAccountCategory.BASIC), "39,26");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }

    public RetailScratchPadFilter getFilter(ClientAccountType clientAccountType, Interval interval,ClientAccountCategory clientAccountCategory) {
        RetailScratchPadFilter filter = new RetailScratchPadFilter();
        filter.setBusinessUnitId(1L);
        filter.setRetailerPlatform("AMAZON RETAIL");
        filter.setInterval(interval);
        filter.setStartDate("2020-12-24");
        filter.setEndDate("2021-01-06");
        filter.setSegmentationFilters(Arrays.asList(new TypeValueFilter(487L, Arrays.asList(351L))));
        filter.setClientAccountType(clientAccountType);
        filter.setClientCategory(clientAccountCategory);
        filter.setDistributorView("Sourcing");
        return filter;
    }

    public List<RetailAsinLevelScratchpadModel> getResult() {
        List<RetailAsinLevelScratchpadModel> results = new ArrayList<>();
        RetailAsinLevelScratchpadModel retailAsinLevelScratchpadModel = new RetailAsinLevelScratchpadModel();
        retailAsinLevelScratchpadModel.setAsin("testAsin");
        results.add(retailAsinLevelScratchpadModel);
        return results;
    }

    public List<Map<String, Object>> preparedData() {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("id", 1L);
        map.put("brand", "testBrand");
        map.put("asin", "testasin");
        map.put("keyword", "candy");
        map.put("placement", "SP ATF");
        map.put("brandName", "TIC TAC");
        list.add(map);
        return list;
    }

    @Test
    public void testGetAsinScratchpadAggBU() {
        Mockito.when(redshiftTemplate.query(Mockito.anyString(), (ResultSetExtractor<Object>) Mockito.any())).thenReturn(getResult());
        List<RetailAsinLevelScratchpadModel> list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.SELLER, Interval.MONTHLY,ClientAccountCategory.BASIC), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.SELLER, Interval.WEEKLY,ClientAccountCategory.BASIC), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.SELLER, Interval.DAILY,ClientAccountCategory.BASIC), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.MONTHLY,ClientAccountCategory.PREMIUM), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.WEEKLY,ClientAccountCategory.PREMIUM), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.DAILY,ClientAccountCategory.PREMIUM), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.MONTHLY,ClientAccountCategory.BASIC), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.WEEKLY,ClientAccountCategory.BASIC), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.DAILY,ClientAccountCategory.BASIC), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.MONTHLY,ClientAccountCategory.HYBRID), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.WEEKLY,ClientAccountCategory.HYBRID), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());

        list = repository.getAsinScratchpadDataAggBU(getFilter(ClientAccountType.VENDOR, Interval.DAILY,ClientAccountCategory.HYBRID), "39,191");
        Assert.assertNotNull(list);
        Assert.assertEquals(expectedSize, list.size());
    }
}