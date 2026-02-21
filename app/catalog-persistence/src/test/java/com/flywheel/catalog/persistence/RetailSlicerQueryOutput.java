package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.filter.RetailSlicerFilter;

import java.io.IOException;

/**
 * @author akhawar
 */
public final class RetailSlicerQueryOutput {

    private static final String JSON_INPUT =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false},\"interval\":\"WEEKLY\",\"requiresAsinLevel\":false,\"isSlicerView\":true,\"isValue\":\"1\",\"metric\":\"LOST_OPPORTUNITY\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-04-26T04:00:00.000Z\",\"endDate\":\"2020-07-25T04:00:00.000Z\"},\"startDate\":\"2020-04-26\",\"endDate\":\"2020-07-25\",\"businessUnitId\":15,\"clientCategory\":\"PREMIUM\",\"clientAccountType\":\"VENDOR\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3809,\"chartType\":\"areaspline\",\"viewById\":-2,\"distributorView\":\"Manufacturing\",\"asinIds\":[\"1417509\"]}";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static void main(String[] args) throws IOException {
        final RetailSlicerFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, RetailSlicerFilter.class);
        System.out.println(getAggregateQuery(filter));
        System.out.println(getAsinAggregateQuery(filter));
    }

    private static String getAggregateQuery(final RetailSlicerFilter filter) {
        final RetailSlicerRepositoryImpl repImpl = new RetailSlicerRepositoryImpl();
        final StringBuilder stringBuilder = new StringBuilder();
        final var nameQueryPair = repImpl.getTempTableNameAndQuery(filter);
        final String TABLE_NAME = nameQueryPair.getLeft();
        final String TEMP_TABLE_QUERY = nameQueryPair.getRight();
        final String query = repImpl.getAggregateQuery(filter, TABLE_NAME).getLeft();
        stringBuilder.append(TEMP_TABLE_QUERY).append(System.getProperty("line.separator")).append(query);
        return stringBuilder.toString();
    }

    private static String getAsinAggregateQuery(final RetailSlicerFilter filter) {
        final RetailSlicerRepositoryImpl repImpl = new RetailSlicerRepositoryImpl();
        final StringBuilder stringBuilder = new StringBuilder();
        final var nameQueryPair = repImpl.getTempTableNameAndQuery(filter);
        final String TABLE_NAME = nameQueryPair.getLeft();
        final String TEMP_TABLE_QUERY = nameQueryPair.getRight();
        final String query = repImpl.getAsinAggregateQuery(filter, TABLE_NAME).getLeft();
        stringBuilder.append(TEMP_TABLE_QUERY).append(System.getProperty("line.separator")).append(query);
        return stringBuilder.toString();
    }
}
