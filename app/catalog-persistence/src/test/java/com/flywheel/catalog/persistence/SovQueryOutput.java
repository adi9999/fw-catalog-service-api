package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.filter.SovReportFilter;

import java.io.IOException;

/**
 * @author akhawar
 */
public class SovQueryOutput {

    private static final String JSON_INPUT =
            "{\"frequency\":\"4\",\"asinSov\":false,\"brandSov\":true,\"dateRange\":{\"label\":\"Last Month\",\"startDate\":\"2021-02-28T19:00:00.000Z\",\"endDate\":\"2021-03-31T18:59:59.999Z\"},\"startDate\":\"2021-03-01\",\"endDate\":\"2021-03-31\",\"platform\":\"amazon.com\",\"businessUnitId\":78,\"countryCode\":\"US\",\"reportType\":\"WEIGHTED\",\"retailer\":\"Amazon\",\"placement\":[\"SP ATF\"],\"keywords\":[\"candy\",\"candy bar\"],\"showMediaMetrics\":false,\"showYoYChange\":false,\"chartType\":\"column\"}";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);


    public static void main(String[] args) throws IOException {
        SovReportFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, SovReportFilter.class);
        String query = getQuery(filter);
        System.out.println(query);
    }

    private static String getQuery(SovReportFilter filter) {
        SovDataRepositoryImpl repository = new SovDataRepositoryImpl();
        if(filter.requiresAsinSov()) {
            filter = (SovReportFilter) filter.normalize();
            return repository.generateAsinSovQueryByFilter(filter).getLeft();
        }
        else if(filter.requiresBrandSov()) {
            if(filter.getReportType().equals(SovReportFilter.ReportType.WEIGHTED)) {
                final var hold = repository.generateWeightedBrandSovSql(filter);
                String query = hold.getLeft();
                for(int i = 0; i < hold.getRight().length; i++) {
                    final var param = hold.getRight()[i];
                    if(param instanceof String) {
                        query = query.replaceFirst("\\?", "'" + param.toString() + "'");
                    } else query = query.replaceFirst("\\?", param.toString());
                }
                return query;
            }
            else {
                filter = (SovReportFilter) filter.normalize();
                return repository.generateBrandSovQueryByFilter(filter).getLeft();
            }
        }
        else return null;
    }
}
