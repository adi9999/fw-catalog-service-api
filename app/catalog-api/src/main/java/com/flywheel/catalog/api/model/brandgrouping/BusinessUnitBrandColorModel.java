package com.flywheel.catalog.api.model.brandgrouping;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 *
 * @author nauzeb.akhtar
 */

public class BusinessUnitBrandColorModel extends AbstractModel {
    private BusinessUnitModel businessUnit;

    private SovBrandCountryModel sovBrandCountry;

    private String color;

    private Boolean active = Boolean.TRUE;

    @NotNull(message = "BusinessUnit is required")
    public BusinessUnitModel getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnitModel businessUnit) {
        this.businessUnit = businessUnit;
    }

    public SovBrandCountryModel getSovBrandCountry() {
        return sovBrandCountry;
    }

    public void setSovBrandCountry(SovBrandCountryModel sovBrandCountry) {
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
