package com.flywheel.catalog.api.model.casecreator;

public final class WflCase {

    final private Long caseLanguageDetailId;

    final private String asins;

    final private String caseType;

    final private String subject;

    final private String language;

    final private Long clientAccountOrganizationID;

    final private String clientAccountName;

    final private Long asinId;

    final private Long caseTypeId;

    public WflCase(Long caseLanguageDetailId, String asins, String caseType, String subject, String language, Long clientAccountOrganizationID, String clientAccountName, Long asinId, Long caseTypeId) {
        this.caseLanguageDetailId = caseLanguageDetailId;
        this.asins = asins;
        this.caseType = caseType;
        this.subject = subject;
        this.language = language;
        this.clientAccountOrganizationID = clientAccountOrganizationID;
        this.clientAccountName = clientAccountName;
        this.asinId = asinId;
        this.caseTypeId = caseTypeId;
    }

    public Long getCaseLanguageDetailId() {
        return caseLanguageDetailId;
    }


    public String getAsins() {
        return asins;
    }

    public String getCaseType() {
        return caseType;
    }

    public String getSubject() {
        return subject;
    }

    public Long getClientAccountOrganizationID() {
        return clientAccountOrganizationID;
    }

    public String getClientAccountName() {
        return clientAccountName;
    }

    public String getLanguage()
    {
        return language;
    }

    public Long getAsinId() {
        return asinId;
    }

    public Long getCaseTypeId() {
        return caseTypeId;
    }
}
