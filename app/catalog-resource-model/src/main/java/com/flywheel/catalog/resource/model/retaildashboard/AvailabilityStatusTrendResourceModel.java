/**
 * 
 */
package com.flywheel.catalog.resource.model.retaildashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class AvailabilityStatusTrendResourceModel {

	private String download_date;

	private String status;

	private String asinCount;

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
