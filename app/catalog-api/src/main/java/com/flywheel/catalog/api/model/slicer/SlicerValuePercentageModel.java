package com.flywheel.catalog.api.model.slicer;

/**
 * @author akhawar
 */

public class SlicerValuePercentageModel {

    private String date;
    private Double value;
    private Double percentage;

    public SlicerValuePercentageModel() { }

    public SlicerValuePercentageModel(String date, Double value) {
        this.date = date;
        this.value = value;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
}
