package com.flywheel.catalog.resource.model.asinavailibilty;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author z.shahid
 *
 */
@JsonInclude(Include.NON_NULL)
public class AsinAvailabilityPriceInfoResourceModel {

	private String date;

	private BigDecimal price;

	private String availabilityGroup;

	private String consumerAvailability;

	private Integer priceIncrease;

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
