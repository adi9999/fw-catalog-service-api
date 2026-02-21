/**
 * 
 */
package com.flywheel.catalog.api.model.asinavailability;

import java.math.BigDecimal;

/**
 * @author z.shahid
 *
 */
public class AsinAvailabilityPriceInfoModel {

	private String date;

	private BigDecimal price;

	private String availabilityGroup;

	private String consumerAvailability;

	private Integer priceIncrease;

	public static AsinAvailabilityPriceInfoModel build(String date, BigDecimal price, String availabilityGroup,
			String consumerAvailability, Integer priceIncrease) {
		AsinAvailabilityPriceInfoModel model = new AsinAvailabilityPriceInfoModel();
		model.setDate(date);
		model.setPrice(price);
		model.setAvailabilityGroup(availabilityGroup);
		model.setConsumerAvailability(consumerAvailability);
		model.setPriceIncrease(priceIncrease);
		return model;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public String getAvailabilityGroup() {
		return availabilityGroup;
	}

	public void setAvailabilityGroup(String availabilityGroup) {
		this.availabilityGroup = availabilityGroup;
	}

	public String getConsumerAvailability() {
		return consumerAvailability;
	}

	public void setConsumerAvailability(String consumerAvailability) {
		this.consumerAvailability = consumerAvailability;
	}

	public Integer getPriceIncrease() {
		return priceIncrease;
	}

	public void setPriceIncrease(Integer priceIncrease) {
		this.priceIncrease = priceIncrease;
	}

}
