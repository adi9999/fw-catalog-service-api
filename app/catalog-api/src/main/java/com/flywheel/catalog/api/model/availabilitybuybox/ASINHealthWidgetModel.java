/**
 * 
 */
package com.flywheel.catalog.api.model.availabilitybuybox;

/**
 * @author fmushtaq
 *
 */
public class ASINHealthWidgetModel {

	private String health;

	private String health_percentage;

	public static ASINHealthWidgetModel build(String health, String health_percentage) {

		ASINHealthWidgetModel model = new ASINHealthWidgetModel();
		model.setHealth(health);
		model.setHealth_percentage(health_percentage);

		return model;
	}

	public String getHealth() {
		return health;
	}

	public void setHealth(String health) {
		this.health = health;
	}

	public String getHealth_percentage() {
		return health_percentage;
	}

	public void setHealth_percentage(String health_percentage) {
		this.health_percentage = health_percentage;
	}

}
