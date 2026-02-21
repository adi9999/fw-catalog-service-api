/**
 * 
 */
package com.flywheel.catalog.api.model.availabilitybuybox;

/**
 * @author fmushtaq
 *
 */
public class BuyBoxWinnersModel {

	private String buy_box_owner;

	private String asinCount;

	private String avgPriceGap;

	private String sellerURL;

	public static BuyBoxWinnersModel build(String buy_box_owner, String asinCount, String avgPriceGap,
			String sellerURL) {

		BuyBoxWinnersModel model = new BuyBoxWinnersModel();
		model.setBuy_box_owner(buy_box_owner);
		model.setAsinCount(asinCount);
		model.setAvgPriceGap(avgPriceGap);
		model.setSellerURL(sellerURL);

		return model;
	}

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
