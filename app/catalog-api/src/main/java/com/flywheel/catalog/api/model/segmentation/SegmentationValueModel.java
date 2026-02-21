/**
 * 
 */
package com.flywheel.catalog.api.model.segmentation;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import com.flywheel.commons.model.AbstractModel;

/**
 * @author fmushtaq
 *
 */
public abstract class SegmentationValueModel extends AbstractModel {

	private String segmentationValue;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	@NotNull(message = "Segmentation value is required")
	@Size.List({ @Size(min = 1, message = "Segmentation value is required"),
			@Size(max = 150, message = "Segmentation value should not be more than 150 characters long") })
	public String getSegmentationValue() {
		return segmentationValue;
	}

	public void setSegmentationValue(String segmentationValue) {
		this.segmentationValue = segmentationValue;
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

}
