/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class ChangeReportASINDetailResourceModel {

	private Long asinId;

	private String asin;

	private String productImage;

	private String productTitle;

	private String clientAccountName;

	private String health;

	private String uri;

	private String avgObservedPrice;

	private String consumerAvailability;

	private String rep_code;

	private String availability;

	private String unitsinstock;

	private String openpos;

	private String priceIncrease;

	private String availabilityGroup;

	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getProductImage() {
		return productImage;
	}

	public void setProductImage(String productImage) {
		this.productImage = productImage;
	}

	public String getProductTitle() {
		return productTitle;
	}

	public void setProductTitle(String productTitle) {
		this.productTitle = productTitle;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public String getHealth() {
		return health;
	}

	public void setHealth(String health) {
		this.health = health;
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getAvgObservedPrice() {
		return avgObservedPrice;
	}

	public void setAvgObservedPrice(String avgObservedPrice) {
		this.avgObservedPrice = avgObservedPrice;
	}

	public String getConsumerAvailability() {
		return consumerAvailability;
	}

	public void setConsumerAvailability(String consumerAvailability) {
		this.consumerAvailability = consumerAvailability;
	}

	public String getRep_code() {
		return rep_code;
	}

	public void setRep_code(String rep_code) {
		this.rep_code = rep_code;
	}

	public String getAvailability() {
		return availability;
	}

	public void setAvailability(String availability) {
		this.availability = availability;
	}

	public String getUnitsinstock() {
		return unitsinstock;
	}

	public void setUnitsinstock(String unitsinstock) {
		this.unitsinstock = unitsinstock;
	}

	public String getOpenpos() {
		return openpos;
	}

	public void setOpenpos(String openpos) {
		this.openpos = openpos;
	}

	public String getPriceIncrease() {
		return priceIncrease;
	}

	public void setPriceIncrease(String priceIncrease) {
		this.priceIncrease = priceIncrease;
	}

	public String getAvailabilityGroup() {
		return availabilityGroup;
	}

	public void setAvailabilityGroup(String availabilityGroup) {
		this.availabilityGroup = availabilityGroup;
	}

}
