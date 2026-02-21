package com.flywheel.catalog.resource.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SovBrandAsinResourceModel {
    private String brand;
    private List<Double> sharePercentages;
    private String colorCode;
    private List<SovAsinResourceModel> asinData;
    private String groupName;
    private String groupColor;
    private Long groupId;
    private Long brandId;

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public List<Double> getSharePercentages() {
        return sharePercentages;
    }

    public void setSharePercentages(List<Double> sharePercentages) {
        this.sharePercentages = sharePercentages;
    }

    public String getColorCode() {
        return colorCode;
    }

    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }

    public List<SovAsinResourceModel> getAsinData() {
        return asinData;
    }

    public void setAsinData(List<SovAsinResourceModel> asinData) {
        this.asinData = asinData;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupColor() {
        return groupColor;
    }

    public void setGroupColor(String groupColor) {
        this.groupColor = groupColor;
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
