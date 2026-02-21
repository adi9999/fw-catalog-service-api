package com.flywheel.catalog.resource.model.sov;

import java.util.List;

public class PlacementResourceModel {
    private Long retailerPlatformId;
    private String country;
    private List<FlaggedPlacementResourceModel> placement;

    public PlacementResourceModel() {
    }

    public PlacementResourceModel(Long retailerPlatformId, String country,List<FlaggedPlacementResourceModel> placement) {
        this.placement = placement;
        this.retailerPlatformId = retailerPlatformId;
        this.country = country;
    }

    public List<FlaggedPlacementResourceModel> getPlacement() {
        return placement;
    }

    public void setPlacement(List<FlaggedPlacementResourceModel> placement) {
        this.placement = placement;
    }

    public Long getRetailerPlatformId() {
        return retailerPlatformId;
    }

    public void setRetailerPlatformId(Long retailerPlatformId) {
        this.retailerPlatformId = retailerPlatformId;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
