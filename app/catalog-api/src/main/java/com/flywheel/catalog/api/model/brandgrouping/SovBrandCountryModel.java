package com.flywheel.catalog.api.model.brandgrouping;

import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class SovBrandCountryModel extends AbstractModel {
    private String brand;
    private String country;
    private Boolean active = Boolean.TRUE;


    public SovBrandCountryModel() {
        super();
    }

    @NotNull(message = "Brand name is required")
    @Size.List({ @Size(min = 1, message = "Brand name is required"),
    @Size(max = 2000, message = "Brand name should not be more than 2000 characters long") })
    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    @NotNull(message = "Country name is required")
    @Size.List({ @Size(min = 1, message = "Country name is required"),
    @Size(max = 20, message = "Country name should not be more than 20 characters long") })
    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
