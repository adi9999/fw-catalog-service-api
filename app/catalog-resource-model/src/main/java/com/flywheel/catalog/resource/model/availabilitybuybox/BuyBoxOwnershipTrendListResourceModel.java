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
public class BuyBoxOwnershipTrendListResourceModel {
	
	private List<BuyBoxOwnershipTrendResourceModel> ownershipTrend;

	private BuyBoxOwnershipTrendListResourceModel(List<BuyBoxOwnershipTrendResourceModel> ownershipTrend) {
		this.ownershipTrend = ownershipTrend;
	}

	@JsonProperty("buyBoxOwnershipTrendData")
	public List<BuyBoxOwnershipTrendResourceModel> getOwnershipTrend() {
		return ownershipTrend;
	}

	public static BuyBoxOwnershipTrendListResourceModel build(List<BuyBoxOwnershipTrendResourceModel> ownershipTrend) {
		BuyBoxOwnershipTrendListResourceModel listRM = new BuyBoxOwnershipTrendListResourceModel(ownershipTrend);
		return listRM;
	}

}
