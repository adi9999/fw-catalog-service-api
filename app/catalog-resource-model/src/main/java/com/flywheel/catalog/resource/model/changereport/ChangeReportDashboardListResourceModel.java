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
public class ChangeReportDashboardListResourceModel {
	
	private List<ChangeReportDashboardResourceModel> crDashboard;

	private ChangeReportDashboardListResourceModel(List<ChangeReportDashboardResourceModel> crDashboard) {
		this.crDashboard = crDashboard;
	}

	@JsonProperty("changeReportDashboardData")
	public List<ChangeReportDashboardResourceModel> getChangeReportStatus() {
		return crDashboard;
	}

	public static ChangeReportDashboardListResourceModel build(List<ChangeReportDashboardResourceModel> crDashboard) {
		ChangeReportDashboardListResourceModel crdListRM = new ChangeReportDashboardListResourceModel(crDashboard);
		return crdListRM;
	}


}
