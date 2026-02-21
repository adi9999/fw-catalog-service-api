package com.flywheel.catalog.persistence.entity.brandgrouping;


import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.commons.entity.AbstractEntity;
import org.hibernate.annotations.Type;

import javax.persistence.*;

/**
 *
 * @author nauzeb.akhtar
 */

@Entity
@Table(name = "T_BUSINESS_UNIT_BRAND_COLOR")
@NamedQueries({@NamedQuery(query = "Select b FROM BusinessUnitBrandColorEntity b where b.businessUnit.id =: buId and b.sovBrandCountry.id =: brandId", name = BusinessUnitBrandColorEntity.FIND_BY_BU_AND_BRAND_COUNTRY),
        @NamedQuery(query = "Select b FROM BusinessUnitBrandColorEntity b where b.businessUnit.id =: buId and b.color =: color", name = BusinessUnitBrandColorEntity.FIND_BY_BU_AND_COLOR)})
public class BusinessUnitBrandColorEntity extends AbstractEntity {

    private BusinessUnitEntity businessUnit;

    private SovBrandCountryEntity sovBrandCountry;

    private String color;

    private Boolean active = Boolean.TRUE;

    public static final String FIND_BY_BU_AND_BRAND_COUNTRY = "FIND_BY_BU_AND_BRAND_COUNTRY";

    public static final String FIND_BY_BU_AND_COLOR = "FIND_BY_BU_AND_COLOR";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_T_BUSINESS_UNIT_BRAND_COLOR_BUSINESS_UNIT"))
    public BusinessUnitEntity getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnitEntity businessUnit) {
        this.businessUnit = businessUnit;
    }

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "DIM_SOV_BRAND_COUNTRY_ID", nullable = true, foreignKey = @ForeignKey(name = "FK_T_BUSINESS_UNIT_BRAND_COLOR_DIM_SOV_BRAND_COUNTRY"))
    public SovBrandCountryEntity getSovBrandCountry() {
        return sovBrandCountry;
    }

    public void setSovBrandCountry(SovBrandCountryEntity sovBrandCountry) {
        this.sovBrandCountry = sovBrandCountry;
    }

    @Column(name = "COLOR", length = 8)
    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @Type(type = "yes_no")
    @Column(name = "IS_ACTIVE", nullable = false, length = 1)
    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
