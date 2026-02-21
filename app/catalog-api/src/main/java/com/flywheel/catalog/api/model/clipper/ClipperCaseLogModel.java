package com.flywheel.catalog.api.model.clipper;

import java.util.Map;

public class ClipperCaseLogModel {

    private String asin;

    private String asinTitle;

    private String createdOn;

    private String caseType;

    private String submittedOn;

    private String rbsCaseNumber;

    private String caseStatus;

    public ClipperCaseLogModel(Map<String, Object> row) {
        this.asin = row.getOrDefault("asin", null) == null ? null
                : ((String) row.get("asin"));
        this.asinTitle = row.getOrDefault("asinTitle", null) == null ? null
                : ((String) row.get("asinTitle"));
        this.createdOn = row.getOrDefault("createdOn", null) == null ? null
                : (row.get("createdOn")).toString().replaceAll("-",".");
        this.caseType = row.getOrDefault("caseType", null) == null ? null
                : ((String) row.get("caseType"));
        this.submittedOn = row.getOrDefault("submittedTime", null) == null ? null
                : (row.get("submittedTime")).toString().replaceAll("-",".");
        this.rbsCaseNumber = row.getOrDefault("rbsCaseNumber", null) == null ? null
                : ((String) row.get("rbsCaseNumber").toString());
        this.caseStatus = row.getOrDefault("caseStatus", null) == null ? null
                : ((String) row.get("caseStatus"));
    }


    public static ClipperCaseLogModel build(Map<String, Object> row) {
        return new ClipperCaseLogModel(row);

    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getAsinTitle() {
        return asinTitle;
    }

    public void setAsinTitle(String asinTitle) {
        this.asinTitle = asinTitle;
    }

    public String getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(String createdOn) {
        this.createdOn = createdOn;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public String getSubmittedOn() {
        return submittedOn;
    }

    public void setSubmittedOn(String submittedOn) {
        this.submittedOn = submittedOn;
    }

    public String getRbsCaseNumber() {
        return rbsCaseNumber;
    }

    public void setRbsCaseNumber(String rbsCaseNumber) {
        this.rbsCaseNumber = rbsCaseNumber;
    }

    public String getCaseStatus() {
        return caseStatus;
    }

    public void setCaseStatus(String caseStatus) {
        this.caseStatus = caseStatus;
    }
}
