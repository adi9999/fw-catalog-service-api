/**
 * 
 */
package com.flywheel.catalog.api.model.retaildashboard;

/**
 * @author fmushtaq
 *
 */
public class AvailabilityStatusTrendModel {

	private String download_date;

	private String status;

	private String asinCount;

	public static AvailabilityStatusTrendModel build(String download_date, String status, String asinCount) {

		AvailabilityStatusTrendModel model = new AvailabilityStatusTrendModel();
		model.setDownload_date(download_date);
		model.setStatus(status);
		model.setAsinCount(asinCount);
		return model;
	}

	public String getDownload_date() {
		return download_date;
	}

	public void setDownload_date(String download_date) {
		this.download_date = download_date;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getAsinCount() {
		return asinCount;
	}

	public void setAsinCount(String asinCount) {
		this.asinCount = asinCount;
	}

}
