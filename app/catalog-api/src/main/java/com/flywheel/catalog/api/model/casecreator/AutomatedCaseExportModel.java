package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

public class AutomatedCaseExportModel extends AbstractModel {

    private String businessUnit;

    private String clientAccount;

    private String caseType;

    private String subjectLine;

    private String caseFrequency;

    private String lastSubmitted;

    private String asin;

    private String caseLanguage;

    private String correctValue;

    private String valueCurrentlyShowing;

    public AutomatedCaseExportModel() {

    }

    public AutomatedCaseExportModel(String businessUnit, String clientAccount, String caseType, String subjectLine, String caseFrequency, String lastSubmitted, String asin, String caseLanguage, String correctValue, String valueCurrentlyShowing) {
        this.businessUnit = businessUnit;
        this.clientAccount = clientAccount;
        this.caseType = caseType;
        this.subjectLine = subjectLine;
        this.caseFrequency = caseFrequency;
        this.lastSubmitted =  lastSubmitted;
        this.asin = asin;
        this.caseLanguage = caseLanguage;
        this.correctValue = correctValue;
        this.valueCurrentlyShowing = valueCurrentlyShowing;
    }

    public String getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(String businessUnit) {
        this.businessUnit = businessUnit;
    }

    public String getClientAccount() {
        return clientAccount;
    }

    public void setClientAccount(String clientAccount) {
        this.clientAccount = clientAccount;
    }

    public String getSubjectLine() {
        return subjectLine;
    }

    public void setSubjectLine(String subjectLine) {
        this.subjectLine = subjectLine;
    }

    public String getCaseFrequency() {
        return caseFrequency;
    }

    public void setCaseFrequency(String caseFrequency) {
        this.caseFrequency = caseFrequency;
    }

    public String getLastSubmitted() {
        return lastSubmitted;
    }

    public void setLastSubmitted(String lastSubmitted) {
        this.lastSubmitted = lastSubmitted;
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

    public String getCorrectValue() {
        return correctValue;
    }

    public void setCorrectValue(String correctValue) {
        this.correctValue = correctValue;
    }

    public String getValueCurrentlyShowing() {
        return valueCurrentlyShowing;
    }

    public void setValueCurrentlyShowing(String valueCurrentlyShowing) {
        this.valueCurrentlyShowing = valueCurrentlyShowing;
    }

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }

    @Override
    public String toString() {
        return "AutomatedCaseExportModel{" +
                "businessUnit='" + businessUnit + '\'' +
                ", clientAccount='" + clientAccount + '\'' +
                ", caseType='" + caseType + '\'' +
                ", subjectLine='" + subjectLine + '\'' +
                ", caseFrequency='" + caseFrequency + '\'' +
                ", lastSubmitted=" + lastSubmitted +
                ", asin='" + asin + '\'' +
                ", caseLanguage='" + caseLanguage + '\'' +
                ", correctValue='" + correctValue + '\'' +
                ", valueCurrentlyShowing='" + valueCurrentlyShowing + '\'' +
                '}';
    }
}
