/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportUpdateDetailsModel {

	private Long recordId;

	private Integer actionId;

	public Long getRecordId() {
		return recordId;
	}

	public void setRecordId(Long recordId) {
		this.recordId = recordId;
	}

	public Integer getActionId() {
		return actionId;
	}

	public void setActionId(Integer actionId) {
		this.actionId = actionId;
	}

}
