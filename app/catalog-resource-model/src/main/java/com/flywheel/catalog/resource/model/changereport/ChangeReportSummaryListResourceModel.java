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
public class ChangeReportSummaryListResourceModel {
	
	private List<ChangeReportSummaryResourceModel> changeReports;

	private ChangeReportSummaryListResourceModel(List<ChangeReportSummaryResourceModel> changeReports) {
		this.changeReports = changeReports;
	}

	@JsonProperty("changeReportSummaryData")
	public List<ChangeReportSummaryResourceModel> getChangeReports() {
		return changeReports;
	}

	public static ChangeReportSummaryListResourceModel build(List<ChangeReportSummaryResourceModel> changeReports) {
		ChangeReportSummaryListResourceModel ChangeReportListRM = new ChangeReportSummaryListResourceModel(changeReports);
		return ChangeReportListRM;
	}

}
