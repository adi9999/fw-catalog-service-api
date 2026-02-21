package com.flywheel.catalog.api.model.salescorrelationmodel;

public class SalesImpactModel {
    private Double score;
    private String eventName;
    private String eventDescription;

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }

    public SalesImpactModel(){}

    public SalesImpactModel(Double score, String eventName, String eventDescription) {
        this.score = score;
        this.eventName = eventName;
        this.eventDescription = eventDescription;
    }
}
