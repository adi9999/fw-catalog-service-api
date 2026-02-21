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
public class AvailabilityStatusPanelListResourceModel {
	
	private List<AvailabilityStatusPanelResourceModel> availabilityStatusPanel;

	private AvailabilityStatusPanelListResourceModel(List<AvailabilityStatusPanelResourceModel> availabilityTrend) {
		this.availabilityStatusPanel = availabilityTrend;
	}

	@JsonProperty("availabilityStatusPanelData")
	public List<AvailabilityStatusPanelResourceModel> getAvailabilityStatusPanel() {
		return availabilityStatusPanel;
	}

	public static AvailabilityStatusPanelListResourceModel build(List<AvailabilityStatusPanelResourceModel> availabilityWidget) {
		AvailabilityStatusPanelListResourceModel listRM = new AvailabilityStatusPanelListResourceModel(availabilityWidget);
		return listRM;
	}

}
