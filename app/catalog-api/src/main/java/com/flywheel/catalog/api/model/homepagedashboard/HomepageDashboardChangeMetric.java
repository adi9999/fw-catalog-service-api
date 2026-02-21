package com.flywheel.catalog.api.model.homepagedashboard;

public class HomepageDashboardChangeMetric {
    private Double latestMonth = null;
    private Double previousMonth = null;
    private Double lastYear = null;

    public HomepageDashboardChangeMetric() {
    }

    public Double getLatestMonth() {
        return latestMonth;
    }

    public void setLatestMonth(Double latestMonth) {
        this.latestMonth = latestMonth;
    }

    public Double getPreviousMonth() {
        return previousMonth;
    }

    public void setPreviousMonth(Double previousMonth) {
        this.previousMonth = previousMonth;
    }

    public Double getLastYear() {
        return lastYear;
    }

    public void setLastYear(Double lastYear) {
        this.lastYear = lastYear;
    }
}
