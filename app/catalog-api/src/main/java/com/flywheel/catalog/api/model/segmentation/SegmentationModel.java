package com.flywheel.catalog.api.model.segmentation;

import javax.validation.constraints.NotNull;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.commons.model.AbstractModel;

/**
 * @author fmushtaq
 *
 */
public abstract class SegmentationModel extends AbstractModel {

	private BusinessUnitModel businessUnit;

	private String segmentationLabel;

	private String segmentationName;

	private Boolean showFilter = Boolean.TRUE;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	private Boolean deleteable = Boolean.FALSE;

	@NotNull(message = "Segmentation label is required")
	public String getSegmentationLabel() {
		return segmentationLabel;
	}

	public void setSegmentationLabel(String segmentationLabel) {
		this.segmentationLabel = segmentationLabel;
	}

	@NotNull(message = "Business Unit is required")
	public BusinessUnitModel getBusinessUnit() {
		return businessUnit;
	}

	public void setBusinessUnit(BusinessUnitModel businessUnit) {
		this.businessUnit = businessUnit;
	}

	@NotNull(message = "Segmentation name is required")
	public String getSegmentationName() {
		return segmentationName;
	}

	public void setSegmentationName(String segmentationName) {
		this.segmentationName = segmentationName;
	}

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

	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public Boolean getDeleteable() {
		return deleteable;
	}

	public void setDeleteable(Boolean deleteable) {
		this.deleteable = deleteable;
	}

}
