package com.flywheel.catalog.resource.model.segmentation.masterdata;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author z.shahid
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MasterDataSegmentationListResourceModel {

    private List<MasterDataSegmentationResourceModel> asinSegmentationResourceList;

    private MasterDataSegmentationListResourceModel(List<MasterDataSegmentationResourceModel> asinSegmentationResourceList) {
        this.asinSegmentationResourceList = asinSegmentationResourceList;
    }

    public static MasterDataSegmentationListResourceModel build(List<MasterDataSegmentationResourceModel> segmentationList) {
        return new MasterDataSegmentationListResourceModel(segmentationList);
    }

    public List<MasterDataSegmentationResourceModel> getAsinSegmentationResourceList() {
        return asinSegmentationResourceList;
    }

    public void setAsinSegmentationResourceList(List<MasterDataSegmentationResourceModel> asinSegmentationResourceList) {
        this.asinSegmentationResourceList = asinSegmentationResourceList;
    }

}
