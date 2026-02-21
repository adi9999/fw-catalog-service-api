package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationListResourceModel {

    private List<AsinSegmentationResourceModel> asinSegmentationResourceList;

    private AsinSegmentationListResourceModel(List<AsinSegmentationResourceModel> asinSegmentationResourceList) {
        this.asinSegmentationResourceList = asinSegmentationResourceList;
    }

    public static AsinSegmentationListResourceModel build(List<AsinSegmentationResourceModel> segmentationList) {
        return new AsinSegmentationListResourceModel(segmentationList);
    }

    public List<AsinSegmentationResourceModel> getAsinSegmentationResourceList() {
        return asinSegmentationResourceList;
    }

    public void setAsinSegmentationResourceList(List<AsinSegmentationResourceModel> asinSegmentationResourceList) {
        this.asinSegmentationResourceList = asinSegmentationResourceList;
    }

}
