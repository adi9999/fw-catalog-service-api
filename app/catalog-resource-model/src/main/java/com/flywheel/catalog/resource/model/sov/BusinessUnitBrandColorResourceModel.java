package com.flywheel.catalog.resource.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class BusinessUnitBrandColorResourceModel {

    private Long businessUnit;

    private Long sovBrandCountry;

    private String color;

    private Boolean active = Boolean.TRUE;

    @NotNull(message = "BusinessUnit is required")
    public Long getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(Long businessUnit) {
        this.businessUnit = businessUnit;
    }

    public Long getSovBrandCountry() {
        return sovBrandCountry;
    }

    public void setSovBrandCountry(Long sovBrandCountry) {
        this.sovBrandCountry = sovBrandCountry;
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

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
