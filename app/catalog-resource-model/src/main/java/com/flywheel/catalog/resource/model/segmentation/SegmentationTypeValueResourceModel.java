package com.flywheel.catalog.resource.model.segmentation;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SegmentationTypeValueResourceModel {

    private Long segmentationTypeId;
    private Long segmentationValueId;

    public Long getSegmentationTypeId() {
        return segmentationTypeId;
    }

    public void setSegmentationTypeId(Long segmentationTypeId) {
        this.segmentationTypeId = segmentationTypeId;
    }

    public Long getSegmentationValueId() {
        return segmentationValueId;
    }

    public void setSegmentationValueId(Long segmentationValueId) {
        this.segmentationValueId = segmentationValueId;
    }
}
