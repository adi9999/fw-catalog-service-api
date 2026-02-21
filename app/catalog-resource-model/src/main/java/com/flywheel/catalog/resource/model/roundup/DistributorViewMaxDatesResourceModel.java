package com.flywheel.catalog.resource.model.roundup;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DistributorViewMaxDatesResourceModel {

    private Long distributorViewId;
    private String distributorView;
    private String interval;
    private String maxAvailableDate;
    private String latestUpdateDate;
    private String sellingProgramName;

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
