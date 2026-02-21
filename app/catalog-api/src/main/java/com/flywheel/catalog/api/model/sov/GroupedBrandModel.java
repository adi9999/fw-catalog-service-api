package com.flywheel.catalog.api.model.sov;

import java.util.ArrayList;
import java.util.List;

public class GroupedBrandModel {
    private String name;
    private String color;
    private Long groupId;
    private Long brandId;
    private List<Double> groupSharePercentage;
    private List<SovBrandAsinModel> brandSovData;

    public GroupedBrandModel(String name, String color, List<Double> groupSharePercentage, Long groupId, Long brandId) {
        this.name = name;
        this.color = color;
        this.groupId = groupId;
        this.brandId = brandId;
        this.groupSharePercentage = groupSharePercentage;
    }

    public GroupedBrandModel() {
        this.name = "";
        this.color = "";
        this.groupId = -1L;
        this.brandId = -1L;
        this.groupSharePercentage = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public List<Double> getGroupSharePercentage() {
        return groupSharePercentage;
    }

    public void setGroupSharePercentage(List<Double> groupSharePercentage) {
        this.groupSharePercentage = groupSharePercentage;
    }

    public List<SovBrandAsinModel> getBrandSovData() {
        return brandSovData;
    }

    public void setBrandSovData(List<SovBrandAsinModel> brandSovData) {
        this.brandSovData = brandSovData;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }
}
