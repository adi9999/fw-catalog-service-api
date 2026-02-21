package com.flywheel.catalog.persistence.entity.casecreator;

import com.flywheel.catalog.persistence.entity.asin.AsinEntity;
import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.*;

/**
 * @author z.shahid
 *
 */
@Entity
@Table(name = "T_CASE_LANGUAGE_DETAIL")
public class CaseLanguageDetailEntity extends AbstractEntity {

	private Long clientAccountId;

	private Long businessUnitId;

	private CaseTypeEntity caseType;

	private String language;

	private String subject;

	@Column(name = "CLIENT_ACCOUNT_ID")
	public Long getClientAccountId() {
		return clientAccountId;
	}

	public void setClientAccountId(Long clientAccountId) {
		this.clientAccountId = clientAccountId;
	}

	@Column(name = "BUSINESS_UNIT_ID")
	public Long getBusinessUnitId() {
		return businessUnitId;
	}

	public void setBusinessUnitId(Long businessUnitId) {
		this.businessUnitId = businessUnitId;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CASE_TYPE_ID", foreignKey = @ForeignKey(name = "FK_CASE_LANGUAGE_TO_CASE_TYPE"))
	public CaseTypeEntity getCaseType() {
		return caseType;
	}

	public void setCaseType(CaseTypeEntity caseType) {
		this.caseType = caseType;
	}

	@Column(name = "LANGUAGE")
	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}
	@Column(name = "SUBJECT")
	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

}
