package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sov.ManufacturerSovDataModel;
import com.flywheel.commons.datatype.ManufacturerSovFrequencyState;
import com.flywheel.commons.filter.ManufacturerSovReportFilter;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ManufacturerSovDataRepositoryImplTest {
    @InjectMocks
    ManufacturerSovDataRepositoryImpl manufacturerSovDataRepository;

    @Mock
    private ManufacturerSovReportFilter manufacturerSovReportFilter;

    @Mock
    private JdbcTemplate redshiftTemplate;


    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(manufacturerSovDataRepository);
    }

    @Test
    public void getManufacturerSovDataModelsByDaily(){

        manufacturerSovReportFilter = new ManufacturerSovReportFilter();
        List<String> list = new ArrayList<>();
        List<ManufacturerSovDataModel> expectedList = new ArrayList<>();
        list.add("Organic Rank");
        list.add("Organic Rank");
        list.add("Organic Rank");
        manufacturerSovReportFilter.setPlacement(list);
        manufacturerSovReportFilter.setPlatform("Amazon.com");
        manufacturerSovReportFilter.setKeywords(list);
        manufacturerSovReportFilter.setStartDate(LocalDate.now().toString());
        manufacturerSovReportFilter.setEndDate(LocalDate.now().toString());
        manufacturerSovReportFilter.setFrequency(ManufacturerSovFrequencyState.DAILY);

        List<Map<String, Object>> rows= new ArrayList<>();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("Organic", "Rank");
        rows.add(map);
        when(redshiftTemplate.queryForList(Mockito.anyString())).thenReturn(rows);
        rows.forEach(row -> expectedList.add(ManufacturerSovDataModel.build(row)));

        List<ManufacturerSovDataModel> actualResult = new ArrayList<>();
        actualResult = manufacturerSovDataRepository.getManufacturerSovDataModels(manufacturerSovReportFilter);
        Assert.assertNotNull(actualResult);
        Assert.assertEquals(expectedList.size(),actualResult.size());
    }

    @Test
    public void getManufacturerSovDataModelsByWeekly(){

        manufacturerSovReportFilter = new ManufacturerSovReportFilter();
        List<String> list = new ArrayList<>();
        List<ManufacturerSovDataModel> expectedList = new ArrayList<>();
        list.add("Organic Rank");
        list.add("Organic Rank");
        list.add("Organic Rank");
        manufacturerSovReportFilter.setPlacement(list);
        manufacturerSovReportFilter.setPlatform("Amazon.com");
        manufacturerSovReportFilter.setKeywords(list);
        manufacturerSovReportFilter.setStartDate(LocalDate.now().toString());
        manufacturerSovReportFilter.setEndDate(LocalDate.now().toString());
        manufacturerSovReportFilter.setFrequency(ManufacturerSovFrequencyState.WEEKLY);

        List<Map<String, Object>> rows= new ArrayList<>();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("Organic", "Rank");
        rows.add(map);
        when(redshiftTemplate.queryForList(Mockito.anyString())).thenReturn(rows);
        rows.forEach(row -> expectedList.add(ManufacturerSovDataModel.build(row)));

        List<ManufacturerSovDataModel> actualResult = new ArrayList<>();
        actualResult = manufacturerSovDataRepository.getManufacturerSovDataModels(manufacturerSovReportFilter);
        Assert.assertNotNull(actualResult);
        Assert.assertEquals(expectedList.size(),actualResult.size());
    }

    @Test
    public void getManufacturerSovDataModelsByMonthly(){

        manufacturerSovReportFilter = new ManufacturerSovReportFilter();
        List<String> list = new ArrayList<>();
        List<ManufacturerSovDataModel> expectedList = new ArrayList<>();
        list.add("Organic Rank");
        list.add("Organic Rank");
        list.add("Organic Rank");
        manufacturerSovReportFilter.setPlacement(list);
        manufacturerSovReportFilter.setPlatform("Amazon.com");
        manufacturerSovReportFilter.setKeywords(list);
        manufacturerSovReportFilter.setStartDate(LocalDate.now().toString());
        manufacturerSovReportFilter.setEndDate(LocalDate.now().toString());
        manufacturerSovReportFilter.setFrequency(ManufacturerSovFrequencyState.MONTHLY);

        List<Map<String, Object>> rows= new ArrayList<>();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("Organic", "Rank");
        rows.add(map);
        when(redshiftTemplate.queryForList(Mockito.anyString())).thenReturn(rows);
        rows.forEach(row -> expectedList.add(ManufacturerSovDataModel.build(row)));

        List<ManufacturerSovDataModel> actualResult = new ArrayList<>();
        actualResult = manufacturerSovDataRepository.getManufacturerSovDataModels(manufacturerSovReportFilter);
        Assert.assertNotNull(actualResult);
        Assert.assertEquals(expectedList.size(),actualResult.size());
    }
}
