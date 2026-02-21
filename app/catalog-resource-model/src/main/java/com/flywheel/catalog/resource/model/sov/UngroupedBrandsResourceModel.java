package com.flywheel.catalog.resource.model.sov;

import java.util.Map;

public class UngroupedBrandsResourceModel {
    private long id;
    private String brand;

    public UngroupedBrandsResourceModel() { }

    public UngroupedBrandsResourceModel(Map<String, Object> row) {
        this.id = (Long) row.getOrDefault("id", null);
        this.brand = (String) row.getOrDefault("brand", null);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

}
