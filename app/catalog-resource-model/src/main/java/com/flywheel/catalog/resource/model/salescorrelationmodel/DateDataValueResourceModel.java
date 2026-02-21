package com.flywheel.catalog.resource.model.salescorrelationmodel;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DateDataValueResourceModel {
    private String date;
    private BigDecimal value;
    private String dataType;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
}
