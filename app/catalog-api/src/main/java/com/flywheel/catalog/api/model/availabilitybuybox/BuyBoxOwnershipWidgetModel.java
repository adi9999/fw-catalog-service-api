/**
 * 
 */
package com.flywheel.catalog.api.model.availabilitybuybox;

/**
 * @author fmushtaq
 *
 */
public class BuyBoxOwnershipWidgetModel {
	
	private String winning;

	private String lossing;

	public static BuyBoxOwnershipWidgetModel build(String winning, String lossing) {

		BuyBoxOwnershipWidgetModel model = new BuyBoxOwnershipWidgetModel();
		model.setWinning(winning);
		model.setLossing(lossing);
		return model;
	}

	public String getWinning() {
		return winning;
	}

	public void setWinning(String winning) {
		this.winning = winning;
	}

	public String getLossing() {
		return lossing;
	}

	public void setLossing(String lossing) {
		this.lossing = lossing;
	}
	
	

}
