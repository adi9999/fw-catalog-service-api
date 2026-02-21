package com.flywheel.catalog.api.model.segmentation;

/**
 * @author akhawar
 */
public class SegmentationValueFragmentModel {

    private Long segmentationValueId;

    private String segmentationValue;

    public SegmentationValueFragmentModel(){

    }

    public SegmentationValueFragmentModel(Long segmentationValueId, String segmentationValue){
        this.segmentationValueId = segmentationValueId;
        this.segmentationValue = segmentationValue;
    }

    public SegmentationValueFragmentModel(String segmentationValue) {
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

    @Override
    public int hashCode() {

        final int prime = 31;
        int result = 1;
        result = prime * result + ((segmentationValue == null) ? 0 : segmentationValue.hashCode());
        result = prime * result + ((segmentationValueId == null) ? 0 : segmentationValueId.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        SegmentationValueFragmentModel other = (SegmentationValueFragmentModel) obj;
        if (segmentationValue == null) {
            if (other.segmentationValue != null)
                return false;
        } else if (!segmentationValue.equals(other.segmentationValue))
            return false;
        if (segmentationValueId == null) {
            if (other.segmentationValueId != null)
                return false;
        } else if (!segmentationValueId.equals(other.segmentationValueId))
            return false;
        return true;
    }
}
