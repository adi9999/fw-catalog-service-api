package com.flywheel.catalog.api.model.region;
import com.flywheel.commons.model.AbstractModel;

/**
 * @author oharoon
 *
 */

public class CountryLimitModel extends AbstractModel
{
    private CountryModel countryId;
	
	private Long campaignType;
	
	private Double maxBidLimit;

	private Double minBidLimit;

	private Double maxDefaultBidLimit;

	private Double minDefaultBidLimit;

	public CountryModel getCountryId()
	{
		return countryId;
	}

	public void setCountryId(CountryModel countryId)
	{
		this.countryId = countryId;
	}

	public Long getCampaignType()
	{
		return campaignType;
	}

	public void setCampaignType(Long campaignType)
	{
		this.campaignType = campaignType;
	}

	public Double getMaxBidLimit()
	{
		return maxBidLimit;
	}

	public void setMaxBidLimit(Double maxBidLimit)
	{
		this.maxBidLimit = maxBidLimit;
	}

	public Double getMinBidLimit()
	{
		return minBidLimit;
	}

	public void setMinBidLimit(Double minBidLimit)
	{
		this.minBidLimit = minBidLimit;
	}

	public Double getMaxDefaultBidLimit()
	{
		return maxDefaultBidLimit;
	}

	public void setMaxDefaultBidLimit(Double maxDefaultBidLimit)
	{
		this.maxDefaultBidLimit = maxDefaultBidLimit;
	}

	public Double getMinDefaultBidLimit()
	{
		return minDefaultBidLimit;
	}

	public void setMinDefaultBidLimit(Double minDefaultBidLimit)
	{
		this.minDefaultBidLimit = minDefaultBidLimit;
	}
}
