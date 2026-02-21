package com.flywheel.catalog.resource.model.scratchpad;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RetailScratchpadDataResourceModel {

    private RetailScratchPadResourceModel chartData;
    private List<RetailScratchpadMetricDateValueResourceModel> metricDateValues;

    public RetailScratchPadResourceModel getChartData() {
        return chartData;
    }

    public void setChartData(RetailScratchPadResourceModel chartData) {
        this.chartData = chartData;
    }

    public List<RetailScratchpadMetricDateValueResourceModel> getMetricDateValues() {
        return metricDateValues;
    }

    public void setMetricDateValues(List<RetailScratchpadMetricDateValueResourceModel> metricDateValues) {
        this.metricDateValues = metricDateValues;
    }
}
