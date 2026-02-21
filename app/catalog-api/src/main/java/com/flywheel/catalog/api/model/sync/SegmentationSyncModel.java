package com.flywheel.catalog.api.model.sync;

import com.flywheel.commons.model.AbstractModel;

public class SegmentationSyncModel extends AbstractModel {
    private Long businessUnitId;
    private String segmentationLabel;
    private String asin;
    private String segmentationValue;
    private Long segmentationValueId;
    private Boolean isActive = Boolean.TRUE;
    private Boolean isDeleted = Boolean.FALSE;

    public SegmentationSyncModel softDelete() {
        this.isDeleted = true;
        this.isActive = false;
        return this;
    }

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public SegmentationSyncModel setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
        return this;
    }

    public String getSegmentationLabel() {
        return segmentationLabel;
    }

    public SegmentationSyncModel setSegmentationLabel(String segmentationLabel) {
        this.segmentationLabel = segmentationLabel;
        return this;
    }

    public String getAsin() {
        return asin;
    }

    public SegmentationSyncModel setAsin(String asin) {
        this.asin = asin;
        return this;
    }

    public String getSegmentationValue() {
        return segmentationValue;
    }

    public SegmentationSyncModel setSegmentationValue(String segmentationValue) {
        this.segmentationValue = segmentationValue;
        return this;
    }

    public Boolean getActive() {
        return isActive;
    }

    public SegmentationSyncModel setActive(Boolean active) {
        isActive = active;
        return this;
    }

    public Boolean getDeleted() {
        return isDeleted;
    }

    public SegmentationSyncModel setDeleted(Boolean deleted) {
        isDeleted = deleted;
        return this;
    }
}
