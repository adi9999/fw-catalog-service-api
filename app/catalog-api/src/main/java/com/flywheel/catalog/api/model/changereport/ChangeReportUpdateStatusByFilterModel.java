/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportUpdateStatusByFilterModel {

	private ChangeReportFilter filter;

	private Integer actionId;

	public ChangeReportFilter getFilter() {
		return filter;
	}

	public void setFilter(ChangeReportFilter filter) {
		this.filter = filter;
	}

	public Integer getActionId() {
		return actionId;
	}

	public void setActionId(Integer actionId) {
		this.actionId = actionId;
	}

}
