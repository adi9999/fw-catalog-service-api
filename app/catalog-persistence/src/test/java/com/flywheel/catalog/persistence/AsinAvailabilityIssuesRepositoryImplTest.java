package com.flywheel.catalog.persistence;

import com.flywheel.commons.dbquery.CatalogDBQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.filter.PagingAttributes;
import org.junit.Assert;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class AsinAvailabilityIssuesRepositoryImplTest {

    @InjectMocks
    private AsinAvailabilityIssuesRepositoryImpl repository;

    @Mock
    private CatalogDBQuery catalogDBQuery;

    @Mock
    private NamedParameterJdbcTemplate redshiftTemplate;

    @Mock
    ChangeReportFilter filter;

    @Test
    public void testInstantiation() {
        Assert.assertNotNull(repository);
    }

    @Test
    public void testGetAsinAvaiabilityIssues() throws JsonProcessingException {

        ChangeReportFilter changeReportFilter = new ChangeReportFilter();
        PagingAttributes pagingAttributes = new PagingAttributes();
        pagingAttributes.setPage(1);
        pagingAttributes.setPageSize(100);
        pagingAttributes.setOrderAttribute("agencySegment");
        pagingAttributes.setOrderAscending(true);
        changeReportFilter.setPagingAttributes(pagingAttributes);
        changeReportFilter.setShowMe("testShowMe");

        List<Map<String, Object>> mockResult = new ArrayList<>();


        when(redshiftTemplate.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(mockResult);
        PaginationList<AsinAvailabilityPriceModel> list = repository.getAsinAvaiabilityIssues(changeReportFilter);
        Assert.assertNotNull(list);
        Assert.assertEquals(1L,list.getMeta().getCurrentPage().intValue());
        Assert.assertEquals(100L,list.getMeta().getPageSize().intValue());
    }
}