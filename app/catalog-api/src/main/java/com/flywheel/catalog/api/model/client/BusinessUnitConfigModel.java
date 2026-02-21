package com.flywheel.catalog.api.model.client;

import com.flywheel.commons.annotation.CompareFields;
import com.flywheel.commons.annotation.FieldComparator;
import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.sql.Timestamp;

/**
 * @author mhameed
 *
 */
@CompareFields.List(value = {
		@CompareFields(baseField = "minBid", matchField = "maxBid", comparator = FieldComparator.LESS, message = "Min bid value should be strictly less than max bid value."),
		@CompareFields(baseField = "minDefaultBid", matchField = "maxDefaultBid", comparator = FieldComparator.LESS, message = "Min default bid value should be strictly less than max default bid value."),
		@CompareFields(baseField = "minDefaultBid", matchField = "minBid", comparator = FieldComparator.GREATER_OR_EQUAL, message = "Min default bid value should be greater than or equal to min bid value."),
		@CompareFields(baseField = "maxDefaultBid", matchField = "maxBid", comparator = FieldComparator.LESS_OR_EQUAL, message = "Max default bid value should be less than or equal to max bid value.")
})
public class BusinessUnitConfigModel extends AbstractModel {

	private Double maxBid;

	private Double minBid;

	private Double maxDefaultBid;

	private Double minDefaultBid;

	private BusinessUnitModel businessUnit;
	
	private Long campaignType;

	public BusinessUnitConfigModel() {
		setCreatedOn(new Timestamp(System.currentTimeMillis()));
	}

	@NotNull(message = "Max bid is required")
	@DecimalMin(value = "0.02", message = "Max bid value should not be less than 0.02")
	public Double getMaxBid() {
		return maxBid;
	}

	public void setMaxBid(Double maxBid) {
		this.maxBid = maxBid;
	}

	@NotNull(message = "Min bid is required")
	@DecimalMin(value = "0.02", message = "Min bid value should not be less than 0.02")
	public Double getMinBid() {
		return minBid;
	}

	public void setMinBid(Double minBid) {
		this.minBid = minBid;
	}

	@NotNull(message = "Max default bid is required")
	@DecimalMin(value = "0.02", message = "Max default bid value should not be less than 0.02")
	public Double getMaxDefaultBid() {
		return maxDefaultBid;
	}

	public void setMaxDefaultBid(Double maxDefaultBid) {
		this.maxDefaultBid = maxDefaultBid;
	}

	@NotNull(message = "Min default bid is required")
	@DecimalMin(value = "0.02", message = "Min default bid value should not be less than 0.02")
	public Double getMinDefaultBid() {
		return minDefaultBid;
	}

	public void setMinDefaultBid(Double minDefaultBid) {
		this.minDefaultBid = minDefaultBid;
	}

	@NotNull(message = "Business unit is required")
	public BusinessUnitModel getBusinessUnit() {
		return businessUnit;
	}

	public void setBusinessUnit(BusinessUnitModel businessUnit) {
		this.businessUnit = businessUnit;
	}

	public Long getCampaignType()
	{
		return campaignType;
	}

	public void setCampaignType(Long campaignType)
	{
		this.campaignType = campaignType;
	}
}
