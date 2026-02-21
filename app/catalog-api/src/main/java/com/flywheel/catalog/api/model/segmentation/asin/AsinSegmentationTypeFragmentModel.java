package com.flywheel.catalog.api.model.segmentation.asin;

import java.math.BigInteger;

/**
 * @author akhawar
 */

public class AsinSegmentationTypeFragmentModel {

    private Long segmentationTypeId;
    private String segmentationName;
    private Boolean hasUnsegmentedAsins;

    public AsinSegmentationTypeFragmentModel(){

    }

    public AsinSegmentationTypeFragmentModel(String segmentationName, Boolean hasUnsegmentedAsins) {
        this.segmentationName = segmentationName;
        this.hasUnsegmentedAsins = hasUnsegmentedAsins;
    }

    private AsinSegmentationTypeFragmentModel(Object[] objects){
        this.segmentationTypeId = ((BigInteger) objects[0]).longValue();
        this.segmentationName = (String) objects[1];
        this.hasUnsegmentedAsins = objects[2].equals(BigInteger.ONE);
    }

    public static AsinSegmentationTypeFragmentModel build(Object[] objects){
        return new AsinSegmentationTypeFragmentModel(objects);
    }

    public Long getSegmentationTypeId() {
        return segmentationTypeId;
    }

    public void setSegmentationTypeId(Long segmentationTypeId) {
        this.segmentationTypeId = segmentationTypeId;
    }

    public String getSegmentationName() {
        return segmentationName;
    }

    public void setSegmentationName(String segmentationName) {
        this.segmentationName = segmentationName;
    }

    public Boolean getHasUnsegmentedAsins() {
        return hasUnsegmentedAsins;
    }

    public void setHasUnsegmentedAsins(Boolean hasUnsegmentedAsins) {
        this.hasUnsegmentedAsins = hasUnsegmentedAsins;
    }
}
