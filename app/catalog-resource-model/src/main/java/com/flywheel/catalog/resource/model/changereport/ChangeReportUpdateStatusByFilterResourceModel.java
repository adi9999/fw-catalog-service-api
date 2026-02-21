/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class ChangeReportUpdateStatusByFilterResourceModel {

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
