package com.flywheel.catalog.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AsinForecastingRepositoryImplTest{
    @InjectMocks
    private AsinForecastingRepositoryImpl asinForecastingRepository;

    @Mock
    private NamedParameterJdbcTemplate redshiftTemplate;

    @Test
    public void fetchEmptyStatus(){
        when(redshiftTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(getMapForEmptyStatus());
        String actual = asinForecastingRepository.fetchStatus(1L);
        assertNotNull(actual);
    }

    @Test
    public void fetchStatusWithResults() throws ParseException {
        when(redshiftTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(getMapWithResults());
        String actual = asinForecastingRepository.fetchStatus(1L);
        DateFormat simpleDateFormat = new SimpleDateFormat("E MMM dd HH:mm:ss Z yyyy");
        Date actualDate = simpleDateFormat.parse(actual);
        simpleDateFormat = new SimpleDateFormat();
        String expected = simpleDateFormat.format(System.currentTimeMillis());
        Calendar cal = Calendar.getInstance();
        cal.setTime(actualDate);
        String actualFormattedDate = cal.get(Calendar.DATE) + "/" + (cal.get(Calendar.MONTH) + 1) + "/" +         cal.get(Calendar.YEAR);
        cal.setTime(simpleDateFormat.parse(expected));
        String expectedFormattedDate = cal.get(Calendar.DATE) + "/" + (cal.get(Calendar.MONTH) + 1) + "/" +         cal.get(Calendar.YEAR);

        assertNotNull(actual);
        assertEquals(expectedFormattedDate,actualFormattedDate);
    }

    private List<Map<String,Object>> getMapForEmptyStatus(){
        List<Map<String,Object>> maps = new ArrayList<>();
        Map<String,Object> map = new HashMap<>();
        Date date = new Date();
        map.put("1",date);
        maps.add(map);
        return maps;
    }

    private List<Map<String,Object>> getMapWithResults(){
        List<Map<String,Object>> maps = new ArrayList<>();
        Map<String,Object> map = new HashMap<>();
        Date date = new Date();
        map.put("latest_date",date);
        maps.add(map);
        return maps;
    }
}
