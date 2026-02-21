package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationTypeResourceModel {

	private Long id;

	private Long businessUnitId;

	private String segmentationLabel;

	private String segmentationName;

	private Boolean showFilter = Boolean.TRUE;

	private Boolean active = Boolean.TRUE;

	private Boolean deleteable = Boolean.TRUE;

	private Boolean deleted;

	private Boolean needToggleSegment;

	public Boolean getShowFilter() {
		return showFilter;
	}

	public void setShowFilter(Boolean showFilter) {
		this.showFilter = showFilter;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public Boolean getDeleteable() {
		return deleteable;
	}

	public void setDeleteable(Boolean deleteable) {
		this.deleteable = deleteable;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getBusinessUnitId() {
		return businessUnitId;
	}

	public void setBusinessUnitId(Long businessUnitId) {
		this.businessUnitId = businessUnitId;
	}

	public String getSegmentationLabel() {
		return segmentationLabel;
	}

	public void setSegmentationLabel(String segmentationLabel) {
		this.segmentationLabel = segmentationLabel;
	}

	public String getSegmentationName() {
		return segmentationName;
	}

	public void setSegmentationName(String segmentationName) {
		this.segmentationName = segmentationName;
	}

	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public Boolean getNeedToggleSegment() {
		return needToggleSegment;
	}

	public void setNeedToggleSegment(Boolean needToggleSegment) {
		this.needToggleSegment = needToggleSegment;
	}

}
