package com.flywheel.catalog.resource.model.poandinventorytracker;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PoIssuesDetailResourceModel {

    private long asinId;

    private String asin;

    private String asinUrl;

    private String latestTitle;

    private String oldValue;

    private String newValue;

    private String changeType;

    private String downloadDate;

    private String country;

    public long getAsinId() {
        return asinId;
    }

    public void setAsinId(long asinId) {
        this.asinId = asinId;
    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getAsinUrl() {
        return asinUrl;
    }

    public void setAsinUrl(String asinUrl) {
        this.asinUrl = asinUrl;
    }

    public String getLatestTitle() {
        return latestTitle;
    }

    public void setLatestTitle(String latestTitle) {
        this.latestTitle = latestTitle;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public String getDownloadDate() {
        return downloadDate;
    }

    public void setDownloadDate(String downloadDate) {
        this.downloadDate = downloadDate;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
