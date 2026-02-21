package com.flywheel.catalog.resource.model.changereport;

import java.util.List;

/**
 * @author mhameed
 *
 */
public class ChangeReportConfigListResourceModel {

	private List<ChangeReportConfigResourceModel> changeReportConfigs;

	private ChangeReportConfigListResourceModel(List<ChangeReportConfigResourceModel> changeReportConfigs) {
		this.changeReportConfigs = changeReportConfigs;
	}

	public List<ChangeReportConfigResourceModel> getChangeReportConfigs() {
		return changeReportConfigs;
	}

	public static ChangeReportConfigListResourceModel build(List<ChangeReportConfigResourceModel> changeReportConfigs) {
		ChangeReportConfigListResourceModel ChangeReportListRM = new ChangeReportConfigListResourceModel(
				changeReportConfigs);
		return ChangeReportListRM;
	}
}
