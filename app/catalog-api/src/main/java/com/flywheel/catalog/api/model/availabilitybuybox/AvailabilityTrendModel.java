/**
 * 
 */
package com.flywheel.catalog.api.model.availabilitybuybox;

/**
 * @author fmushtaq
 *
 */
public class AvailabilityTrendModel {

	private String consumerAvailability;

	private String availabilityCount;

	private String download_date;

	private String colorCode;

	public static AvailabilityTrendModel build(String consumerAvailability, String availabilityCount,
			String download_date, String colorCode) {

		AvailabilityTrendModel model = new AvailabilityTrendModel();
		model.setConsumerAvailability(consumerAvailability);
		model.setAvailabilityCount(availabilityCount);
		model.setDownload_date(download_date);
		model.setColorCode(colorCode);
		return model;
	}

	public String getConsumerAvailability() {
		return consumerAvailability;
	}

	public void setConsumerAvailability(String consumerAvailability) {
		this.consumerAvailability = consumerAvailability;
	}

	public String getAvailabilityCount() {
		return availabilityCount;
	}

	public void setAvailabilityCount(String availabilityCount) {
		this.availabilityCount = availabilityCount;
	}

	public String getDownload_date() {
		return download_date;
	}

	public void setDownload_date(String download_date) {
		this.download_date = download_date;
	}

	public String getColorCode() {
		return colorCode;
	}

	public void setColorCode(String colorCode) {
		this.colorCode = colorCode;
	}

}
