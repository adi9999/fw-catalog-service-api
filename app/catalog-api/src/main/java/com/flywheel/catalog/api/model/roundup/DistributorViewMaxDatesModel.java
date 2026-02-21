package com.flywheel.catalog.api.model.roundup;

import java.util.Map;

/**
 * @author akhawar
 */

public class DistributorViewMaxDatesModel {

    private Long distributorViewId;
    private String distributorView;
    private String interval;
    private String maxAvailableDate;
    private String latestUpdateDate;
    private String sellingProgramName;

    public DistributorViewMaxDatesModel(){

    }

    private DistributorViewMaxDatesModel(Map<String, Object> row) {
        this.distributorViewId = (Long) row.getOrDefault("distributor_view_id", null);
        this.interval = (String) row.getOrDefault("aggregation_interval", null);
        this.distributorView = (String) row.getOrDefault("distributor_view", null);
        this.maxAvailableDate = (String) row.getOrDefault("latest_available_date", null);
        this.latestUpdateDate = (String) row.getOrDefault("last_refresh_date", null);
        this.sellingProgramName = (String) row.getOrDefault("sellingprogramname", null);
    }

    public static DistributorViewMaxDatesModel build(Map<String, Object> row) {
        return new DistributorViewMaxDatesModel(row);
    }

    public Long getDistributorViewId() {
        return distributorViewId;
    }

    public void setDistributorViewId(Long distributorViewId) {
        this.distributorViewId = distributorViewId;
    }

    public String getDistributorView() {
        return distributorView;
    }

    public void setDistributorView(String distributorView) {
        this.distributorView = distributorView;
    }

    public String getInterval() {
        return interval;
    }

    public void setInterval(String interval) {
        this.interval = interval;
    }

    public String getMaxAvailableDate() {
        return maxAvailableDate;
    }

    public void setMaxAvailableDate(String maxAvailableDate) {
        this.maxAvailableDate = maxAvailableDate;
    }

    public String getLatestUpdateDate() {
        return latestUpdateDate;
    }

    public void setLatestUpdateDate(String latestUpdateDate) {
        this.latestUpdateDate = latestUpdateDate;
    }

    public String getSellingProgramName() {
        return sellingProgramName;
    }

    public void setSellingProgramName(String sellingProgramName) {
        this.sellingProgramName = sellingProgramName;
    }
}
