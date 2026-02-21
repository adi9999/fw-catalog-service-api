package com.flywheel.catalog.resource.model.scratchpad;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DateAndValueResourceModel {
    private String date;
    private String value;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
