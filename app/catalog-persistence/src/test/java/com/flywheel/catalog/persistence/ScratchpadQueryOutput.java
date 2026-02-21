package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.dbquery.RetailScratchPadDBQuery;
import com.flywheel.commons.filter.RetailScratchPadFilter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;

/**
 * @author akhawar
 */
public class ScratchpadQueryOutput {
    private static final String JSON_INPUT =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1},\"interval\":\"WEEKLY\",\"requiresAsinLevel\":false,\"isSlicerView\":false,\"isValue\":\"1\",\"metric\":\"SHIPPED_COGS\",\"dateRange\":{\"label\":\"Last 13 Weeks\",\"startDate\":\"2020-04-12T04:00:00.000Z\",\"endDate\":\"2020-07-11T04:00:00.000Z\"},\"startDate\":\"2020-04-12\",\"endDate\":\"2020-07-11\",\"businessUnitId\":16,\"clientCategory\":\"PREMIUM\",\"clientAccountType\":\"VENDOR\",\"segmentationFilters\":[],\"obsoleteAsinTypeId\":3810,\"distributorView\":\"Manufacturing\"}";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static void main(String[] args) throws IOException {
        final RetailScratchPadFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, RetailScratchPadFilter.class);

        final var startDate = getNormalizedStartDate(filter.getStartDate(), filter.getInterval()); //.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        final var endDate = getNormalizedEndDate(filter.getEndDate(), filter.getInterval()); //.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        System.out.println(RetailScratchPadDBQuery.createTempTable(filter));

        if(filter.getRequiresAsinLevel()) {
            System.out.printf((RetailScratchPadDBQuery.ASIN_SP_PREMIUM_WEEKLY_QUERY) + "%n", startDate, endDate,
                    filter.getDistributorView(), startDate, endDate);
        } else {
            System.out.println(RetailScratchPadDBQuery.
                    retailScratchPadQuery(
                            filter.getClientAccountType(),
                            filter.getClientCategory(),
                            filter.getInterval(),
                            filter.getBusinessUnitId(),
                            startDate,
                            endDate,
                            filter.getDistributorView(),
                            filter.getRetailerPlatform(),
                            false
                    ));
        }

    }

    private static LocalDate getNormalizedStartDate(String startDate, Interval interval) {
        LocalDate date = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 1L) :
                interval == Interval.MONTHLY ? date.withDayOfMonth(1) :
                        interval == Interval.DAILY ? date : LocalDate.now();
    }

    private static LocalDate getNormalizedEndDate(String endDate, Interval interval) {
        LocalDate date = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return interval == Interval.WEEKLY ? date.with(WeekFields.SUNDAY_START.dayOfWeek(), 7L) :
                interval == Interval.MONTHLY ? date.withDayOfMonth(date.lengthOfMonth()) :
                        interval == Interval.DAILY ? date : LocalDate.now();
    }
}
