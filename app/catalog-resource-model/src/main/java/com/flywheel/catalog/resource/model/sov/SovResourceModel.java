package com.flywheel.catalog.resource.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SovResourceModel {

    private String timeZone;
    private List<String> dateTime;
    private List<Boolean> sfrAvailability;
    private List<SovQueryPlacementResourceModel> sovData;

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    public List<String> getDateTime() {
        return dateTime;
    }

    public void setDateTime(List<String> dateTime) {
        this.dateTime = dateTime;
    }

    public List<Boolean> getSfrAvailability() {
        return sfrAvailability;
    }

    public void setSfrAvailability(List<Boolean> sfrAvailability) {
        this.sfrAvailability = sfrAvailability;
    }

    public List<SovQueryPlacementResourceModel> getSovData() {
        return sovData;
    }

    public void setSovData(List<SovQueryPlacementResourceModel> sovData) {
        this.sovData = sovData;
    }
}
