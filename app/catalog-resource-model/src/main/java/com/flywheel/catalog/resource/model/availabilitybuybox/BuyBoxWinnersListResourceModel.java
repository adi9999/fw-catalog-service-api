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
public class BuyBoxWinnersListResourceModel {
	
	private List<BuyBoxWinnersResourceModel> winners;

	private BuyBoxWinnersListResourceModel(List<BuyBoxWinnersResourceModel> winners) {
		this.winners = winners;
	}

	@JsonProperty("buyBoxWinnersData")
	public List<BuyBoxWinnersResourceModel> getWinners() {
		return winners;
	}

	public static BuyBoxWinnersListResourceModel build(List<BuyBoxWinnersResourceModel> winners) {
		BuyBoxWinnersListResourceModel listRM = new BuyBoxWinnersListResourceModel(winners);
		return listRM;
	}

}
