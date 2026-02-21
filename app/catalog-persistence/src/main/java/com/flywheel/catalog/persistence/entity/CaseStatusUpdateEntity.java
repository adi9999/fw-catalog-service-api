package com.flywheel.catalog.persistence.entity;

import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.catalog.persistence.entity.client.ClientAccountEntity;
import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.*;

/**
 * @author nauzeb.akhtar
 */

@Entity
@Table(name = "T_CASE_ADDITIONAL_EMAIL_SETTINGS")
@NamedQueries({@NamedQuery(query = "DELETE FROM CaseStatusUpdateEntity csue " +
        "WHERE csue.businessUnit.id=:businessUnitId", name = CaseStatusUpdateEntity.DELETE_EMAIL_SETTINGS_BY_BU),
        @NamedQuery(query = "SELECT csue FROM CaseStatusUpdateEntity csue " +
                "WHERE csue.businessUnit.id=:businessUnitId", name = CaseStatusUpdateEntity.GET_EMAIL_SETTINGS_BY_BU)})
public class CaseStatusUpdateEntity extends AbstractEntity {

    public static final String DELETE_EMAIL_SETTINGS_BY_BU = "DELETE_EMAIL_SETTINGS_BY_BU_CA";

    public static final String GET_EMAIL_SETTINGS_BY_BU = "GET_EMAIL_SETTINGS_BY_BU";

    private BusinessUnitEntity businessUnit;

    private Long baseLookUpId;

    private String emailAddress;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "T_CASE_Additional_Email_Settings_T_BUSINESS_UNIT_ID_FK"))
    public BusinessUnitEntity getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnitEntity businessUnit) {
        this.businessUnit = businessUnit;
    }

    @Column(name = "BASE_LOOKUP_ID")
    public Long getBaseLookUpId() {
        return baseLookUpId;
    }

    public void setBaseLookUpId(Long baseLookUpId) {
        this.baseLookUpId = baseLookUpId;
    }

    @Column(name = "EMAIL_ADDRESS")
    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }
}
