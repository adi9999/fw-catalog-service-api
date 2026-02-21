package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationValueListResourceModel {

    private List<AsinSegmentationValueResourceModel> segmentation;

    private AsinSegmentationValueListResourceModel(List<AsinSegmentationValueResourceModel> segmentation) {
        this.segmentation = segmentation;
    }

    public static AsinSegmentationValueListResourceModel build(List<AsinSegmentationValueResourceModel> segmentationList) {
        return new AsinSegmentationValueListResourceModel(segmentationList);
    }

    public List<AsinSegmentationValueResourceModel> getSegmentations() {
        return segmentation;
    }

}
