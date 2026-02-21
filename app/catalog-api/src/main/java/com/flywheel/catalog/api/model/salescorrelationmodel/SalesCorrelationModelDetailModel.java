package com.flywheel.catalog.api.model.salescorrelationmodel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SalesCorrelationModelDetailModel {
    private Map<SalesCorrelationModelMetricsEnum, List<DateDataValueModel>> metrics = new HashMap<>();

    public Map<SalesCorrelationModelMetricsEnum, List<DateDataValueModel>> getMetrics() {
        return metrics;
    }

    public void setMetrics(Map<SalesCorrelationModelMetricsEnum, List<DateDataValueModel>> metrics) {
        this.metrics = metrics;
    }
}
