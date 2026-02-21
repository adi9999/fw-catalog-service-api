package com.flywheel.catalog.resource.model.segmentation.pogoldendata;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PoGoldenDataSegmentationListResourceModel {

    private List<PoGoldenDataSegmentationResourceModel> asinSegmentationResourceList;

    private PoGoldenDataSegmentationListResourceModel(List<PoGoldenDataSegmentationResourceModel> asinSegmentationResourceList) {
        this.asinSegmentationResourceList = asinSegmentationResourceList;
    }

    public static PoGoldenDataSegmentationListResourceModel build(List<PoGoldenDataSegmentationResourceModel> segmentationList) {
        return new PoGoldenDataSegmentationListResourceModel(segmentationList);
    }

    public List<PoGoldenDataSegmentationResourceModel> getAsinSegmentationResourceList() {
        return asinSegmentationResourceList;
    }

    public void setAsinSegmentationResourceList(List<PoGoldenDataSegmentationResourceModel> asinSegmentationResourceList) {
        this.asinSegmentationResourceList = asinSegmentationResourceList;
    }

}
