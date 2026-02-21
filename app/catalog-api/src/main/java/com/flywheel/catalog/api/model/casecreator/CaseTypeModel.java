package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

import java.util.List;

/**
 * @author z.shahid
 *
 */
public class CaseTypeModel extends AbstractModel {

	private String type;

	private String location;

	private String language;

	private String singleProductOnly;

	private Boolean active = Boolean.TRUE;

	private List<CaseTypeInputFieldModel> caseTypeInputFields;

	public List<CaseTypeLocationModel> getCaseTypeLocations() {
		return caseTypeLocations;
	}

	public void setCaseTypeLocations(List<CaseTypeLocationModel> caseTypeLocations) {
		this.caseTypeLocations = caseTypeLocations;
	}

	private List<CaseTypeLocationModel> caseTypeLocations;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getSingleProductOnly() {
		return singleProductOnly;
	}

	public void setSingleProductOnly(String singleProductOnly) {
		this.singleProductOnly = singleProductOnly;
	}

	public List<CaseTypeInputFieldModel> getCaseTypeInputFields() {
		return caseTypeInputFields;
	}

	public void setCaseTypeInputFields(List<CaseTypeInputFieldModel> caseTypeInputFields) {
		this.caseTypeInputFields = caseTypeInputFields;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

}
