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
public class ChangeReportDetailChartListResourceModel {
	
	private List<ChangeReportDetailChartResourceModel> changeReportDetailChart;

	private ChangeReportDetailChartListResourceModel(List<ChangeReportDetailChartResourceModel> changeReportDetailChart) {
		this.changeReportDetailChart = changeReportDetailChart;
	}

	@JsonProperty("changeReportDetailChartData")
	public List<ChangeReportDetailChartResourceModel> getChangeReportDetailChart() {
		return changeReportDetailChart;
	}

	public static ChangeReportDetailChartListResourceModel build(List<ChangeReportDetailChartResourceModel> changeReportStatus) {
		ChangeReportDetailChartListResourceModel crsListRM = new ChangeReportDetailChartListResourceModel(changeReportStatus);
		return crsListRM;
	}

}
