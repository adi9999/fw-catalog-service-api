package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

import java.sql.Timestamp;

public class AutomatedCaseDataModel extends AbstractModel {

    private Long caseTypeId;

    private String caseType;

    private Long asinId;

    private String asin;

    private String caseLanguage;

    private Integer cadence;

    private Boolean disableAutomation;

    private Integer submittedCaseCount;

    private Timestamp lastSubmittedTime;

    private Integer resolvedCaseCount;

    private Timestamp lastResolvedTime;

    private Integer successRate;

    private String otherDetails;

    public AutomatedCaseDataModel(){

    }

    public AutomatedCaseDataModel(Long id, Long caseTypeId, String caseType, Long asinId, String asin, String caseLanguage,
                                  Integer cadence, Boolean disableAutomation, Integer submittedCaseCount, Timestamp lastSubmittedTime,
                                  Integer resolvedCaseCount, Timestamp lastResolvedTime, String otherDetails, Timestamp createdOn) {
        this.setId(id);
        this.caseTypeId = caseTypeId;
        this.caseType = caseType;
        this.asinId = asinId;
        this.asin = asin;
        this.caseLanguage = caseLanguage;
        this.cadence = cadence;
        this.disableAutomation = disableAutomation;
        this.submittedCaseCount = submittedCaseCount;
        this.lastSubmittedTime = lastSubmittedTime;
        this.resolvedCaseCount = resolvedCaseCount;
        this.lastResolvedTime = lastResolvedTime;
        this.successRate = resolvedCaseCount == null || submittedCaseCount == null ? 0 : (int) (resolvedCaseCount * 100.0 /submittedCaseCount);
        this.otherDetails = otherDetails;
        this.setCreatedOn(createdOn);
    }

    public AutomatedCaseDataModel(Long id, Long caseTypeId, String caseType, Long asinId, String asin, String caseLanguage) {
        this.setId(id);
        this.caseTypeId = caseTypeId;
        this.caseType = caseType;
        this.asinId = asinId;
        this.asin = asin;
        this.caseLanguage = caseLanguage;
    }

    public Long getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(Long caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getCaseLanguage() {
        return caseLanguage;
    }

    public void setCaseLanguage(String caseLanguage) {
        this.caseLanguage = caseLanguage;
    }

    public Long getAsinId() {
        return asinId;
    }

    public void setAsinId(Long asinId) {
        this.asinId = asinId;
    }

    public Integer getCadence() {
        return cadence;
    }

    public void setCadence(Integer cadence) {
        this.cadence = cadence;
    }

    public Boolean getDisableAutomation() {
        return disableAutomation;
    }

    public void setDisableAutomation(Boolean disableAutomation) {
        this.disableAutomation = disableAutomation;
    }

    public Integer getSubmittedCaseCount() {
        return submittedCaseCount;
    }

    public void setSubmittedCaseCount(Integer submittedCaseCount) {
        this.submittedCaseCount = submittedCaseCount;
    }

    public Timestamp getLastSubmittedTime() {
        return lastSubmittedTime;
    }

    public void setLastSubmittedTime(Timestamp lastSubmittedTime) {
        this.lastSubmittedTime = lastSubmittedTime;
    }

    public Integer getResolvedCaseCount() {
        return resolvedCaseCount;
    }

    public void setResolvedCaseCount(Integer resolvedCaseCount) {
        this.resolvedCaseCount = resolvedCaseCount;
    }

    public Timestamp getLastResolvedTime() {
        return lastResolvedTime;
    }

    public void setLastResolvedTime(Timestamp lastResolvedTime) {
        this.lastResolvedTime = lastResolvedTime;
    }

    public Integer getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(Integer successRate) {
        this.successRate = successRate;
    }

    public String getOtherDetails() {
        return otherDetails;
    }

    public void setOtherDetails(String otherDetails) {
        this.otherDetails = otherDetails;
    }

}
