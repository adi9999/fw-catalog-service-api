package com.flywheel.catalog.persistence.entity.casecreator;

import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.*;

/**
 * @author madeel
 *
 */
@Entity
@Table(name = "T_CASE_TYPE_LOCATION")
public class CaseTypeLocationEntity extends AbstractEntity {


    private CaseTypeEntity caseType;

    private String location;

    private String region;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CASE_TYPE_ID", foreignKey = @ForeignKey(name = "FK_CASE_TYPE_LOCATION_TO_CASE_TYPE"))
    public CaseTypeEntity getCaseType() {
        return caseType;
    }

    public void setCaseType(CaseTypeEntity caseType) {
        this.caseType = caseType;
    }

    @Column(name = "REGION")
    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    @Column(name = "LOCATION")
    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

}
