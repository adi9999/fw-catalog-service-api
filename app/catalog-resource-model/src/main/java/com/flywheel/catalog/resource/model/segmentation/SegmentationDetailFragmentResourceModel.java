package com.flywheel.catalog.resource.model.segmentation;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SegmentationDetailFragmentResourceModel {

	private Long id;

	private Long segmentationTypeId;

	private String segmentationLabel;

	private SegmentationValueFragmentResourceModel segmentationValue;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public void setSegmentationLabel(String segmentationLabel) {
		this.segmentationLabel = segmentationLabel;
	}

	public SegmentationValueFragmentResourceModel getSegmentationValue() {
		return segmentationValue;
	}

	public void setSegmentationValue(SegmentationValueFragmentResourceModel segmentationValue) {
		this.segmentationValue = segmentationValue;
	}
}
