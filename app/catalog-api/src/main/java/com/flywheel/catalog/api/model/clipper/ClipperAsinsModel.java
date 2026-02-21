package com.flywheel.catalog.api.model.clipper;

public class ClipperAsinsModel {

    private Long asinId;
    private Long caseTypeId;
    private Boolean pauseCase = false;
    private Boolean deleteCase = false;

    public Long getAsinId() {
        return asinId;
    }

    public void setAsinId(Long asinId) {
        this.asinId = asinId;
    }

    public Long getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(Long caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public Boolean getPauseCase() {
        return pauseCase;
    }

    public void setPauseCase(Boolean pauseCase) {
        this.pauseCase = pauseCase;
    }

    public Boolean getDeleteCase() {
        return deleteCase;
    }

    public void setDeleteCase(Boolean deleteCase) {
        this.deleteCase = deleteCase;
    }
}
