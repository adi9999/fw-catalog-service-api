package com.flywheel.catalog.api.model.salescorrelationmodel;

import com.flywheel.commons.model.dates.DateRangeModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;



public class SalesCorrelationModelSummaryModel {
    private DateRangeModel dateRange;
    private Map<SalesCorrelationModelMetricsEnum, CurrentPreviousValueModel> metrics = new HashMap<>();
    private Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> segmentedSales = new HashMap<>();

    private Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> segmentedOrderedRevenues = new HashMap<>();

    private Double errorRate;

    public DateRangeModel getDateRange() {
        return dateRange;
    }



    public void setDateRange(DateRangeModel dateRange) {
        this.dateRange = dateRange;
    }

    public Map<SalesCorrelationModelMetricsEnum, CurrentPreviousValueModel> getMetrics() {
        return metrics;
    }

    public void setMetrics(Map<SalesCorrelationModelMetricsEnum, CurrentPreviousValueModel> metrics) {
        this.metrics = metrics;
    }

    public Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> getSegmentedSales() {
        return segmentedSales;
    }

    public void setSegmentedSales(Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> segmentedSales) {
        this.segmentedSales = segmentedSales;
    }

    public Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> getSegmentedOrderedRevenues() {
        return segmentedOrderedRevenues;
    }

    public void setSegmentedOrderedRevenues(Map<SalesSegmentType, ArrayList<SegmentedSalesModel>> segmentedOrderedRevenues) {
        this.segmentedOrderedRevenues = segmentedOrderedRevenues;
    }

    public Double getErrorRate() {
        return errorRate;
    }

    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }
}
