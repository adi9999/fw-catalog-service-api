/**
 * 
 */
package com.flywheel.catalog.api.model.availabilitybuybox;

/**
 * @author fmushtaq
 *
 */
public class AvailabilityStatusPanelModel {

	private String consumerAvailability;

	private String availabilityCount;

	private String colorCode;

	public static AvailabilityStatusPanelModel build(String consumerAvailability, String availabilityCount,
			String colorCode) {

		AvailabilityStatusPanelModel model = new AvailabilityStatusPanelModel();
		model.setConsumerAvailability(consumerAvailability);
		model.setAvailabilityCount(availabilityCount);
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

	public String getColorCode() {
		return colorCode;
	}

	public void setColorCode(String colorCode) {
		this.colorCode = colorCode;
	}

}
