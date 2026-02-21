package com.flywheel.catalog.resource.model.sov;

import java.util.List;

public class GroupedBrandResourceModel {

    private String name;
    private String color;
    private Long groupId;
    private List<Double> groupSharePercentage;
    private List<SovBrandAsinResourceModel> brandSovData;

    public GroupedBrandResourceModel(String name, String color, List<Double> groupSharePercentage, List<SovBrandAsinResourceModel> brandSovData, Long groupId, Long brandId) {
        this.name = name;
        this.color = color;
        this.groupSharePercentage = groupSharePercentage;
        this.brandSovData = brandSovData;
        this.groupId = groupId;
    }

    public GroupedBrandResourceModel() {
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

    public List<SovBrandAsinResourceModel> getBrandSovData() {
        return brandSovData;
    }

    public void setBrandSovData(List<SovBrandAsinResourceModel> brandSovData) {
        this.brandSovData = brandSovData;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }
}
