package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

public class CaseNotificationTypeModel extends AbstractModel {

    private String type;

    public CaseNotificationTypeModel(Long id, String type){
        this.setId(id);
        this.setType(type);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
