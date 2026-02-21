package com.flywheel.catalog.api.model.sov;

import java.util.List;

/**
 * @author akhawar
 */
public class SovAsinShareResponseModel {

    private SovModel brandSov;
    private SovModelAsinShare asinSov;
    private List<SovTabularModel> placementTabularData;

    public SovAsinShareResponseModel() { }

    public SovAsinShareResponseModel(final SovModel brandSov,
                                     final SovModelAsinShare asinSov,
                                     final List<SovTabularModel> placementTabularData) {
        this.brandSov = brandSov;
        this.asinSov = asinSov;
        this.placementTabularData = placementTabularData;
    }

    public SovModel getBrandSov() {
        return brandSov;
    }

    public void setBrandSov(SovModel brandSov) {
        this.brandSov = brandSov;
    }

    public SovModelAsinShare getAsinSov() {
        return asinSov;
    }

    public void setAsinSov(SovModelAsinShare asinSov) {
        this.asinSov = asinSov;
    }

    public List<SovTabularModel> getPlacementTabularData() {
        return placementTabularData;
    }

    public void setPlacementTabularData(List<SovTabularModel> placementTabularData) {
        this.placementTabularData = placementTabularData;
    }
}
