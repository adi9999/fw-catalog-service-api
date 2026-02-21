package com.flywheel.catalog.api.model.segmentation;

/**
 * @author akhawar
 */

public class SegmentationDetailFragmentModel {

	private Long id;

	private Long segmentationTypeId;

	private String segmentationLabel;

	private SegmentationValueFragmentModel segmentationValue;

	private Boolean active;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setSegmentationLabel(String segmentationLabel) {
		this.segmentationLabel = segmentationLabel;
	}

	public Long getSegmentationTypeId() {
		return segmentationTypeId;
	}

	public void setSegmentationTypeId(Long segmentationTypeId) {
		this.segmentationTypeId = segmentationTypeId;
	}

	public String getSegmentationLabel() {
		return segmentationLabel;
	}

    public SegmentationValueFragmentModel getSegmentationValue() {
        return segmentationValue;
    }

    public void setSegmentationValue(SegmentationValueFragmentModel segmentationValue) {
        this.segmentationValue = segmentationValue;
    }

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}
}
