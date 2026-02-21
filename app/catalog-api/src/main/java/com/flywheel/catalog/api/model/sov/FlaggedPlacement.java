package com.flywheel.catalog.api.model.sov;

public class FlaggedPlacement {
    private String placementLabel;
    private boolean isAsinSov;

    public String getPlacementLabel() {
        return placementLabel;
    }

    public void setPlacementLabel(String placementLabel) {
        this.placementLabel = placementLabel;
    }

    public boolean isAsinSov() {
        return isAsinSov;
    }

    public void setAsinSov(boolean asinSov) {
        isAsinSov = asinSov;
    }
}
