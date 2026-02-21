package com.flywheel.catalog.resource.model.salescorrelationmodel;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Connor McCarthy
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SalesCorrelationModelDetailResourceModel {
    private Map<SalesCorrelationModelMetricsResourceEnum, List<DateDataValueResourceModel>> metrics = new HashMap<>();

    public Map<SalesCorrelationModelMetricsResourceEnum, List<DateDataValueResourceModel>> getMetrics() {
        return metrics;
    }

    public void setMetrics(Map<SalesCorrelationModelMetricsResourceEnum, List<DateDataValueResourceModel>> metrics) {
        this.metrics = metrics;
    }
}
