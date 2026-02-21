package com.flywheel.catalog.resource.model.casecreator;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.sql.Timestamp;

/**
 * @author nauzeb.akhtar
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AutomatedCaseResourceModel {

    private Long id;

    private String caseType;

    private Long caseTypeId;

    private String asin;

    private Long asinId;

    private String caseLanguage;

    private Integer cadence;

    private Boolean disableAutomation;

    private Integer submittedCaseCount;

    private String lastSubmittedTime;

    private Integer resolvedCaseCount;

    private String lastResolvedTime;

    private Integer successRate;

    private String createdOn;

    private String otherDetails;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(Long caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public Long getAsinId() {
        return asinId;
    }

    public void setAsinId(Long asinId) {
        this.asinId = asinId;
    }

    public String getCaseLanguage() {
        return caseLanguage;
    }

    public void setCaseLanguage(String caseLanguage) {
        this.caseLanguage = caseLanguage;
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

    public String getLastSubmittedTime() {
        return lastSubmittedTime;
    }

    public void setLastSubmittedTime(String lastSubmittedTime) {
        this.lastSubmittedTime = lastSubmittedTime;
    }

    public Integer getResolvedCaseCount() {
        return resolvedCaseCount;
    }

    public void setResolvedCaseCount(Integer resolvedCaseCount) {
        this.resolvedCaseCount = resolvedCaseCount;
    }

    public String getLastResolvedTime() {
        return lastResolvedTime;
    }

    public void setLastResolvedTime(String lastResolvedTime) {
        this.lastResolvedTime = lastResolvedTime;
    }

    public Integer getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(Integer successRate) {
        this.successRate = successRate;
    }

    public String getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(String createdOn) {
        this.createdOn = createdOn;
    }

    public String getOtherDetails() {
        return otherDetails;
    }

    public void setOtherDetails(String otherDetails) {
        this.otherDetails = otherDetails;
    }
}
