package com.flywheel.catalog.api.model.casegroup;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.casecreator.CaseTypeModel;
import com.flywheel.commons.model.AbstractModel;

import java.sql.Timestamp;

/**
 * @author nauzeb.akhtar
 */
public class AutomatedCaseModel extends AbstractModel {

    private AsinModel asin;

    private CaseTypeModel caseType;

    private Long frequencyId;

    private Integer cadence;

    private String attachment;

    private Boolean active = Boolean.TRUE;

    private Boolean deleted = Boolean.FALSE;

    private Integer submittedCaseCount;

    private Timestamp lastSubmittedTime;

    private Integer resolvedCaseCount;

    private Timestamp lastResolvedTime;

    private Boolean generateAttachment = Boolean.FALSE;

    public AsinModel getAsin() {
        return asin;
    }

    public void setAsin(AsinModel asin) {
        this.asin = asin;
    }

    public CaseTypeModel getCaseType() {
        return caseType;
    }

    public void setCaseType(CaseTypeModel caseType) {
        this.caseType = caseType;
    }

    public Long getFrequencyId() {
        return frequencyId;
    }

    public void setFrequencyId(Long frequencyId) {
        this.frequencyId = frequencyId;
    }

    public Integer getCadence() {
        return cadence;
    }

    public void setCadence(Integer cadence) {
        this.cadence = cadence;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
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

    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    public Boolean getGenerateAttachment() {
        return generateAttachment;
    }

    public void setGenerateAttachment(Boolean generateAttachment) {
        this.generateAttachment = generateAttachment;
    }
}
