package com.flywheel.catalog.api.model.slicer;

import java.util.List;

/**
 * @author akhawar
 */

public class SlicerAggregateResponseModel {

    private List<String> dateKeys;
    private List<SlicerGroupValuePercentagesModel> slicerData;

    public List<String> getDateKeys() {
        return dateKeys;
    }

    public void setDateKeys(List<String> dateKeys) {
        this.dateKeys = dateKeys;
    }

    public List<SlicerGroupValuePercentagesModel> getSlicerData() {
        return slicerData;
    }

    public void setSlicerData(List<SlicerGroupValuePercentagesModel> slicerData) {
        this.slicerData = slicerData;
    }
}
