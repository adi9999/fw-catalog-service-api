/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportStatusModel {

	private String status;

	private Long statusCount;

	public static ChangeReportStatusModel buildStatus(Long statusCount, String status) {

		ChangeReportStatusModel model = new ChangeReportStatusModel();
		model.setStatusCount(statusCount);
		model.setStatus(status);

		return model;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Long getStatusCount() {
		return statusCount;
	}

	public void setStatusCount(Long statusCount) {
		this.statusCount = statusCount;
	}

}
