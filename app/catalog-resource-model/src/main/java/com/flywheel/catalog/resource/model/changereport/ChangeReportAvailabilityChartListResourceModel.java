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
public class ChangeReportAvailabilityChartListResourceModel {

	private List<ChangeReportAvailabilityChartResourceModel> changeReportChart;

	private ChangeReportAvailabilityChartListResourceModel(
			List<ChangeReportAvailabilityChartResourceModel> changeReportChart) {
		this.changeReportChart = changeReportChart;
	}

	@JsonProperty("standardizedAvailabilityChartData")
	public List<ChangeReportAvailabilityChartResourceModel> getChangeReportStandardizedAvailabilityChart() {
		return changeReportChart;
	}

	public static ChangeReportAvailabilityChartListResourceModel build(
			List<ChangeReportAvailabilityChartResourceModel> changeReportChart) {
		ChangeReportAvailabilityChartListResourceModel crsListRM = new ChangeReportAvailabilityChartListResourceModel(
				changeReportChart);
		return crsListRM;
	}

}
