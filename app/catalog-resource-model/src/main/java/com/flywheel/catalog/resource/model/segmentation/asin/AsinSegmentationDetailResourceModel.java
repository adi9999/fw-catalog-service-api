package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationDetailResourceModel {

    private Long id;

    private Long asinId;

    private Long asinSegmentationValueId;

    private Boolean active = Boolean.TRUE;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAsinId() {
        return asinId;
    }

    public void setAsinId(Long asinId) {
        this.asinId = asinId;
    }

    public Long getAsinSegmentationValueId() {
        return asinSegmentationValueId;
    }

    public void setAsinSegmentationValueId(Long asinSegmentationValueId) {
        this.asinSegmentationValueId = asinSegmentationValueId;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
