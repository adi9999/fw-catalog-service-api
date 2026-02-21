package com.flywheel.catalog.persistence.entity.casecreator;

import java.util.List;

import javax.persistence.*;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author z.shahid
 *
 */
@Entity
@Table(name = "T_CASE_GROUP")
public class CaseGroupEntity extends AbstractEntity {

	private String group;

	private List<CaseTypeEntity> caseTypes;

	private Boolean active = Boolean.TRUE;

	@Column(name = "GROUP")
	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	@OneToMany(mappedBy = "caseGroup", fetch = FetchType.LAZY)
	public List<CaseTypeEntity> getCaseTypes() {
		return caseTypes;
	}

	public void setCaseTypes(List<CaseTypeEntity> caseTypes) {
		this.caseTypes = caseTypes;
	}

	@Column(name = "IS_ACTIVE")
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

}
