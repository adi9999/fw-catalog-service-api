package com.flywheel.catalog.api.model.salescorrelationmodel;

import java.math.BigDecimal;
import java.util.Map;

public class SalesCorrelationModelValueModel {
    private String date;
    private String period;
    private String asin;
    private BigDecimal shippedRevenue;
    private BigDecimal spend;
    private Long shippedUnits;
    private Long revenueShippedUnits;
    private Long orderedUnits;
    private Long glanceViews;
    private String brand;
    private String category;
    private String productImage;
    private String profitability;
    private String priorityAsin;
    private String mostImpactedBy;
    private String eventName;
    private String eventDescription;
    private Integer clientAccountId;
    private Double score;

    private String productTitle;
    public void setErrorRate(Double errorRate) {
        this.errorRate = errorRate;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    private Double errorRate;
    private String countryCode;            // the country of the BU
    private String currencyCode;        // the currency identifier of the monetary values

    private BigDecimal orderedRevenue;


    public SalesCorrelationModelValueModel(String date, String period, String asin, BigDecimal shippedRevenue, BigDecimal spend, Long shippedUnits, Long orderedUnits, Long glanceViews, String brand, String category, Double score, String mostImpactedBy,
                                           String profitability, String priorityAsin, String productTitle,BigDecimal orderedRevenue) {
        this.date = date;
        this.period = period;
        this.asin = asin;
        this.shippedRevenue = shippedRevenue;
        this.orderedRevenue = orderedRevenue;
        this.spend = spend;
        this.shippedUnits = shippedUnits;
        this.orderedUnits = orderedUnits;
        this.glanceViews = glanceViews;
        this.brand = brand;
        this.category = category;
        this.score = score;
        this.mostImpactedBy = mostImpactedBy;
        this.profitability = profitability;
        this.priorityAsin = priorityAsin;
        this.productTitle = productTitle;
    }

    public SalesCorrelationModelValueModel(Double score, String mostImpactedBy, String eventName, String eventDescription) {
        this.score = score;
        this.mostImpactedBy = mostImpactedBy;
        this.eventName = eventName;
        this.eventDescription = eventDescription;
    }

    public SalesCorrelationModelValueModel() {

    }

    public Double getScore() {
        return score;
    }

    public Double getErrorRate(){return errorRate;}

    public void setScore(Double score) {
        this.score = score;
    }

    public Integer getClientAccountId() {
        return clientAccountId;
    }

    public void setClientAccountId(Integer clientAccountId) {
        this.clientAccountId = clientAccountId;
    }

    public Long getRevenueShippedUnits() {
        return revenueShippedUnits;
    }

    public void setRevenueShippedUnits(Long revenueShippedUnits) {
        this.revenueShippedUnits = revenueShippedUnits;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public Long getGlanceViews() {
        return glanceViews == null ? 0 : glanceViews;
    }

    public void setGlanceViews(Long glanceViews) {
        this.glanceViews = glanceViews;
    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getPeriod() {
        return period;
    }

    public TimeframeType getPeriodType() {
        return TimeframeType.valueOf(period.toUpperCase());
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public BigDecimal getShippedRevenue() {
        return shippedRevenue;
    }

    public void setShippedRevenue(BigDecimal shippedRevenue) {
        this.shippedRevenue = shippedRevenue;
    }

    public BigDecimal getOrderedRevenue() {
        return orderedRevenue == null ? BigDecimal.ZERO : orderedRevenue;
    }

    public void setOrderedRevenue(BigDecimal orderedRevenue) {
        this.orderedRevenue = orderedRevenue;
    }

    public Long getShippedUnits() {
        return shippedUnits;
    }

    public void setShippedUnits(Long shippedUnits) {
        this.shippedUnits = shippedUnits;
    }

    public Long getOrderedUnits() {
        return orderedUnits;
    }

    public void setOrderedUnits(Long orderedUnits) {
        this.orderedUnits = orderedUnits;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getSpend() {
        return spend;
    }

    public void setSpend(BigDecimal spend) {
        this.spend = spend;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public String getProfitability() {
        return profitability;
    }

    public void setProfitability(String profitability) {
        this.profitability = profitability;
    }

    public String getPriorityAsin() {
        return priorityAsin;
    }

    public void setPriorityAsin(String priorityAsin) {
        this.priorityAsin = priorityAsin;
    }

    public String getMostImpactedBy() {
        return mostImpactedBy;
    }

    public void setMostImpactedBy(String mostImpactedBy) {
        this.mostImpactedBy = mostImpactedBy;
    }

    public String getEventName() { return eventName; }

    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getEventDescription() { return eventDescription; }

    public void setEventDescription(String eventDescription) { this.eventDescription = eventDescription; }

    private SalesCorrelationModelValueModel(Map<String, Object> entry) {
        date = entry.getOrDefault("date", null).toString();
        period = (String) entry.getOrDefault("period", null);
        asin = (String) entry.getOrDefault("asin", null);
        shippedRevenue = (BigDecimal) entry.getOrDefault("sales", null);
        orderedRevenue = (BigDecimal) entry.getOrDefault("orderedrevenue", null);
        spend = (BigDecimal) entry.getOrDefault("spend", null);
        shippedUnits = (Long) entry.getOrDefault("shippedUnits", null);
        revenueShippedUnits = (Long) entry.getOrDefault("revenueShippedUnits", null);
        orderedUnits = (Long) entry.getOrDefault("orderedunits", null);
        glanceViews = (Long) entry.getOrDefault("glanceViews", null);
        brand = (String) entry.getOrDefault("brand", null);
        category = (String) entry.getOrDefault("category", null);
        productImage = (String) entry.getOrDefault("productImage", null);
        profitability = (String) entry.getOrDefault("profitability", null);
        priorityAsin = (String) entry.getOrDefault("priorityAsin", null);
        mostImpactedBy = (String) entry.getOrDefault("mostImpactedBy", null);
        eventName = (String) entry.getOrDefault("eventName", null);
        eventDescription = (String) entry.getOrDefault("eventDescription", null);
        clientAccountId = (Integer) entry.getOrDefault("clientAccountId", null);
        score = (Double) entry.getOrDefault("score", null);
        errorRate = (Double) entry.getOrDefault("error_pct", null);
        productTitle = (String) entry.getOrDefault("productTitle", null);
    }

    public static SalesCorrelationModelValueModel build(Map<String, Object> row) {
        return new SalesCorrelationModelValueModel(row);
    }

}