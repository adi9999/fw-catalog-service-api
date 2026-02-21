package com.flywheel.catalog.resource.model.poandinventorytracker;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.flywheel.catalog.resource.model.segmentation.SegmentationDetailFragmentResourceModel;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PoGridResourceModel {

    private List<PoGridFieldResourceModel> rowValue;

    private List<SegmentationDetailFragmentResourceModel> segmentationDetailFragments;

    public List<PoGridFieldResourceModel> getRowValue() {
        return rowValue;
    }

    public void setRowValue(List<PoGridFieldResourceModel> rowValue) {
        this.rowValue = rowValue;
    }

    public List<SegmentationDetailFragmentResourceModel> getSegmentationDetailFragments() {
        return segmentationDetailFragments;
    }

    public void setSegmentationDetailFragments(List<SegmentationDetailFragmentResourceModel> segmentationDetailFragments) {
        this.segmentationDetailFragments = segmentationDetailFragments;
    }
}
