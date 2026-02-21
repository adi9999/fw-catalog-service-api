/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportActionModel {

	private Integer id;

	private String action;

	private String colorCode;

	public static ChangeReportActionModel build(Integer id, String action, String colorCode) {

		ChangeReportActionModel model = new ChangeReportActionModel();
		model.setId(id);
		model.setAction(action);
		model.setColorCode(colorCode);
		return model;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getColorCode() {
		return colorCode;
	}

	public void setColorCode(String colorCode) {
		this.colorCode = colorCode;
	}

}
