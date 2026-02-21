/**
 * 
 */
package com.flywheel.catalog.resource.model.retaildashboard;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fmushtaq
 *
 */
public class AvailabilityStatusTrendListResourceModel {

	private List<AvailabilityStatusTrendResourceModel> availabilityTrend;

	private AvailabilityStatusTrendListResourceModel(List<AvailabilityStatusTrendResourceModel> availabilityTrend) {
		this.availabilityTrend = availabilityTrend;
	}

	@JsonProperty("availabilityStatusTrendData")
	public List<AvailabilityStatusTrendResourceModel> getAvailabilityStatusTrend() {
		return availabilityTrend;
	}

	public static AvailabilityStatusTrendListResourceModel build(
			List<AvailabilityStatusTrendResourceModel> availabilityTrend) {
		AvailabilityStatusTrendListResourceModel listRM = new AvailabilityStatusTrendListResourceModel(
				availabilityTrend);
		return listRM;
	}

}
