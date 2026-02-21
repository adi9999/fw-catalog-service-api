package com.flywheel.catalog.resource.model.sov;

public class FlaggedPlacementResourceModel {
    boolean isAsinSov;
    String placementLabel;

    public FlaggedPlacementResourceModel() {
    }
    public FlaggedPlacementResourceModel(boolean isAsinSov, String placement, String placementLabel) {
        this.isAsinSov = isAsinSov;
        this.placementLabel = placementLabel;
    }

    public boolean isAsinSov() {
        return isAsinSov;
    }

    public void setAsinSov(boolean asinSov) {
        isAsinSov = asinSov;
    }

    public String getPlacementLabel() {
        return placementLabel;
    }

    public void setPlacementLabel(String placementLabel) {
        this.placementLabel = placementLabel;
    }
}
