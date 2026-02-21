package com.flywheel.catalog.api.model.changereport;

/**
 * @author mhameed
 *
 */
public class ChangeReportConfigModel {

	private String id;

	private String priorityChange;

	private String priorityChangeGroup;

	private Boolean priority;

	private Integer priorityLevelId;

	private String priorityLevel;

	public static ChangeReportConfigModel build(String id, String priorityChange, String priorityChangeGroup,
			Boolean priority, Integer priorityLevelId, String priorityLevel) {

		ChangeReportConfigModel model = new ChangeReportConfigModel();
		model.setId(id);
		model.setPriorityChange(priorityChange);
		model.setPriorityChangeGroup(priorityChangeGroup);
		model.setPriority(priority);
		model.setPriorityLevelId(priorityLevelId);
		model.setPriorityLevel(priorityLevel);
		return model;
	}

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
