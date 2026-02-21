package com.flywheel.catalog.api.model.clipper;

import java.util.List;

public class ClipperGroupByTypeModel {

    private String brand;
    private List<ClipperVariatedGraphModel> data;

    public ClipperGroupByTypeModel() {
    }

    public ClipperGroupByTypeModel(String brand, List<ClipperVariatedGraphModel> data) {
        this.brand = brand;
        this.data = data;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public List<ClipperVariatedGraphModel> getData() {
        return data;
    }

    public void setData(List<ClipperVariatedGraphModel> data) {
        this.data = data;
    }
}
