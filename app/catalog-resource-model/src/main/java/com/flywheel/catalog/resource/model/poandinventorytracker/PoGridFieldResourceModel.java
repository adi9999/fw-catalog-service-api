package com.flywheel.catalog.resource.model.poandinventorytracker;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PoGridFieldResourceModel {

    private String columnLabel;

    private String columnValue;

    public String getColumnLabel() {
        return columnLabel;
    }

    public void setColumnLabel(String columnLabel) {
        this.columnLabel = columnLabel;
    }

    public String getColumnValue() {
        return columnValue;
    }

    public void setColumnValue(String columnValue) {
        this.columnValue = columnValue;
    }
}
