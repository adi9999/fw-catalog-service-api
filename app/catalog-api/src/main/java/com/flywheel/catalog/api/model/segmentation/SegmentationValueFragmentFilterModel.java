package com.flywheel.catalog.api.model.segmentation;

/**
 * @author oharoon
 */

public class SegmentationValueFragmentFilterModel
{
	private Long segmentationValueId;

    private String segmentationValue;
    
    public SegmentationValueFragmentFilterModel(){

    }

    public SegmentationValueFragmentFilterModel(String segmentationValue) {
        this.segmentationValue = segmentationValue;
    }

    public SegmentationValueFragmentFilterModel(Long segmentationValueId, String segmentationValue){
        this.segmentationValueId = segmentationValueId;
        this.segmentationValue = segmentationValue;
    }
    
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
