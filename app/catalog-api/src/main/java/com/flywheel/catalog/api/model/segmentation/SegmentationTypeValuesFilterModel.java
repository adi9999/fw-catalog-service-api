package com.flywheel.catalog.api.model.segmentation;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class SegmentationTypeValuesFilterModel
{
	private Long segmentationTypeId;

	private String segmentationTypeLabel;

	private String segmentationTypeName;

	private Integer orderNumber;

	private Boolean isPriorityAsinSegment;

	private List<SegmentationValueFragmentFilterModel> segmentationValues;

	public SegmentationTypeValuesFilterModel() {}

	public SegmentationTypeValuesFilterModel(Long segmentationTypeId,
											 String segmentationTypeLabel,
											 Integer orderNumber,
											 List<SegmentationValueFragmentFilterModel> segmentationValues) {

		this.segmentationTypeId = segmentationTypeId;
		this.segmentationTypeLabel = segmentationTypeLabel;
		this.orderNumber = orderNumber;
		this.segmentationValues = segmentationValues;
	}

	public SegmentationTypeValuesFilterModel(String segmentationTypeLabel, String segmentationTypeName, Integer orderNumber,
											 List<SegmentationValueFragmentFilterModel> segmentationValues) {

		this.segmentationTypeLabel = segmentationTypeLabel;
		this.segmentationTypeName = segmentationTypeName;
		this.orderNumber = orderNumber;
		this.segmentationValues = segmentationValues.stream()
				.sorted(Comparator.comparing(SegmentationValueFragmentFilterModel::getSegmentationValue))
				.collect(Collectors.toList());
	}

	public Long getSegmentationTypeId()
	{
		return segmentationTypeId;
	}

	public void setSegmentationTypeId(Long segmentationTypeId)
	{
		this.segmentationTypeId = segmentationTypeId;
	}

	public String getSegmentationTypeLabel()
	{
		return segmentationTypeLabel;
	}

	public void setSegmentationTypeLabel(String segmentationTypeLabel)
	{
		this.segmentationTypeLabel = segmentationTypeLabel;
	}

	public Integer getOrderNumber()
	{
		return orderNumber;
	}

	public void setOrderNumber(Integer orderNumber)
	{
		this.orderNumber = orderNumber;
	}

	public List<SegmentationValueFragmentFilterModel> getSegmentationValues()
	{
		return segmentationValues;
	}

	public void setSegmentationValues(List<SegmentationValueFragmentFilterModel> segmentationValues)
	{
		this.segmentationValues = segmentationValues;
	}

	public String getSegmentationTypeName() {
		return segmentationTypeName;
	}

	public void setSegmentationTypeName(String segmentationTypeName) {
		this.segmentationTypeName = segmentationTypeName;
	}

}