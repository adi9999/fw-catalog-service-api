package com.flywheel.catalog.persistence.entity.casecreator;

import javax.persistence.*;

import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeEntity;
import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author z.shahid
 *
 */
@Entity
@Table(name = "T_CASE_TYPE_INPUT_FIELDS")
public class CaseTypeInputFieldEntity extends AbstractEntity {

	private CaseTypeEntity caseType;

	private String label;

	private Boolean active = Boolean.TRUE;

	private Boolean optionalField = Boolean.FALSE;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CASE_TYPE_ID", foreignKey = @ForeignKey(name = "FK_CASE_TYPE_INPUT_FIELDS_TO_CASE_TYPE"))
	public CaseTypeEntity getCaseType() {
		return caseType;
	}

	public void setCaseType(CaseTypeEntity caseType) {
		this.caseType = caseType;
	}

	@Column(name = "LABEL")
	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	@Column(name = "IS_ACTIVE")
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	@Column(name = "IS_OPTIONAL_FIELD")
	public Boolean getOptionalField() {
		return optionalField;
	}

	public void setOptionalField(Boolean optionalField) {
		this.optionalField = optionalField;
	}
}
