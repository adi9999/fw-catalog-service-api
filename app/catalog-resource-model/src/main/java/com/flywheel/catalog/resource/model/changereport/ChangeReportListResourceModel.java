package com.flywheel.catalog.resource.model.changereport;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author mhameed
 *
 */
public class ChangeReportListResourceModel {

	private List<ChangeReportResourceModel> changeReports;

	private ChangeReportListResourceModel(List<ChangeReportResourceModel> changeReports) {
		this.changeReports = changeReports;
	}

	@JsonProperty("changeReportData")
	public List<ChangeReportResourceModel> getChangeReports() {
		return changeReports;
	}

	public static ChangeReportListResourceModel build(List<ChangeReportResourceModel> changeReports) {
		ChangeReportListResourceModel ChangeReportListRM = new ChangeReportListResourceModel(changeReports);
		return ChangeReportListRM;
	}
}
