package com.flywheel.catalog.resource.model.casecreator;


import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CaseStatusUpdateResourceModel {

    private Long businessUnitId;

    private Long baseLookUpId;

    private String emailAddress;

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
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
