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
public class BuyBoxOwnershipWidgetListResourceModel {
	
	private List<BuyBoxOwnershipWidgetResourceModel> ownershipWidget;

	private BuyBoxOwnershipWidgetListResourceModel(List<BuyBoxOwnershipWidgetResourceModel> ownershipWidget) {
		this.ownershipWidget = ownershipWidget;
	}

	@JsonProperty("buyBoxOwnershipWidgetData")
	public List<BuyBoxOwnershipWidgetResourceModel> getOwnershipWidget() {
		return ownershipWidget;
	}

	public static BuyBoxOwnershipWidgetListResourceModel build(List<BuyBoxOwnershipWidgetResourceModel> ownershipWidget) {
		BuyBoxOwnershipWidgetListResourceModel listRM = new BuyBoxOwnershipWidgetListResourceModel(ownershipWidget);
		return listRM;
	}

}
