package com.flywheel.catalog.api.model.sov;

import java.util.Map;

public class UngroupedBrandsModel {
    private long id;
    private String brand;

    public UngroupedBrandsModel() { }

    public UngroupedBrandsModel(Map<String, Object> row) {
        this.id = (Long) row.getOrDefault("id", null);
        this.brand = (String) row.getOrDefault("brand", null);
    }

    public static UngroupedBrandsModel build(Map<String, Object> row) {
        return new UngroupedBrandsModel(row);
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
