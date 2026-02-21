package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationDetailListResourceModel {

    private List<AsinSegmentationDetailResourceModel> asinSegmentationDetailListResources;

    private AsinSegmentationDetailListResourceModel(List<AsinSegmentationDetailResourceModel> asinSegmentationDetailResourceList) {
        this.asinSegmentationDetailListResources = asinSegmentationDetailResourceList;
    }

    public static AsinSegmentationDetailListResourceModel build(List<AsinSegmentationDetailResourceModel> segmentationDetailList) {
        return new AsinSegmentationDetailListResourceModel(segmentationDetailList);
    }

    public List<AsinSegmentationDetailResourceModel> getAsinSegmentationDetailListResources() {
        return asinSegmentationDetailListResources;
    }

    public void setAsinSegmentationDetailListResources(List<AsinSegmentationDetailResourceModel> asinSegmentationDetailListResources) {
        this.asinSegmentationDetailListResources = asinSegmentationDetailListResources;
    }
}
