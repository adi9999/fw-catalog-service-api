package com.flywheel.catalog.api.model.sov;

import java.util.Map;

/**
 * @author akhawar
 */
public class SfrDateRangeModel {

    private final String aggregationInterval;
    private final String dataAsOf;
    private final String mostRecentScrapeAsOf;

    public static SfrDateRangeModel fromMap(final Map<String, Object> row) {

        final String aggregationInterval = (String) row.getOrDefault("aggregation_interval", null);
        final String dataAsOf = (String) row.getOrDefault("start_date", null);
        final String mostRecentScrapeAsOf = (String) row.getOrDefault("data_pull_week", null);

        return new SfrDateRangeModel(
                aggregationInterval,
                dataAsOf,
                mostRecentScrapeAsOf
        );
    }

    public SfrDateRangeModel(final String aggregationInterval,
                             final String dataAsOf,
                             final String mostRecentScrapeAsOf) {
        this.aggregationInterval = aggregationInterval;
        this.dataAsOf = dataAsOf;
        this.mostRecentScrapeAsOf = mostRecentScrapeAsOf;
    }

    public String getAggregationInterval() {
        return aggregationInterval;
    }

    public String getDataAsOf() {
        return dataAsOf;
    }

    public String getMostRecentScrapeAsOf() {
        return mostRecentScrapeAsOf;
    }
}
