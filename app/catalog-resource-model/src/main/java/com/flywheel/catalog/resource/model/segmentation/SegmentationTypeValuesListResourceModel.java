package com.flywheel.catalog.resource.model.segmentation;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SegmentationTypeValuesListResourceModel {

    private List<SegmentationTypeValuesResourceModel> segmentationTypeValuesResourceModels;

    private SegmentationTypeValuesListResourceModel(List<SegmentationTypeValuesResourceModel> segmentationTypeValuesResourceModels) {
        this.segmentationTypeValuesResourceModels = segmentationTypeValuesResourceModels;
    }

    public static SegmentationTypeValuesListResourceModel build(List<SegmentationTypeValuesResourceModel> segmentationList) {
        return new SegmentationTypeValuesListResourceModel(segmentationList);
    }

    public List<SegmentationTypeValuesResourceModel> getSegmentationTypeValuesResourceModels() {
        return segmentationTypeValuesResourceModels;
    }

    public void setSegmentationTypeValuesResourceModels(List<SegmentationTypeValuesResourceModel> segmentationTypeValuesResourceModels) {
        this.segmentationTypeValuesResourceModels = segmentationTypeValuesResourceModels;
    }
}
