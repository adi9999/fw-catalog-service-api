package com.flywheel.catalog.api.model.brandgrouping;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class SearchQueryBrandGroupModel extends AbstractModel {

    private Boolean active = Boolean.TRUE;
    private String color;
    private String groupName;
    private BusinessUnitModel businessUnit;

    public SearchQueryBrandGroupModel() {
        super();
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
    public BusinessUnitModel getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnitModel businessUnit) {
        this.businessUnit = businessUnit;
    }
}
