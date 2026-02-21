package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.dbquery.CatalogDBQuery;
import com.flywheel.commons.filter.ChangeReportFilter;

import java.io.IOException;

/**
 * @author akhawar
 */
public class AsinDetailQueryOutput {

    private static final String JSON_INPUT =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"changeDate,asin\"},\"isStatusChanged\":true,\"dateRange\":{\"label\":\"Last 30 Days\",\"startDate\":\"2020-06-29T23:29:09.061Z\",\"endDate\":\"2020-07-28T23:29:09.061Z\"},\"startDate\":\"2020-06-29\",\"endDate\":\"2020-07-28\",\"hasColumnsChanged\":false,\"businessUnitId\":16,\"clientCategory\":\"PREMIUM\",\"isOnlyBusinessUnit\":false,\"interval\":\"DAILY\",\"distributorView\":\"Manufacturing\",\"asinDetailId\":1395428,\"priorityChanges\":true,\"changeTypeId\":\"\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":-1,\"asinIds\":[\"1395428\"]}";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);


    public static void main(String[] args) throws IOException {
        final ChangeReportFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ChangeReportFilter.class);
        System.out.println(CatalogDBQuery.createASINTempTable(filter));

        System.out.printf((CatalogDBQuery.ASIN_CHART_PREMIUM_WEEKLY_QUERY) + "%n", filter.getBusinessUnitId(),
                filter.getStartDate(), filter.getEndDate(), filter.getDistributorView(),
                filter.getStartDate().replace("-", ""), filter.getEndDate().replace("-", ""));
    }
}
