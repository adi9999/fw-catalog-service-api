/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class ChangeReportMainDashboardResourceModel {
	
	private String group;

	private String changeTypeId;

	private String changeType;

	private String changeTypeCount;

	private String fwasin;

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	public String getChangeTypeId() {
		return changeTypeId;
	}

	public void setChangeTypeId(String changeTypeId) {
		this.changeTypeId = changeTypeId;
	}

	public String getChangeType() {
		return changeType;
	}

	public void setChangeType(String changeType) {
		this.changeType = changeType;
	}

	public String getChangeTypeCount() {
		return changeTypeCount;
	}

	public void setChangeTypeCount(String changeTypeCount) {
		this.changeTypeCount = changeTypeCount;
	}

	public String getFwasin() {
		return fwasin;
	}

	public void setFwasin(String fwasin) {
		this.fwasin = fwasin;
	}

}
