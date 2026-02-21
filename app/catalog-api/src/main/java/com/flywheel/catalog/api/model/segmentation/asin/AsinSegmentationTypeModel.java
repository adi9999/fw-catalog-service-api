package com.flywheel.catalog.api.model.segmentation.asin;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationModel;

/**
 * @author akhawar
 */

public class AsinSegmentationTypeModel extends SegmentationModel {

	private Boolean needToggleSegment;
	
	public AsinSegmentationTypeModel() {
	}

	public AsinSegmentationTypeModel(BusinessUnitModel businessUnit, String segmentationLabel,
			String segmentationName) {
		super();
		this.setBusinessUnit(businessUnit);
		this.setSegmentationLabel(segmentationLabel);
		this.setSegmentationName(segmentationName);
	}

	public Boolean getNeedToggleSegment() {
		return needToggleSegment;
	}

	public void setNeedToggleSegment(Boolean needToggleSegment) {
		this.needToggleSegment = needToggleSegment;
	}

}
