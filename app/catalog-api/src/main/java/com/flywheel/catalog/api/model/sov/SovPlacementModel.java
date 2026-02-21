package com.flywheel.catalog.api.model.sov;

import java.util.List;

public class SovPlacementModel {
    private Long retailerPlatformId;
    private String country;
    private List<FlaggedPlacement> placement;

    public SovPlacementModel() {
    }

    public SovPlacementModel(Long retailerPlatformId, String country,List<FlaggedPlacement> placement) {
        this.placement = placement;
        this.retailerPlatformId = retailerPlatformId;
        this.country = country;
    }

    public List<FlaggedPlacement> getPlacement() {
        return placement;
    }

    public void setPlacement(List<FlaggedPlacement> placement) {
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
