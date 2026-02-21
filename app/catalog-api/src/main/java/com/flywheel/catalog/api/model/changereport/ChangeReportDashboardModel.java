/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportDashboardModel {

	public String health;

	public String downloadDate;

	public String asinCount;

	public String fwasin;

	public static ChangeReportDashboardModel buildDashboard(String health, String downloadDate, String asinCount,
			String fwasin) {

		ChangeReportDashboardModel model = new ChangeReportDashboardModel();
		model.setHealth(health);
		model.setDownloadDate(downloadDate);
		model.setAsinCount(asinCount);
		model.setFwasin(fwasin);

		return model;
	}

	public String getHealth() {
		return health;
	}

	public void setHealth(String health) {
		this.health = health;
	}

	public String getDownloadDate() {
		return downloadDate;
	}

	public void setDownloadDate(String downloadDate) {
		this.downloadDate = downloadDate;
	}

	public String getAsinCount() {
		return asinCount;
	}

	public void setAsinCount(String asinCount) {
		this.asinCount = asinCount;
	}

	public String getFwasin() {
		return fwasin;
	}

	public void setFwasin(String fwasin) {
		this.fwasin = fwasin;
	}

}
