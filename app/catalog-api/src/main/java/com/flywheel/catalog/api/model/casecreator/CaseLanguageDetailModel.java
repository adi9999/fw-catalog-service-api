package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

/**
 * @author z.shahid
 *
 */
public class CaseLanguageDetailModel extends AbstractModel {

    private Long businessUnitId;

    private Long clientAccountId;

    private CaseTypeModel caseType;

    private String language;

    private String subject;

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public Long getClientAccountId() {
        return clientAccountId;
    }

    public void setClientAccountId(Long clientAccountId) {
        this.clientAccountId = clientAccountId;
    }

    public CaseTypeModel getCaseType() {
        return caseType;
    }

    public void setCaseType(CaseTypeModel caseType) {
        this.caseType = caseType;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

}
