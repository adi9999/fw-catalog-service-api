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
public class BuyBoxOwnershipTrendResourceModel {

	private String winning;

	private String lossing;

	private String download_date;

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

	public String getDownload_date() {
		return download_date;
	}

	public void setDownload_date(String download_date) {
		this.download_date = download_date;
	}

}
