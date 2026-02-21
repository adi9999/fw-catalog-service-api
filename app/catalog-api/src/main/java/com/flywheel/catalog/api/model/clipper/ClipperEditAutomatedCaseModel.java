package com.flywheel.catalog.api.model.clipper;

import java.util.List;

public class ClipperEditAutomatedCaseModel {

    private Long caseTypeId;

    private Long brandId;

    private List<Long> asinIds;

    private Long userId;

    private List<Long> businessUnitId;

    public Long getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(Long caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public Long getBrandId() { return brandId; }

    public void setBrandId(Long brandId) { this.brandId = brandId; }

    public List<Long> getAsinIds() {
        return asinIds;
    }

    public void setAsinIds(List<Long> asinIds) {
        this.asinIds = asinIds;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<Long> getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(List<Long> businessUnitId) {
        this.businessUnitId = businessUnitId;
    }
}
