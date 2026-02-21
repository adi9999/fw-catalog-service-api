package com.flywheel.catalog.api.model.sync;


public class LegacyBusinessUnitModel {
    private Long businessUnitId;
    private String centralBusinessUnitId;
    private String centralOrganizationId;
    private Long clientAccountId;
    private String domain;
    private String region;

    public LegacyBusinessUnitModel() {
    }

    public LegacyBusinessUnitModel(Long businessUnitId, String centralBusinessUnitId, String centralOrganizationId, Long clientAccountId, String domain, String region) {
        this.businessUnitId = businessUnitId;
        this.centralBusinessUnitId = centralBusinessUnitId;
        this.centralOrganizationId = centralOrganizationId;
        this.clientAccountId = clientAccountId;
        this.domain = domain;
        this.region = region;
    }

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public String getCentralBusinessUnitId() {
        return centralBusinessUnitId;
    }

    public String getCentralOrganizationId() {
        return centralOrganizationId;
    }

    public Long getClientAccountId() {
        return clientAccountId;
    }

    public String getDomain() {
        return domain;
    }

    public String getRegion() {
        return region;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public void setCentralBusinessUnitId(String centralBusinessUnitId) {
        this.centralBusinessUnitId = centralBusinessUnitId;
    }

    public void setCentralOrganizationId(String centralOrganizationId) {
        this.centralOrganizationId = centralOrganizationId;
    }

    public void setClientAccountId(Long clientAccountId) {
        this.clientAccountId = clientAccountId;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public void setRegion(String region) {
        this.region = region;
    }
}
