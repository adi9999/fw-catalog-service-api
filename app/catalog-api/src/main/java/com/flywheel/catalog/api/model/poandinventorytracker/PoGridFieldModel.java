package com.flywheel.catalog.api.model.poandinventorytracker;

public class PoGridFieldModel {

    private String columnLabel;

    private String columnValue;

    public PoGridFieldModel() {
    }

    public PoGridFieldModel(String columnLabel, String columnValue) {
        this.columnLabel = columnLabel;
        this.columnValue = columnValue;
    }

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
