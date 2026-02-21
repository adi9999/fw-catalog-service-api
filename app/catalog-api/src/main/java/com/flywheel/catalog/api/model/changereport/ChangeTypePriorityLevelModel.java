/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeTypePriorityLevelModel {

	private Integer id;

	private String priority_level;

	public static ChangeTypePriorityLevelModel build(Integer id, String priority_level) {

		ChangeTypePriorityLevelModel model = new ChangeTypePriorityLevelModel();
		model.setId(id);
		model.setPriority_level(priority_level);
		return model;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getPriority_level() {
		return priority_level;
	}

	public void setPriority_level(String priority_level) {
		this.priority_level = priority_level;
	}

}
