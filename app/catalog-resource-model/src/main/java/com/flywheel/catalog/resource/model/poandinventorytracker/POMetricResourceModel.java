package com.flywheel.catalog.resource.model.poandinventorytracker;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 *
 * @author nauzeb.akhtar
 *
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class POMetricResourceModel {

    private String metric;

    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }
}
