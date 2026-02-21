package com.flywheel.catalog.resource.model.segmentation;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SegmentationValueFragmentResourceModel {

    private Long segmentationValueId;

    private String segmentationValue;

    public void setSegmentationValue(String segmentationValue) {
        this.segmentationValue = segmentationValue;
    }

    public void setSegmentationValueId(Long segmentationValueId) {
        this.segmentationValueId = segmentationValueId;
    }

    public String getSegmentationValue() {
        return segmentationValue;
    }

    public Long getSegmentationValueId() {
        return segmentationValueId;
    }
}
