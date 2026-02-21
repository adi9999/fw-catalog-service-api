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
public class AvailabilityWidgetListResourceModel {

	private List<AvailabilityWidgetResourceModel> availabilityWidget;

	private AvailabilityWidgetListResourceModel(List<AvailabilityWidgetResourceModel> availabilityWidget) {
		this.availabilityWidget = availabilityWidget;
	}

	@JsonProperty("availabilityWidgetData")
	public List<AvailabilityWidgetResourceModel> getAvailabilityWidget() {
		return availabilityWidget;
	}

	public static AvailabilityWidgetListResourceModel build(List<AvailabilityWidgetResourceModel> availabilityWidget) {
		AvailabilityWidgetListResourceModel listRM = new AvailabilityWidgetListResourceModel(availabilityWidget);
		return listRM;
	}
	
}
