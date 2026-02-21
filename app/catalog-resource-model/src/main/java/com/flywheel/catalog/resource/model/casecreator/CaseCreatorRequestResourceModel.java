package com.flywheel.catalog.resource.model.casecreator;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author z.shahid
 *
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CaseCreatorRequestResourceModel {

	Long caseTypeId;

	List<Long> asinIdList;

	Long businessUnitId;

	Long clientAccountId;

	String location;

	String caseLanguage;

	List<InputFieldResourceModel> inputFieldList;

	public Long getCaseTypeId() {
		return caseTypeId;
	}

	public void setCaseTypeId(Long caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	public List<Long> getAsinIdList() {
		return asinIdList;
	}

	public void setAsinIdList(List<Long> asinIdList) {
		this.asinIdList = asinIdList;
	}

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

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getCaseLanguage() {
		return caseLanguage;
	}

	public void setCaseLanguage(String caseLanguage) {
		this.caseLanguage = caseLanguage;
	}

	public List<InputFieldResourceModel> getInputFieldList() {
		return inputFieldList;
	}

	public void setInputFieldList(List<InputFieldResourceModel> inputFieldList) {
		this.inputFieldList = inputFieldList;
	}
}
