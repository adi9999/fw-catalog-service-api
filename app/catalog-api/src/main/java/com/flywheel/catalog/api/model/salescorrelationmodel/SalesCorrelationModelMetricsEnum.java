package com.flywheel.catalog.api.model.salescorrelationmodel;

import com.fasterxml.jackson.annotation.JsonValue;

public enum SalesCorrelationModelMetricsEnum {
    SHIPPEDREVENUE("Shipped Revenue"),
    ORDEREDREVENUE("Ordered Revenue"),
    SHIPPEDUNITS("Shipped Units"),
    GLANCEVIEWS("Glance Views"),
    CONVERSIONRATE("Conversion Rate"),
    SPSPEND("SP Spend"),
    AVERAGESALEPRICE("Average Sales Price");

    private final String textValue;

    SalesCorrelationModelMetricsEnum(String textValue) {
        this.textValue = textValue;
    }

    @JsonValue
    public String getTextValue() {
        return textValue;
    }
}