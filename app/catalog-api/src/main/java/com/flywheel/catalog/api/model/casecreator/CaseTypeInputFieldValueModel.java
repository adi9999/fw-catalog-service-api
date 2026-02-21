package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

/**
 * @author z.shahid
 *
 */
public class CaseTypeInputFieldValueModel extends AbstractModel {

    private CaseTypeInputFieldModel caseTypeInputField;

    private CaseLanguageDetailModel caseLanguageDetail;

    private String value;

    public CaseTypeInputFieldModel getCaseTypeInputField() {
        return caseTypeInputField;
    }

    public void setCaseTypeInputField(CaseTypeInputFieldModel caseTypeInputField) {
        this.caseTypeInputField = caseTypeInputField;
    }

    public CaseLanguageDetailModel getCaseLanguageDetail() {
        return caseLanguageDetail;
    }

    public void setCaseLanguageDetail(CaseLanguageDetailModel caseLanguageDetail) {
        this.caseLanguageDetail = caseLanguageDetail;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
