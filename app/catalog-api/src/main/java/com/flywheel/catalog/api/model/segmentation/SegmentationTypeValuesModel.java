package com.flywheel.catalog.api.model.segmentation;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author akhawar
 */
public class SegmentationTypeValuesModel {

	private Long segmentationTypeId;

	private String segmentationTypeLabel;

	private String segmentationTypeName;

	private Integer orderNumber;

	private Boolean needToggleSegment;

	private Boolean hasUnsegmentedAsins;

	private List<SegmentationValueFragmentModel> segmentationValues;

	public SegmentationTypeValuesModel() {

	}

	public SegmentationTypeValuesModel(Long segmentationTypeId, String segmentationTypeLabel,
									   String segmentationTypeName, Integer orderNumber, List<SegmentationValueFragmentModel> segmentationValues) {

		this.segmentationTypeId = segmentationTypeId;
		this.segmentationTypeLabel = segmentationTypeLabel;
		this.segmentationTypeName = segmentationTypeName;
		this.orderNumber = orderNumber;
		this.segmentationValues = segmentationValues;

	}

	public SegmentationTypeValuesModel(String segmentationTypeLabel, String segmentationTypeName, Integer orderNumber,
									   List<SegmentationValueFragmentModel> segmentationValues) {

		this.segmentationTypeLabel = segmentationTypeLabel;
		this.segmentationTypeName = segmentationTypeName;
		this.orderNumber = orderNumber;
		this.segmentationValues = segmentationValues.stream().distinct()
				.sorted(Comparator.comparing(SegmentationValueFragmentModel::getSegmentationValue))
				.collect(Collectors.toList());
	}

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

	public List<SegmentationValueFragmentModel> getSegmentationValues() {
		return segmentationValues;
	}

	public void setSegmentationValues(List<SegmentationValueFragmentModel> segmentationValues) {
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