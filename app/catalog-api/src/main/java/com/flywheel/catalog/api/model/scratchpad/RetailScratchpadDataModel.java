package com.flywheel.catalog.api.model.scratchpad;

import java.util.List;

/**
 * @author akhawar
 */
public class RetailScratchpadDataModel {

    private RetailScratchPadModel chartData;
    private List<RetailScratchpadMetricDateValueModel> metricDateValues;

    public RetailScratchPadModel getChartData() {
        return chartData;
    }

    public void setChartData(RetailScratchPadModel chartData) {
        this.chartData = chartData;
    }

    public List<RetailScratchpadMetricDateValueModel> getMetricDateValues() {
        return metricDateValues;
    }

    public void setMetricDateValues(List<RetailScratchpadMetricDateValueModel> metricDateValues) {
        this.metricDateValues = metricDateValues;
    }
}
