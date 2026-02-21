package com.flywheel.catalog.api.model.salescorrelationmodel;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author Connor McCarthy
 */

public class DateDataValueModel {
    private String date;
    private BigDecimal value;
    private String dataType;

    public DateDataValueModel(String date, BigDecimal value, String dataType) {
        this.date = date;
        this.value = value;
        this.dataType = dataType;
    }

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
