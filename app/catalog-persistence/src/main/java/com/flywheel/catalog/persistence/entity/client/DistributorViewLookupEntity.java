package com.flywheel.catalog.persistence.entity.client;

import com.flywheel.commons.entity.AbstractEntity;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author akhawar
 */

@Entity
@Table(name = "T_DISTRIBUTOR_VIEW_LOOKUP")
public class DistributorViewLookupEntity extends AbstractEntity {

    private String distributorView;

    private Boolean deleted;

    @Column(name = "DISTRIBUTOR_VIEW", nullable = false, length = 100)
    public String getDistributorView() {
        return distributorView;
    }

    public void setDistributorView(String distributorView) {
        this.distributorView = distributorView;
    }

    @Type(type = "yes_no")
    @Column(name = "IS_DELETED", nullable = false, length = 1)
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}