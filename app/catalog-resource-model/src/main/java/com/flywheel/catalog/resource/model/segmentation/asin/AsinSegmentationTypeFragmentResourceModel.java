package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationTypeFragmentResourceModel {

    private Long segmentationTypeId;
    private String segmentationName;
    private Boolean hasUnsegmentedAsins;

    public Long getSegmentationTypeId() {
        return segmentationTypeId;
    }

    public void setSegmentationTypeId(Long segmentationTypeId) {
        this.segmentationTypeId = segmentationTypeId;
    }

    public String getSegmentationName() {
        return segmentationName;
    }

    public void setSegmentationName(String segmentationName) {
        this.segmentationName = segmentationName;
    }

    public Boolean getHasUnsegmentedAsins() {
        return hasUnsegmentedAsins;
    }

    public void setHasUnsegmentedAsins(Boolean hasUnsegmentedAsins) {
        this.hasUnsegmentedAsins = hasUnsegmentedAsins;
    }
}
