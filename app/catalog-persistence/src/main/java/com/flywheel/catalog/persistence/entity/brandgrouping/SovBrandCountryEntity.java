package com.flywheel.catalog.persistence.entity.brandgrouping;

import com.flywheel.commons.entity.AbstractEntity;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author mabdullahaziz
 */


@Entity
@Table(name = "DIM_SOV_BRAND_COUNTRY")
public class SovBrandCountryEntity extends AbstractEntity {

    private String brand;
    private String country;
    private Boolean active = Boolean.TRUE;


    @Column(name = "BRAND", length = 2000)
    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    @Column(name = "COUNTRY", length = 20)
    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Type(type = "numeric_boolean")
    @Column(name = "IS_ACTIVE", nullable = false, length = 1)
    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

}
