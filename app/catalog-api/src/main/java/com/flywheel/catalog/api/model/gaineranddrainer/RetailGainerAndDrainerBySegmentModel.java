package com.flywheel.catalog.api.model.gaineranddrainer;

import java.util.List;

/**
 * @author akhawar
 */

public class RetailGainerAndDrainerBySegmentModel {

    private String segmentationValue;
    private List<RetailGainerAndDrainerModel> gainers;
    private List<RetailGainerAndDrainerModel> drainers;

    public RetailGainerAndDrainerBySegmentModel(){

    }

    public RetailGainerAndDrainerBySegmentModel(String segmentationValue,
                                                List<RetailGainerAndDrainerModel> gainers,
                                                List<RetailGainerAndDrainerModel> drainers){
        this.segmentationValue = segmentationValue;
        this.gainers = gainers;
        this.drainers = drainers;
    }

    public String getSegmentationValue() {
        return segmentationValue;
    }

    public void setSegmentationValue(String segmentationValue) {
        this.segmentationValue = segmentationValue;
    }

    public List<RetailGainerAndDrainerModel> getGainers() {
        return gainers;
    }

    public void setGainers(List<RetailGainerAndDrainerModel> gainers) {
        this.gainers = gainers;
    }

    public List<RetailGainerAndDrainerModel> getDrainers() {
        return drainers;
    }

    public void setDrainers(List<RetailGainerAndDrainerModel> drainers) {
        this.drainers = drainers;
    }
}
