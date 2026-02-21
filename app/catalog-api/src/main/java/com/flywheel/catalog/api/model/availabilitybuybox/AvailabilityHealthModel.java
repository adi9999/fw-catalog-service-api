/**
 * 
 */
package com.flywheel.catalog.api.model.availabilitybuybox;

/**
 * @author fmushtaq
 *
 */
public class AvailabilityHealthModel {

	private Integer id;

	private String health;

	public static AvailabilityHealthModel build(Integer id, String health) {

		AvailabilityHealthModel model = new AvailabilityHealthModel();
		model.setId(id);
		model.setHealth(health);
		return model;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getHealth() {
		return health;
	}

	public void setHealth(String health) {
		this.health = health;
	}

}
