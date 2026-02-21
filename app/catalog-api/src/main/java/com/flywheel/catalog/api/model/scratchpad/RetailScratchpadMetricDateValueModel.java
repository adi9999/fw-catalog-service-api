package com.flywheel.catalog.api.model.scratchpad;

import java.util.List;

/**
 * @author akhawar
 */

public class RetailScratchpadMetricDateValueModel {

    private String metric;
    private List<DateAndValueModel> datesAndValues;

    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }

    public List<DateAndValueModel> getDatesAndValues() {
        return datesAndValues;
    }

    public void setDatesAndValues(List<DateAndValueModel> datesAndValues) {
        this.datesAndValues = datesAndValues;
    }
}
