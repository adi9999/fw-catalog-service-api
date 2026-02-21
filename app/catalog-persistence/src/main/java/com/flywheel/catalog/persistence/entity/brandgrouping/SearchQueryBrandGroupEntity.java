package com.flywheel.catalog.persistence.entity.brandgrouping;

import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.commons.entity.AbstractEntity;
import org.hibernate.annotations.Type;

import javax.persistence.*;

/**
 * @author mabdullahaziz
 */

@Entity
@Table(name = "T_SEARCH_QUERY_BRAND_GROUP")
@NamedQueries({
        @NamedQuery(query = "Select s FROM SearchQueryBrandGroupEntity s where s.businessUnit.id =: buId and s.groupName =: gName", name = SearchQueryBrandGroupEntity.GROUP_BY_NAME_AND_BUSINESS_UNIT_ID),
        @NamedQuery(query = "Select s FROM SearchQueryBrandGroupEntity s where s.businessUnit.id =: buId and s.color =: color", name = SearchQueryBrandGroupEntity.GROUP_BY_COLOR_AND_BUSINESS_UNIT_ID),
        @NamedQuery(query = "Select s FROM SearchQueryBrandGroupEntity s where s.color =: color", name = SearchQueryBrandGroupEntity.GROUP_BY_COLOR),
})
public class SearchQueryBrandGroupEntity extends AbstractEntity {
    private Boolean active = Boolean.TRUE;
    private String color;
    private String groupName;
    private BusinessUnitEntity businessUnit;
    public static final String GROUP_BY_COLOR_AND_BUSINESS_UNIT_ID = "GROUP_BY_COLOR_AND_BUSINESS_UNIT_ID";
    public static final String GROUP_BY_COLOR = "GROUP_BY_COLOR";
    public static final String GROUP_BY_NAME_AND_BUSINESS_UNIT_ID = "GROUP_BY_NAME_AND_BUSINESS_UNIT_ID";

    @Column(name = "COLOR", length = 8)
    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @Column(name = "GROUP_NAME", length = 50)
    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_T_SEARCH_QUERY_BRAND_GROUP_BUSINESS_UNIT_USER_ID"))
    public BusinessUnitEntity getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnitEntity businessUnit) {
        this.businessUnit = businessUnit;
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
