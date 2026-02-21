package com.flywheel.catalog.resource.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SfrDateRangeResourceModel {

    private String aggregationInterval;
    private String dataAsOf;
    private String mostRecentScrapeAsOf;

    public String getAggregationInterval() {
        return aggregationInterval;
    }

    public void setAggregationInterval(String aggregationInterval) {
        this.aggregationInterval = aggregationInterval;
    }

    public String getDataAsOf() {
        return dataAsOf;
    }

    public void setDataAsOf(String dataAsOf) {
        this.dataAsOf = dataAsOf;
    }

    public String getMostRecentScrapeAsOf() {
        return mostRecentScrapeAsOf;
    }

    public void setMostRecentScrapeAsOf(String mostRecentScrapeAsOf) {
        this.mostRecentScrapeAsOf = mostRecentScrapeAsOf;
    }
}
