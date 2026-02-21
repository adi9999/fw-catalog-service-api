package com.flywheel.catalog.api.model.poandinventorytracker;

import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;

/**
 *
 * @author nauzeb.akhtar
 *
 */

public class POMetricModel extends AbstractModel {

    private String metric;

    @NotNull(message = "PO Metric is Required")
    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }
}
