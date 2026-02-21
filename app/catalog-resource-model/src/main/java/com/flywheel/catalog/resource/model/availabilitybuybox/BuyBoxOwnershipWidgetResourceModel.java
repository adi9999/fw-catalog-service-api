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
public class BuyBoxOwnershipWidgetResourceModel {

	private String winning;

	private String lossing;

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
