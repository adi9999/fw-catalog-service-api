package com.flywheel.catalog.api.model.client;

import com.flywheel.commons.model.AbstractModel;

/**
 * @author akhawar
 */

public class DistributorViewLookupModel extends AbstractModel {

    private String distributorView;

    private Boolean deleted;

    public String getDistributorView() {
        return distributorView;
    }

    public void setDistributorView(String distributorView) {
        this.distributorView = distributorView;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
