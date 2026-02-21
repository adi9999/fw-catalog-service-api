package com.flywheel.catalog.resource.model.gaineranddrainer;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RetailGainerAndDrainerBySegmentResourceModel {

    private String segmentationValue;
    private List<RetailGainerAndDrainerResourceModel> gainers;
    private List<RetailGainerAndDrainerResourceModel> drainers;

    public String getSegmentationValue() {
        return segmentationValue;
    }

    public void setSegmentationValue(String segmentationValue) {
        this.segmentationValue = segmentationValue;
    }

    public List<RetailGainerAndDrainerResourceModel> getGainers() {
        return gainers;
    }

    public void setGainers(List<RetailGainerAndDrainerResourceModel> gainers) {
        this.gainers = gainers;
    }

    public List<RetailGainerAndDrainerResourceModel> getDrainers() {
        return drainers;
    }

    public void setDrainers(List<RetailGainerAndDrainerResourceModel> drainers) {
        this.drainers = drainers;
    }
}
