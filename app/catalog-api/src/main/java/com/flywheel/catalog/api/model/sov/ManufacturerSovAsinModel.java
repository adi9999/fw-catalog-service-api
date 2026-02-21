package com.flywheel.catalog.api.model.sov;

import java.util.List;

/**
 * @author aasghar
 */

public class ManufacturerSovAsinModel {

	private String manufacturer;
	 
	private List<Double> sharePercentages;

	private String colorCode;

	/**
	 * @return the manufacturer
	 */
	public String getManufacturer() {
		return manufacturer;
	}

	/**
	 * @param manufacturer the manufacturer to set
	 */
	public void setManufacturer(String manufacturer) {
		this.manufacturer = manufacturer;
	}

	/**
	 * @return the sharePercentages
	 */
	public List<Double> getSharePercentages() {
		return sharePercentages;
	}

	/**
	 * @param sharePercentages the sharePercentages to set
	 */
	public void setSharePercentages(List<Double> sharePercentages) {
		this.sharePercentages = sharePercentages;
	}

	/**
	 * @return the colorCode
	 */
	public String getColorCode() {
		return colorCode;
	}

	/**
	 * @param colorCode the colorCode to set
	 */
	public void setColorCode(String colorCode) {
		this.colorCode = colorCode;
	}
	
}
