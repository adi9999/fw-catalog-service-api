/**
 * 
 */
package com.flywheel.catalog.resource.model.availabilitybuybox;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class ASINHealthWidgetResourceModel {

	private String health;

	private String health_percentage;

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
