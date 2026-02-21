package com.flywheel.catalog.resource.model.slicer;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SlicerAggregateResponseResourceModel {

    private List<String> dateKeys;
    private List<SlicerGroupValuePercentagesResourceModel> slicerData;

    public List<String> getDateKeys() {
        return dateKeys;
    }

    public void setDateKeys(List<String> dateKeys) {
        this.dateKeys = dateKeys;
    }

    public List<SlicerGroupValuePercentagesResourceModel> getSlicerData() {
        return slicerData;
    }

    public void setSlicerData(List<SlicerGroupValuePercentagesResourceModel> slicerData) {
        this.slicerData = slicerData;
    }
}
