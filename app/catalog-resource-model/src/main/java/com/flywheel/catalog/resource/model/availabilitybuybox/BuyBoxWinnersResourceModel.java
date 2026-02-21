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
public class BuyBoxWinnersResourceModel {

	private String buy_box_owner;

	private String asinCount;

	private String avgPriceGap;

	private String sellerURL;

	public String getBuy_box_owner() {
		return buy_box_owner;
	}

	public void setBuy_box_owner(String buy_box_owner) {
		this.buy_box_owner = buy_box_owner;
	}

	public String getAsinCount() {
		return asinCount;
	}

	public void setAsinCount(String asinCount) {
		this.asinCount = asinCount;
	}

	public String getAvgPriceGap() {
		return avgPriceGap;
	}

	public void setAvgPriceGap(String avgPriceGap) {
		this.avgPriceGap = avgPriceGap;
	}

	public String getSellerURL() {
		return sellerURL;
	}

	public void setSellerURL(String sellerURL) {
		this.sellerURL = sellerURL;
	}

}
