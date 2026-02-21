/**
 * 
 */
package com.flywheel.catalog.api.model.availabilitybuybox;

/**
 * @author fmushtaq
 *
 */
public class BuyBoxOwnershipTrendModel {
	
	private String winning;

	private String lossing;
	
	private String download_date;
	
	public static BuyBoxOwnershipTrendModel build(String winning, String lossing, String download_date) {

		BuyBoxOwnershipTrendModel model = new BuyBoxOwnershipTrendModel();
		model.setWinning(winning);
		model.setLossing(lossing);
		model.setDownload_date(download_date);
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

	public String getDownload_date() {
		return download_date;
	}

	public void setDownload_date(String download_date) {
		this.download_date = download_date;
	}

	
	

}
