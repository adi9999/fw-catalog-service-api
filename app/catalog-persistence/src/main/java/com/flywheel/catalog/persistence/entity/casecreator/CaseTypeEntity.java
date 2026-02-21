package com.flywheel.catalog.persistence.entity.casecreator;

import java.util.List;

import javax.persistence.*;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author z.shahid
 *
 */
@Entity
@Table(name = "T_CASE_TYPE")
public class CaseTypeEntity extends AbstractEntity {

	private CaseGroupEntity caseGroup;

	private List<CaseTypeLocationEntity> caseTypeLocations;

	private String type;

	private String location;

	private String language;

	private String singleProductOnly;

	List<CaseTypeInputFieldEntity> caseTypeInputFields;

	private Boolean active = Boolean.TRUE;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CASE_GROUP_ID", foreignKey = @ForeignKey(name = "FK_CASE_TYPE_TO_CASE_GROUP"))
	public CaseGroupEntity getCaseGroup() {
		return caseGroup;
	}

	public void setCaseGroup(CaseGroupEntity caseGroup) {
		this.caseGroup = caseGroup;
	}

	@OneToMany(mappedBy = "caseType", fetch = FetchType.LAZY)
	public List<CaseTypeLocationEntity> getCaseTypeLocations() {
		return caseTypeLocations;
	}

	public void setCaseTypeLocations(List<CaseTypeLocationEntity> caseTypeLocations) {
		this.caseTypeLocations = caseTypeLocations;
	}

	@Column(name = "TYPE")
	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@Column(name = "LOCATION")
	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	@Column(name = "LANGUAGE")
	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	@Column(name = "SINGLE_PRODUCT_ONLY")
	public String getSingleProductOnly() {
		return singleProductOnly;
	}

	public void setSingleProductOnly(String singleProductOnly) {
		this.singleProductOnly = singleProductOnly;
	}

	@OneToMany(mappedBy = "caseType", fetch = FetchType.LAZY)
	public List<CaseTypeInputFieldEntity> getCaseTypeInputFields() {
		return caseTypeInputFields;
	}

	public void setCaseTypeInputFields(List<CaseTypeInputFieldEntity> caseTypeInputFields) {
		this.caseTypeInputFields = caseTypeInputFields;
	}

	@Column(name = "IS_ACTIVE")
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}
}
