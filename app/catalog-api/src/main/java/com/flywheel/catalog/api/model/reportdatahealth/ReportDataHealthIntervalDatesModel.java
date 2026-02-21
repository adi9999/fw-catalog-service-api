package com.flywheel.catalog.api.model.reportdatahealth;

import java.util.List;

/**
 * @author akhawar
 */

public class ReportDataHealthIntervalDatesModel {

    private String interval;
    private List<String> dates;

    public ReportDataHealthIntervalDatesModel() { }

    public ReportDataHealthIntervalDatesModel(String interval, List<String> dates) {
        this.interval = interval;
        this.dates = dates;
    }

    public String getInterval() {
        return interval;
    }

    public void setInterval(String interval) {
        this.interval = interval;
    }

    public List<String> getDates() {
        return dates;
    }

    public void setDates(List<String> dates) {
        this.dates = dates;
    }
}
