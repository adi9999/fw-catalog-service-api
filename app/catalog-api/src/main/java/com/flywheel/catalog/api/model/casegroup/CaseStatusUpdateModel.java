package com.flywheel.catalog.api.model.casegroup;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.commons.model.AbstractModel;

/**
 * @author nauzeb.akhtar
 */
public class CaseStatusUpdateModel extends AbstractModel {


    private BusinessUnitModel businessUnit;

    private Long baseLookUpId;

    private String emailAddress;

    public BusinessUnitModel getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnitModel businessUnit) {
        this.businessUnit = businessUnit;
    }

    public Long getBaseLookUpId() {
        return baseLookUpId;
    }

    public void setBaseLookUpId(Long baseLookUpId) {
        this.baseLookUpId = baseLookUpId;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }
}
