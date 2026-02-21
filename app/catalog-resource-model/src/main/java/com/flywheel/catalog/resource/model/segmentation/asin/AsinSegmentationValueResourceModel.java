package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationValueResourceModel {

    private Long id;

    private Long asinSegmentationId;

    private String segmentationValue;

    private String segmentationLabel;

    private Boolean isActive = Boolean.TRUE;

    private Boolean deleted;

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public Long getAsinSegmentationId() {
        return asinSegmentationId;
    }

    public void setAsinSegmentationId(Long asinSegmentationId) {
        this.asinSegmentationId = asinSegmentationId;
    }

    public String getSegmentationValue() {
        return segmentationValue;
    }

    public void setSegmentationValue(String segmentationValue) {
        this.segmentationValue = segmentationValue;
    }

    public String getSegmentationLabel() {
        return segmentationLabel;
    }

    public void setSegmentationLabel(String segmentationLabel) {
        this.segmentationLabel = segmentationLabel;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
