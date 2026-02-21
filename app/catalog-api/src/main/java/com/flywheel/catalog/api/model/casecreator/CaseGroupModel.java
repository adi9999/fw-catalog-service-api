package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

import java.util.List;

/**
 * @author z.shahid
 *
 */
public class CaseGroupModel extends AbstractModel {

	private String group;

	private List<CaseTypeModel> caseTypes;

	private Boolean active = Boolean.TRUE;

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	public List<CaseTypeModel> getCaseTypes() {
		return caseTypes;
	}

	public void setCaseTypes(List<CaseTypeModel> caseTypes) {
		this.caseTypes = caseTypes;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

}
