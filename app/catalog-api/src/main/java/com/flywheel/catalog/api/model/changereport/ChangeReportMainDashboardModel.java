/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportMainDashboardModel {
	
	public String group;

	public String changeTypeId;

	public String changeType;

	public String changeTypeCount;

	public String fwasin;

	public static ChangeReportMainDashboardModel buildDashboard(String group, String changeTypeId, String changeType,
			String changeTypeCount, String fwasin) {

		ChangeReportMainDashboardModel model = new ChangeReportMainDashboardModel();
		model.setGroup(group);
		model.setChangeTypeId(changeTypeId);
		model.setChangeType(changeType);
		model.setChangeTypeCount(changeTypeCount);
		model.setFwasin(fwasin);

		return model;
	}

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
