package com.flywheel.catalog.resource.model.salescorrelationmodel;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.flywheel.commons.model.resource.DateRangeResourceModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Connor McCarthy
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SalesCorrelationModelSummaryResourceModel {
    private DateRangeResourceModel dateRange;
    private Map<SalesCorrelationModelMetricsResourceEnum, CurrentPreviousValueResourceModel> metrics = new HashMap<>();
    private Map<SegmentedSalesEnum, ArrayList<SegmentedSalesResourceModel>> segmentedSales = new HashMap<>();

    private Map<SegmentedSalesEnum, ArrayList<SegmentedSalesResourceModel>> segmentedOrderedRevenues = new HashMap<>();

    public DateRangeResourceModel getDateRange() {
        return dateRange;
    }

    public void setDateRange(DateRangeResourceModel dateRange) {
        this.dateRange = dateRange;
    }

    public Map<SalesCorrelationModelMetricsResourceEnum, CurrentPreviousValueResourceModel> getMetrics() {
        return metrics;


    }

    public void setMetrics(Map<SalesCorrelationModelMetricsResourceEnum, CurrentPreviousValueResourceModel> metrics) {
        this.metrics = metrics;
    }

    public Map<SegmentedSalesEnum, ArrayList<SegmentedSalesResourceModel>> getSegmentedSales() {
        return segmentedSales;
    }

    public void setSegmentedSales(Map<SegmentedSalesEnum, ArrayList<SegmentedSalesResourceModel>> segmentedSales) {
        this.segmentedSales = segmentedSales;
    }

    public Map<SegmentedSalesEnum, ArrayList<SegmentedSalesResourceModel>> getSegmentedOrderedRevenues() {
        return segmentedOrderedRevenues;
    }

    public void setSegmentedOrderedRevenues(Map<SegmentedSalesEnum, ArrayList<SegmentedSalesResourceModel>> segmentedOrderedRevenues) {
        this.segmentedOrderedRevenues = segmentedOrderedRevenues;
    }

    private Double errorRate;

    public Double getErrorRate() {
        return errorRate;
    }

    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }
}
