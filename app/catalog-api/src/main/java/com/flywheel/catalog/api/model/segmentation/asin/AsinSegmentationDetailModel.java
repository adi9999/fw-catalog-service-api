package com.flywheel.catalog.api.model.segmentation.asin;

import javax.validation.constraints.NotNull;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.commons.model.AbstractModel;

/**
 * @author akhawar
 */

public class AsinSegmentationDetailModel extends AbstractModel {

	private AsinModel asin;

	private AsinSegmentationValueModel asinSegmentationValue;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	public AsinSegmentationDetailModel(){
		super();
	}

	public AsinSegmentationDetailModel(Long asinId, Long valueId){

		super();

		AsinModel asinModel = new AsinModel();
		asinModel.setId(asinId);

		AsinSegmentationValueModel asinSegmentationValueModel = new AsinSegmentationValueModel();
		asinSegmentationValueModel.setId(valueId);

		this.setAsin(asinModel);
		this.setAsinSegmentationValue(asinSegmentationValueModel);

	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public void setAsinSegmentationValue(AsinSegmentationValueModel asinSegmentationValue) {
		this.asinSegmentationValue = asinSegmentationValue;
	}

	@NotNull(message = "ASIN segmentation value is required")
	public AsinSegmentationValueModel getAsinSegmentationValue() {
		return asinSegmentationValue;
	}

	@NotNull(message = "ASIN is required")
	public AsinModel getAsin() {
		return asin;
	}

	public void setAsin(AsinModel asin) {
		this.asin = asin;
	}

	public Boolean getActive() {
		return active;
	}

	public Boolean getDeleted() {
		return deleted;
	}
}
