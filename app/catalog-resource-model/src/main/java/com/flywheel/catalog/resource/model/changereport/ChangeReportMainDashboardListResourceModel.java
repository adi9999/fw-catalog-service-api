/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportMainDashboardListResourceModel {
	
	private List<ChangeReportMainDashboardResourceModel> crDashboard;

	private ChangeReportMainDashboardListResourceModel(List<ChangeReportMainDashboardResourceModel> crDashboard) {
		this.crDashboard = crDashboard;
	}

	@JsonProperty("changeReportMainDashboardData")
	public List<ChangeReportMainDashboardResourceModel> getChangeReportStatus() {
		return crDashboard;
	}

	public static ChangeReportMainDashboardListResourceModel build(List<ChangeReportMainDashboardResourceModel> crDashboard) {
		ChangeReportMainDashboardListResourceModel crdListRM = new ChangeReportMainDashboardListResourceModel(crDashboard);
		return crdListRM;
	}

}
