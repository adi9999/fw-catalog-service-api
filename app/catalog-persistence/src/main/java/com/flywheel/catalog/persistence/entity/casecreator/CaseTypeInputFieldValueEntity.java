package com.flywheel.catalog.persistence.entity.casecreator;

import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.*;

/**
 * @author z.shahid
 *
 */
@Entity
@Table(name = "T_CASE_TYPE_INPUT_FIELDS_VALUES")
public class CaseTypeInputFieldValueEntity extends AbstractEntity {

	private CaseTypeInputFieldEntity caseTypeInputField;

	private CaseLanguageDetailEntity caseLanguageDetail;

	private String value;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "T_CASE_TYPE_INPUT_FIELDS_ID", foreignKey = @ForeignKey(name = "FK_CASE_INPUT_FIELD_VALUE_TO_CASE_INPUT_FIELD"))
	public CaseTypeInputFieldEntity getCaseTypeInputField() {
		return caseTypeInputField;
	}

	public void setCaseTypeInputField(CaseTypeInputFieldEntity caseTypeInputField) {
		this.caseTypeInputField = caseTypeInputField;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "T_CASE_LANGUAGE_DETAIL_ID", foreignKey = @ForeignKey(name = "FK_CASE_INPUT_FIELD_VALUE_TO_CASE_LANGUAGE_DETAIL"))
	public CaseLanguageDetailEntity getCaseLanguageDetail() {
		return caseLanguageDetail;
	}

	public void setCaseLanguageDetail(CaseLanguageDetailEntity caseLanguageDetail) {
		this.caseLanguageDetail = caseLanguageDetail;
	}

	@Column(name = "INPUT_FIELD_VALUE")
	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
