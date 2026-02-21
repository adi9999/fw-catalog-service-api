package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

public class CaseFrequencyModel extends AbstractModel {

    private String frequency;

    public CaseFrequencyModel(Long id, String frequency){
        this.setId(id);
        this.setFrequency(frequency);
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }
}
