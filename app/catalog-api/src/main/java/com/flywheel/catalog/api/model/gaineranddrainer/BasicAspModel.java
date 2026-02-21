package com.flywheel.catalog.api.model.gaineranddrainer;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author akhawar
 */

public class BasicAspModel {

    private Long asinId;
    private String asin;
    private String span;
    private Double averageSellingPrice;

    public BasicAspModel(){

    }

    private BasicAspModel(Map<String, Object> entry){

        super();

        asinId = (Long) entry.getOrDefault("asinId", null);
        asin = (String) entry.getOrDefault("asin", null);
        span = (String) entry.getOrDefault("span", null);
        averageSellingPrice = entry.getOrDefault("averageSellingPrice", null) == null ? null : ((BigDecimal) entry.get("averageSellingPrice")).doubleValue();
    }

    public static BasicAspModel build(Map<String, Object> entry) {
        return new BasicAspModel(entry);
    }

    public Long getAsinId() {
        return asinId;
    }

    public void setAsinId(Long asinId) {
        this.asinId = asinId;
    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getSpan() {
        return span;
    }

    public void setSpan(String span) {
        this.span = span;
    }

    public Double getAverageSellingPrice() {
        return averageSellingPrice;
    }

    public void setAverageSellingPrice(Double averageSellingPrice) {
        this.averageSellingPrice = averageSellingPrice;
    }
}
