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
public class ChangeReportStatusListResourceModel {
	
	private List<ChangeReportStatusResourceModel> changeReportStatus;

	private ChangeReportStatusListResourceModel(List<ChangeReportStatusResourceModel> changeReportStatus) {
		this.changeReportStatus = changeReportStatus;
	}

	@JsonProperty("changeReportStatusData")
	public List<ChangeReportStatusResourceModel> getChangeReportStatus() {
		return changeReportStatus;
	}

	public static ChangeReportStatusListResourceModel build(List<ChangeReportStatusResourceModel> changeReportStatus) {
		ChangeReportStatusListResourceModel crsListRM = new ChangeReportStatusListResourceModel(changeReportStatus);
		return crsListRM;
	}

}
