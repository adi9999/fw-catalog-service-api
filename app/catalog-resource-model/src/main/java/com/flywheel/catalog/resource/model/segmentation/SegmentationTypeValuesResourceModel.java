package com.flywheel.catalog.resource.model.segmentation;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SegmentationTypeValuesResourceModel {

	private Long segmentationTypeId;

	private String segmentationTypeLabel;

	private String segmentationTypeName;

	private Integer orderNumber;

	private Boolean needToggleSegment;

	private Boolean hasUnsegmentedAsins;

	private List<SegmentationValueFragmentResourceModel> segmentationValues;

	public Long getSegmentationTypeId() {
		return segmentationTypeId;
	}

	public void setSegmentationTypeId(Long segmentationTypeId) {
		this.segmentationTypeId = segmentationTypeId;
	}

	public String getSegmentationTypeLabel() {
		return segmentationTypeLabel;
	}

	public void setSegmentationTypeLabel(String segmentationTypeLabel) {
		this.segmentationTypeLabel = segmentationTypeLabel;
	}

	public Integer getOrderNumber() {
		return orderNumber;
	}

	public void setOrderNumber(Integer orderNumber) {
		this.orderNumber = orderNumber;
	}

	public Boolean getNeedToggleSegment() {
		return needToggleSegment;
	}

	public void setNeedToggleSegment(Boolean needToggleSegment) {
		this.needToggleSegment = needToggleSegment;
	}

	public List<SegmentationValueFragmentResourceModel> getSegmentationValues() {
		return segmentationValues;
	}

	public void setSegmentationValues(List<SegmentationValueFragmentResourceModel> segmentationValues) {
		this.segmentationValues = segmentationValues;
	}

	public String getSegmentationTypeName() {
		return segmentationTypeName;
	}

	public void setSegmentationTypeName(String segmentationTypeName) {
		this.segmentationTypeName = segmentationTypeName;
	}

	public Boolean getHasUnsegmentedAsins() {
		return hasUnsegmentedAsins;
	}

	public void setHasUnsegmentedAsins(Boolean hasUnsegmentedAsins) {
		this.hasUnsegmentedAsins = hasUnsegmentedAsins;
	}

}
