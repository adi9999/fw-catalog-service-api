package com.flywheel.catalog.api.model.casecreator;

import java.util.List;

/**
 * @author z.shahid
 *
 */
public class CaseCreatorModel {

	private Long caseGroupId;

	private String CaseGroup;

	private Long caseTypeId;

	private String caseType;

	private String contactUsLocation;

	private String contactUsLanguage;

	private String singleProductOnly;

	private Integer inputFieldCount;

	private List<CaseTypeInputFieldModel> inputFieldList;

	public Long getCaseGroupId() {
		return caseGroupId;
	}

	public void setCaseGroupId(Long caseGroupId) {
		this.caseGroupId = caseGroupId;
	}

	public String getCaseGroup() {
		return CaseGroup;
	}

	public void setCaseGroup(String caseGroup) {
		CaseGroup = caseGroup;
	}

	public Long getCaseTypeId() {
		return caseTypeId;
	}

	public void setCaseTypeId(Long caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	public String getCaseType() {
		return caseType;
	}

	public void setCaseType(String caseType) {
		this.caseType = caseType;
	}

	public String getContactUsLocation() {
		return contactUsLocation;
	}

	public void setContactUsLocation(String contactUsLocation) {
		this.contactUsLocation = contactUsLocation;
	}

	public String getContactUsLanguage() {
		return contactUsLanguage;
	}

	public void setContactUsLanguage(String contactUsLanguage) {
		this.contactUsLanguage = contactUsLanguage;
	}

	public String getSingleProductOnly() {
		return singleProductOnly;
	}

	public void setSingleProductOnly(String singleProductOnly) {
		this.singleProductOnly = singleProductOnly;
	}

	public Integer getInputFieldCount() {
		return inputFieldCount;
	}

	public void setInputFieldCount(Integer inputFieldCount) {
		this.inputFieldCount = inputFieldCount;
	}

	public List<CaseTypeInputFieldModel> getInputFieldList() {
		return inputFieldList;
	}

	public void setInputFieldList(List<CaseTypeInputFieldModel> inputFieldList) {
		this.inputFieldList = inputFieldList;
	}
}
