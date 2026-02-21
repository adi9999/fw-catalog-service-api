package com.flywheel.catalog.resource.model.scratchpad;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RetailScratchpadMetricDateValueResourceModel {

    private String metric;
    private List<DateAndValueResourceModel> datesAndValues;

    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }

    public List<DateAndValueResourceModel> getDatesAndValues() {
        return datesAndValues;
    }

    public void setDatesAndValues(List<DateAndValueResourceModel> datesAndValues) {
        this.datesAndValues = datesAndValues;
    }
}