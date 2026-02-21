package com.flywheel.catalog.resource;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.dbquery.ReverseSovDBQuery;
import com.flywheel.commons.filter.ReverseSovReportFilter;

import java.io.IOException;

/**
 * @author akhawar
 */
public class ReverseSovQueryOutput {

    private static final String JSON_INPUT =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":true,\"orderAttribute\":\"avgSearchFrequencyRank\"},\"dateRange\":{\"label\":\"Last 7 Days\",\"startDate\":\"2020-02-06T00:28:17.164Z\",\"endDate\":\"2020-02-12T00:28:17.165Z\"},\"businessUnitId\":198,\"placements\":[\"SP ATF\"],\"frequency\":\"MONTHLY\",\"brands\":[\"OLD BAY\",\"STUBB'S\"],\"startDate\":\"2020-02-05\",\"endDate\":\"2020-02-11\"}";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static void main(String[] args) throws JsonParseException, JsonMappingException, IOException {

        ReverseSovReportFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, ReverseSovReportFilter.class);

        String query = ReverseSovDBQuery.generateReverseSovQuery(filter);

        System.out.println(query);
    }
}
