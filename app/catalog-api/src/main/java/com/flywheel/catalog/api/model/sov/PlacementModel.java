package com.flywheel.catalog.api.model.sov;

import java.util.Map;

public class PlacementModel {
    private String country;
    private Long retailerPlatformId;
    private FlaggedPlacement flaggedPlacement;

    public PlacementModel() {
    }

    public PlacementModel(Map<String, Object> row) {
        this.country = (String) row.getOrDefault("country", null);
        flaggedPlacement = new FlaggedPlacement();
        this.retailerPlatformId = (Long) row.getOrDefault("retailer_platform_id", null);
        this.flaggedPlacement.setPlacementLabel((String) row.getOrDefault("placement_label", ""));
        this.flaggedPlacement.setAsinSov((boolean)row.getOrDefault("is_asin_sov", false));
    }

    public static PlacementModel build(Map<String, Object> row) {
        return new PlacementModel(row);
    }

    public FlaggedPlacement getFlaggedPlacement() {
        return flaggedPlacement;
    }

    public void setFlaggedPlacement(FlaggedPlacement flaggedPlacement) {
        this.flaggedPlacement = flaggedPlacement;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Long getRetailerPlatformId() {
        return retailerPlatformId;
    }

    public void setRetailerPlatformId(Long retailerPlatformId) {
        this.retailerPlatformId = retailerPlatformId;
    }
}
