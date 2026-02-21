/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportUpdateDetailsResourceModel {
	
	private Long recordId;
	
	private String status;
	
	private String comments;

	public Long getRecordId() {
		return recordId;
	}

	public void setRecordId(Long recordId) {
		this.recordId = recordId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}
	
	

	

}
