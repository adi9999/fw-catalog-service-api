package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.filter.ReportDataHealthFilter;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ReportPODataHealthRepositoryImplTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Test
    public void getReportDataHealthBusinessUnitLevelTest() throws JsonProcessingException {
        final String EXPECTED_OUTPUT = "SELECT client_account.name client_account_name, buLevelResult.* FROM ( SELECT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",listagg(temp.date_sk,',') within group (order by temp.date_sk DESC) as detailed_log FROM ( SELECT DISTINCT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk, rank() over(partition by businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ORDER BY date_sk DESC) as r_no FROM archive.data_health_check_logs_po GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk ) as temp WHERE r_no <= 40 GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ) buLevelResult JOIN ams.t_client_account client_account ON buLevelResult.clientaccount_bk = client_account.id WHERE client_account.is_active = 'Y' AND businessunit_id = 26 ";
        final String JSON_INPUT =
                "{\"businessUnitId\":26,\"distributorView\":\"Sourcing\",\"interval\":\"DAILY\", \"requiredBusinessUnitLevelDataOnly\" : true}";

        ReportDataHealthFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReportDataHealthFilter.class);

        ReportPODataHealthRepositoryImpl poAndInventoryDataHealthRepository = new ReportPODataHealthRepositoryImpl();
        String query = poAndInventoryDataHealthRepository.generateQueryFromFilter(filter);
        Assert.assertEquals(EXPECTED_OUTPUT, query);

    }

    @Test
    public void getReportDataHealthWithClientTest() throws JsonProcessingException {
        final String EXPECTED_OUTPUT = "SELECT client_account.name client_account_name, limitedResult.* FROM ( SELECT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",listagg(temp.date_sk,',') within group (order by temp.date_sk DESC) as detailed_log FROM ( SELECT DISTINCT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk, rank() over(partition by businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ORDER BY date_sk DESC) as r_no FROM archive.data_health_check_logs_po GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk ) as temp WHERE r_no <= 40 GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ) limitedResult JOIN ams.t_client_account client_account ON limitedResult.clientaccount_bk = client_account.id WHERE client_account.is_active = 'Y' AND \"interval\" = 'DAILY' AND businessunit_id = 26 AND clientaccount_bk IN (100)";
        final String JSON_INPUT =
                "{\"businessUnitId\":26,\"distributorView\":\"Sourcing\",\"interval\":\"DAILY\", \"clientAccountIds\":[\"100\"],\"clientCategory\":\"PREMIUM\"}";

        ReportDataHealthFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReportDataHealthFilter.class);

        ReportPODataHealthRepositoryImpl poAndInventoryDataHealthRepository = new ReportPODataHealthRepositoryImpl();
        String query = poAndInventoryDataHealthRepository.generateQueryFromFilter(filter);
        Assert.assertEquals(EXPECTED_OUTPUT, query);

    }

    @Test
    public void getReportDataHealthTest() throws JsonProcessingException {
        final String EXPECTED_OUTPUT = "SELECT client_account.name client_account_name, limitedResult.* FROM ( SELECT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",listagg(temp.date_sk,',') within group (order by temp.date_sk DESC) as detailed_log FROM ( SELECT DISTINCT data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk, rank() over(partition by businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ORDER BY date_sk DESC) as r_no FROM archive.data_health_check_logs_po GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\",date_sk ) as temp WHERE r_no <= 40 GROUP BY data_source,businessunit_id,clientaccount_bk ,clientaccount_category,check_title,\"interval\" ) limitedResult JOIN ams.t_client_account client_account ON limitedResult.clientaccount_bk = client_account.id WHERE client_account.is_active = 'Y' AND (\"interval\" = 'DAILY' OR \"interval\" = '') AND businessunit_id = 26 ";
        final String JSON_INPUT =
                "{\"businessUnitId\":26,\"distributorView\":\"Sourcing\",\"interval\":\"DAILY\"}";

        ReportDataHealthFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReportDataHealthFilter.class);

        ReportPODataHealthRepositoryImpl poAndInventoryDataHealthRepository = new ReportPODataHealthRepositoryImpl();
        String query = poAndInventoryDataHealthRepository.generateQueryFromFilter(filter);
        Assert.assertEquals(EXPECTED_OUTPUT, query);

    }
    @Test
    public void getReportDataHealthExportTest() throws JsonProcessingException {
        final String EXPECTED_OUTPUT = " SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin\n" +
                " FROM archive.data_health_check_logs_po dh\n" +
                " JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk\n" +
                " WHERE businessunit_id = 26  and \"interval\" = 'WEEKLY'\n" +
                " UNION ALL\n" +
                " SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin\n" +
                " FROM archive.data_health_check_logs_po dh\n" +
                " JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk\n" +
                " WHERE businessunit_id = 26  and \"interval\" = 'MONTHLY'\n" +
                " UNION ALL\n" +
                " SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin\n" +
                " FROM archive.data_health_check_logs_po dh\n" +
                " JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk\n" +
                " WHERE businessunit_id = 26  and \"interval\" = 'DAILY'";

        final String JSON_INPUT =
                "{\"businessUnitId\":26,\"distributorView\":\"Sourcing\",\"interval\":\"DAILY\"}";

        ReportDataHealthFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReportDataHealthFilter.class);

        ReportPODataHealthRepositoryImpl poAndInventoryDataHealthRepository = new ReportPODataHealthRepositoryImpl();
        String query = poAndInventoryDataHealthRepository.generateExportQueryFromFilter(filter);
        Assert.assertEquals(EXPECTED_OUTPUT, query);

    }

    @Test
    public void getReportDataHealthExportWithClientTest() throws JsonProcessingException {
        final String EXPECTED_OUTPUT = " SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin\n" +
                " FROM archive.data_health_check_logs_po dh\n" +
                " JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk\n" +
                " WHERE businessunit_id = 26 AND ca.clientaccount_bk IN (100) and \"interval\" = 'WEEKLY'\n" +
                " UNION ALL\n" +
                " SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin\n" +
                " FROM archive.data_health_check_logs_po dh\n" +
                " JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk\n" +
                " WHERE businessunit_id = 26 AND ca.clientaccount_bk IN (100) and \"interval\" = 'MONTHLY'\n" +
                " UNION ALL\n" +
                " SELECT clientaccountname, data_source + ' ' + clientaccount_category AS data_source, check_title, date_sk, \"interval\", dh.asin\n" +
                " FROM archive.data_health_check_logs_po dh\n" +
                " JOIN vc.dim_clientaccount ca ON ca.clientaccount_bk = dh.clientaccount_bk\n" +
                " WHERE businessunit_id = 26 AND ca.clientaccount_bk IN (100) and \"interval\" = 'DAILY'";

        final String JSON_INPUT =
                "{\"businessUnitId\":26,\"distributorView\":\"Sourcing\",\"interval\":\"DAILY\", \"clientAccountIds\":[\"100\"]}";

        ReportDataHealthFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReportDataHealthFilter.class);

        ReportPODataHealthRepositoryImpl poAndInventoryDataHealthRepository = new ReportPODataHealthRepositoryImpl();
        String query = poAndInventoryDataHealthRepository.generateExportQueryFromFilter(filter);
        Assert.assertEquals(EXPECTED_OUTPUT, query);

    }

}
