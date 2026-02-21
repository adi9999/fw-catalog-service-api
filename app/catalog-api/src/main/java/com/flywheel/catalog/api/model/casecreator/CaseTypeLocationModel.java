package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;


/**
 * @author z.shahid
 *
 */
public class CaseTypeLocationModel extends AbstractModel {

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    private String location;

    private String region;

}
