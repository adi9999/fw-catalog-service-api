package com.flywheel.catalog.api.model.clipper;

import java.util.List;

public class ClipperAutomatedCaseModel {

    private List<Long> caseTypeIds;

    private List<Long> asinIds;

    private Integer cadence;

    private Long userId;

    private Long businessUnitId;

    public List<Long> getCaseTypeIds() {
        return caseTypeIds;
    }

    public void setCaseTypeIds(List<Long> caseTypeIds) {
        this.caseTypeIds = caseTypeIds;
    }

    public List<Long> getAsinIds() {
        return asinIds;
    }

    public void setAsinIds(List<Long> asinIds) {
        this.asinIds = asinIds;
    }

    public Integer getCadence() {
        return cadence;
    }

    public void setCadence(Integer cadence) {
        this.cadence = cadence;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }
}
