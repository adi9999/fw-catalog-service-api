package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationTypeListResourceModel {

    private List<AsinSegmentationTypeResourceModel> segmentation;

    private AsinSegmentationTypeListResourceModel(List<AsinSegmentationTypeResourceModel> segmentation) {
        this.segmentation = segmentation;
    }

    public static AsinSegmentationTypeListResourceModel build(List<AsinSegmentationTypeResourceModel> segmentationList) {
        return new AsinSegmentationTypeListResourceModel(segmentationList);
    }

    public List<AsinSegmentationTypeResourceModel> getSegmentations() {
        return segmentation;
    }

}
