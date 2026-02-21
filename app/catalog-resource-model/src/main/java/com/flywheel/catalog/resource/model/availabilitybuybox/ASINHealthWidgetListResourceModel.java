/**
 * 
 */
package com.flywheel.catalog.resource.model.availabilitybuybox;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fmushtaq
 *
 */
public class ASINHealthWidgetListResourceModel {

	private List<ASINHealthWidgetResourceModel> healthWidget;

	private ASINHealthWidgetListResourceModel(List<ASINHealthWidgetResourceModel> healthWidget) {
		this.healthWidget = healthWidget;
	}

	@JsonProperty("asinHealthWidgetData")
	public List<ASINHealthWidgetResourceModel> getAvailabilityWidget() {
		return healthWidget;
	}

	public static ASINHealthWidgetListResourceModel build(List<ASINHealthWidgetResourceModel> healthWidget) {
		ASINHealthWidgetListResourceModel listRM = new ASINHealthWidgetListResourceModel(healthWidget);
		return listRM;
	}

}
