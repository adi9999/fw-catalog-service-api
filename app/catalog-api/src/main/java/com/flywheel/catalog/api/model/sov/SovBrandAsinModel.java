package com.flywheel.catalog.api.model.sov;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author akhawar
 */

public class SovBrandAsinModel  {

    private String brand;
    private List<Double> sharePercentages;
    private Double totalShare;
    private String colorCode;
    private List<SovAsinModel> asinData;
    private Map<String, SovAsinModel> getAsinLookup = new HashMap<>();
    private String groupName;
    private String groupColor;
    private Long groupId;
    private Long brandId;
    public SovBrandAsinModel() {

    }
    public SovBrandAsinModel(String brand,Long brandId,String Color,Long groupId, String groupName,int size) {
        this.brand=brand;
        this.brandId=brandId;
        this.colorCode=Color;
        this.groupId=groupId;
        this.groupName=groupName;
        this.sharePercentages = new ArrayList<>();
        int n = 1;
        while (n <= size) {
            this.sharePercentages.add(null);
            n++;
        }
        this.totalShare = 0.0;
    }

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

    public List<SovAsinModel> getAsinData() {
        return asinData;
    }

    public void setAsinData(List<SovAsinModel> asinData) {
        this.asinData = asinData;
    }

    public Map<String, SovAsinModel> getGetAsinLookup() {
        return getAsinLookup;
    }

    public void setGetAsinLookup(Map<String, SovAsinModel>getAsinLookup) {
        this.getAsinLookup = getAsinLookup;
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

    public Double getTotalShare() {
        return totalShare;
    }

    public void setTotalShare(Double totalShare) {
        this.totalShare = totalShare;
    }
}