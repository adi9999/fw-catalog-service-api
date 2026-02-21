package com.flywheel.catalog.resource.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SearchQueryBrandGroupResourceModel {
    private Boolean active = Boolean.TRUE;
    private String color;
    private String groupName;
    private Long businessUnit;

    public SearchQueryBrandGroupResourceModel() {
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @NotNull(message = "Color name is required")
    @Size.List({ @Size(min = 1, message = "Color name is required"),
    @Size(max = 8, message = "Color name should not be more than 8 characters long") })
    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @NotNull(message = "Group name is required")
    @Size.List({ @Size(min = 1, message = "Group name is required"),
    @Size(max = 50, message = "Group name should not be more than 50 characters long") })
    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @NotNull(message = "BusinessUnit is required")
    public Long getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(Long businessUnit) {
        this.businessUnit = businessUnit;
    }

}
