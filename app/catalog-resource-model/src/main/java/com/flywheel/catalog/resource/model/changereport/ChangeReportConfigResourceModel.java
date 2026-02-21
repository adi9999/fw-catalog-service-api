package com.flywheel.catalog.resource.model.changereport;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author mhameed
 *
 */
@JsonInclude(Include.NON_NULL)
public class ChangeReportConfigResourceModel {

	private String id;

	private String priorityChange;

	private String priorityChangeGroup;

	private Boolean priority;

	private Integer priorityLevelId;

	private String priorityLevel;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPriorityChange() {
		return priorityChange;
	}

	public void setPriorityChange(String priorityChange) {
		this.priorityChange = priorityChange;
	}

	public String getPriorityChangeGroup() {
		return priorityChangeGroup;
	}

	public void setPriorityChangeGroup(String priorityChangeGroup) {
		this.priorityChangeGroup = priorityChangeGroup;
	}

	public Boolean getPriority() {
		return priority;
	}

	public void setPriority(Boolean priority) {
		this.priority = priority;
	}

	public Integer getPriorityLevelId() {
		return priorityLevelId;
	}

	public void setPriorityLevelId(Integer priorityLevelId) {
		this.priorityLevelId = priorityLevelId;
	}

	public String getPriorityLevel() {
		return priorityLevel;
	}

	public void setPriorityLevel(String priorityLevel) {
		this.priorityLevel = priorityLevel;
	}

}
