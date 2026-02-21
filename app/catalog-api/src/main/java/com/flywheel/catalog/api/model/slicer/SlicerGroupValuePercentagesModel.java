package com.flywheel.catalog.api.model.slicer;

import java.util.List;

/**
 * @author akhawar
 */

public class SlicerGroupValuePercentagesModel {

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
	private List<SlicerValuePercentageModel> data;

	public SlicerGroupValuePercentagesModel() {
	}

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

	public List<SlicerValuePercentageModel> getData() {
		return data;
	}

	public void setData(List<SlicerValuePercentageModel> data) {
		this.data = data;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}
	
}
