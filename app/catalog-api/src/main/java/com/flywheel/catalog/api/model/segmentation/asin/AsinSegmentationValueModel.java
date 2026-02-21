package com.flywheel.catalog.api.model.segmentation.asin;


import javax.validation.constraints.NotNull;

import com.flywheel.catalog.api.model.segmentation.SegmentationValueModel;

import java.math.BigInteger;

/**
 * @author akhawar
 */
public class AsinSegmentationValueModel extends SegmentationValueModel {

	private AsinSegmentationTypeModel asinSegmentation;

    @NotNull(message = "ASIN segmentation type is required")
	public AsinSegmentationTypeModel getAsinSegmentation() {
		return asinSegmentation;
	}

	public void setAsinSegmentation(AsinSegmentationTypeModel asinSegmentation) {
		this.asinSegmentation = asinSegmentation;
	}

	public AsinSegmentationValueModel(){

    }

    private AsinSegmentationValueModel(Object[] objects){
		if (objects.length == 3) {

			asinSegmentation = new AsinSegmentationTypeModel();
			asinSegmentation.setSegmentationLabel(objects[0].toString());
			asinSegmentation.setSegmentationName(objects[1].toString());
			if (objects[2] != null) {
				setSegmentationValue(objects[2].toString());
			}
		} else {

			asinSegmentation = new AsinSegmentationTypeModel();
			asinSegmentation.setId(((BigInteger) objects[0]).longValue());
			asinSegmentation.setSegmentationLabel((String) objects[1]);
			asinSegmentation.setSegmentationName((String) objects[2]);
			if (objects[3] != null)
				setId(((BigInteger) objects[3]).longValue());
			if (objects[4] != null)
				setSegmentationValue((String) objects[4]);
		}
    }

    public static AsinSegmentationValueModel build(Object[] objects){
	    return new AsinSegmentationValueModel(objects);
    }
}
