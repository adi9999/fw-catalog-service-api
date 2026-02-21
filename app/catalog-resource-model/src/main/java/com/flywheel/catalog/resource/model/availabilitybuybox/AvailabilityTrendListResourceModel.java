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
public class AvailabilityTrendListResourceModel {

	private List<AvailabilityTrendResourceModel> availabilityTrend;

	private AvailabilityTrendListResourceModel(List<AvailabilityTrendResourceModel> availabilityTrend) {
		this.availabilityTrend = availabilityTrend;
	}

	@JsonProperty("availabilityTrendData")
	public List<AvailabilityTrendResourceModel> getAvailabilityTrend() {
		return availabilityTrend;
	}

	public static AvailabilityTrendListResourceModel build(List<AvailabilityTrendResourceModel> availabilityTrend) {
		AvailabilityTrendListResourceModel listRM = new AvailabilityTrendListResourceModel(availabilityTrend);
		return listRM;
	}

}
