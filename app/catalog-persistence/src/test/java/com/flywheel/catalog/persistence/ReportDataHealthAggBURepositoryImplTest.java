package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.commons.context.TransactionContext;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.filter.ReportDataHealthFilter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.List;
import java.util.Map;

import static com.flywheel.commons.datatype.Interval.HOURLY;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class ReportDataHealthAggBURepositoryImplTest {

    @Mock
    private NamedParameterJdbcTemplate redshiftTemplate;

    @InjectMocks
    private ReportDataHealthAggBURepositoryImpl reportDataHealthAggBURepository;


    @Test
    public void testReportDataHealth() throws JsonProcessingException
    {

        ReportDataHealthFilter filter = getReportDataHealthFilter();
        String EXPECTED_QUERY = "SELECT B.name AS client_account_name, A.*, C.name AS business_unit_name FROM archive.data_health_check_logs A JOIN ams.t_client_account B ON A.clientaccount_bk = B.id JOIN ams.t_business_unit C ON A.businessunit_id = C.id WHERE B.is_active = 'Y' AND C.is_deleted = 'N' AND A.businessunit_id IN ( :businessUnitIds ) ";
        String ACTUAL_QUERY = reportDataHealthAggBURepository.generateQueryFromFilter(filter);
        Assertions.assertEquals(ACTUAL_QUERY,EXPECTED_QUERY);

        filter = getReportDataHealthFilter();
        filter.setClientAccountIds(List.of(123L));
        filter.setClientCategory(ClientAccountCategory.PREMIUM);
        filter.setRequiredBusinessUnitLevelDataOnly(false);
        EXPECTED_QUERY = "SELECT B.name AS client_account_name, A.*, C.name AS business_unit_name FROM archive.data_health_check_logs A JOIN ams.t_client_account B ON A.clientaccount_bk = B.id JOIN ams.t_business_unit C ON A.businessunit_id = C.id WHERE B.is_active = 'Y' AND C.is_deleted = 'N' AND \"interval\" = :interval AND distributorview = :distributorview AND A.businessunit_id IN ( :businessUnitIds ) AND clientaccount_bk IN (:clientAccountIds)";
        ACTUAL_QUERY = reportDataHealthAggBURepository.generateQueryFromFilter(filter);
        Assertions.assertEquals(ACTUAL_QUERY,EXPECTED_QUERY);

    }

    private ReportDataHealthFilter getReportDataHealthFilter() throws JsonProcessingException {
        String filterInput = "{\"businessUnitId\":719,\"distributorView\":\"Sourcing\",\"interval\":\"WEEKLY\",\"clientCategory\":\"BASIC\",\"requiredBusinessUnitLevelDataOnly\":true}";
        ObjectMapper objectMapper = new ObjectMapper();
        ReportDataHealthFilter filter = objectMapper.readValue(filterInput, ReportDataHealthFilter.class);
        return filter;
    }

    @Test
    public void testGetAggBUsReportDataHealth() throws JsonProcessingException {

        ReportDataHealthFilter filter = getReportDataHealthFilter();
        Mockito.mockStatic(TransactionContextFilter.class);
        TransactionContext transactionContext = mock(TransactionContext.class);
        Mockito.when(TransactionContextFilter.getUserContext()).thenReturn(transactionContext);
        Mockito.when(transactionContext.getValidatedBusinessUnitsAsString()).thenReturn("123");
        Mockito.when(redshiftTemplate.queryForList(anyString(),any(MapSqlParameterSource.class)))
                .thenReturn(List.of(Map.of("test","test")));
        Mockito.mockStatic(ReportDataHealthModel.class);
        when(ReportDataHealthModel.build(anyMap())).thenReturn(new ReportDataHealthModel());
        List<ReportDataHealthModel> reportDataHealthModels = reportDataHealthAggBURepository.getAggBUsReportDataHealth(filter);
        Assertions.assertEquals(1,reportDataHealthModels.size());

    }
}
