package com.flywheel.catalog.resource.model.slicer;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SlicerGroupValuePercentagesResourceModel {

	private Long segmentationValueId;
	private String segmentationValue;
	public Long getBusinessUnitId() {
		return businessUnitId;
	}

	public void setBusinessUnitId(Long businessUnitId) {
		this.businessUnitId = businessUnitId;
	}

	private Long businessUnitId;

	public String getBusinessUnitName() {
		return businessUnitName;
	}

	public void setBusinessUnitName(String businessUnitName) {
		this.businessUnitName = businessUnitName;
	}

	private String businessUnitName;
	private String distributorView;
	private String asin;
	private List<SlicerValuePercentageResourceModel> data;

	public Long getSegmentationValueId() {
		return segmentationValueId;
	}

	public void setSegmentationValueId(Long segmentationValueId) {
		this.segmentationValueId = segmentationValueId;
	}

	public String getSegmentationValue() {
		return segmentationValue;
	}

	public void setSegmentationValue(String segmentationValue) {
		this.segmentationValue = segmentationValue;
	}

	public String getDistributorView() {
		return distributorView;
	}

	public void setDistributorView(String distributorView) {
		this.distributorView = distributorView;
	}

	public List<SlicerValuePercentageResourceModel> getData() {
		return data;
	}

	public void setData(List<SlicerValuePercentageResourceModel> data) {
		this.data = data;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}
}
