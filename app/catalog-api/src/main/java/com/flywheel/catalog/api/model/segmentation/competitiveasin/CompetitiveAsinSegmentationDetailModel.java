package com.flywheel.catalog.api.model.segmentation.competitiveasin;

import javax.validation.constraints.NotNull;

import com.flywheel.catalog.api.model.competitiveasin.CompetitiveAsinModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.commons.model.AbstractModel;

public class CompetitiveAsinSegmentationDetailModel extends AbstractModel {

	private CompetitiveAsinModel competitiveAsin;

	private AsinSegmentationValueModel asinSegmentationValue;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	public CompetitiveAsinSegmentationDetailModel() {
		super();
	}

	public CompetitiveAsinSegmentationDetailModel(Long asinId, Long valueId) {

		super();

		CompetitiveAsinModel competitiveAsinModel = new CompetitiveAsinModel();
		competitiveAsinModel.setId(asinId);

		AsinSegmentationValueModel asinSegmentationValueModel = new AsinSegmentationValueModel();
		asinSegmentationValueModel.setId(valueId);

		this.setCompetitiveAsin(competitiveAsinModel);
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
	public CompetitiveAsinModel getCompetitiveAsin() {
		return competitiveAsin;
	}

	public void setCompetitiveAsin(CompetitiveAsinModel competitiveAsin) {
		this.competitiveAsin = competitiveAsin;
	}

	public Boolean getActive() {
		return active;
	}

	public Boolean getDeleted() {
		return deleted;
	}
}
