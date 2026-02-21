package com.flywheel.catalog.resource.model.homepagedashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import java.util.HashMap;
import java.util.Map;

@JsonInclude(Include.NON_NULL)
public class HomepageDashboardResourceModel {

    private Double cutRate;
    private Double wos;
    private Double glanceViews;
    private Double conversionRate;
    private Double orderedRevenue;
    private Double orderedProductSales;
    private Double conversion;
    private Double buyBoxPercentage;
    private Double pageViews;
    private Map<String, Object> changeMetrics = new HashMap<>();

    public Double getCutRate() {
        return cutRate;
    }

    public void setCutRate(Double cutRate) {
        this.cutRate = cutRate;
    }

    public Double getWos() {
        return wos;
    }

    public void setWos(Double wos) {
        this.wos = wos;
    }

    public Double getGlanceViews() {
        return glanceViews;
    }

    public void setGlanceViews(Double glanceViews) {
        this.glanceViews = glanceViews;
    }

    public Double getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(Double conversionRate) {
        this.conversionRate = conversionRate;
    }

    public Double getOrderedRevenue() {
        return orderedRevenue;
    }

    public void setOrderedRevenue(Double orderedRevenue) {
        this.orderedRevenue = orderedRevenue;
    }

    public Double getOrderedProductSales() {
        return orderedProductSales;
    }

    public void setOrderedProductSales(Double orderedProductSales) {
        this.orderedProductSales = orderedProductSales;
    }

    public Double getConversion() {
        return conversion;
    }

    public void setConversion(Double conversion) {
        this.conversion = conversion;
    }

    public Double getBuyBoxPercentage() {
        return buyBoxPercentage;
    }

    public void setBuyBoxPercentage(Double buyBoxPercentage) {
        this.buyBoxPercentage = buyBoxPercentage;
    }

    public Double getPageViews() {
        return pageViews;
    }

    public void setPageViews(Double pageViews) {
        this.pageViews = pageViews;
    }

    public Map<String, Object> getChangeMetrics() {
        return changeMetrics;
    }

    public void setChangeMetrics(Map<String, Object> changeMetrics) {
        this.changeMetrics = changeMetrics;
    }

}
