package com.flywheel.catalog.api.model.sov;

public class BrandGroupingModel {
    private String groupName;
    private String groupColor;
    private Long groupId;

    public BrandGroupingModel() {
    }

    public BrandGroupingModel(String groupName, String groupColor, Long groupId) {
        this.groupName = groupName;
        this.groupColor = groupColor;
        this.groupId = groupId;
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

}
