package com.flywheel.catalog.persistence.entity.region;



import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import com.flywheel.commons.entity.AbstractEntity;


/**
 * @author oharoon
 *
 */

@Entity
@Table(name = "T_COUNTRY_LIMIT", uniqueConstraints = @UniqueConstraint(columnNames = {"COUNTRY_ID", "CAMPAIGN_TYPE"}))
@NamedQueries({
	@NamedQuery(query = "SELECT cl FROM CountryLimitEntity cl WHERE cl.countryId.id = :countryId", name = CountryLimitEntity.GET_LIMITS_BY_COUNTRY_ID)
})
public class CountryLimitEntity extends AbstractEntity
{
	public static final String GET_LIMITS_BY_COUNTRY_ID = "GET_LIMITS_BY_COUNTRY_ID";
	
	private CountryEntity countryId;
	
	private Long campaignType;
	
	private Double maxBidLimit;

	private Double minBidLimit;

	private Double maxDefaultBidLimit;

	private Double minDefaultBidLimit;
	
	@ManyToOne
	@JoinColumn(name = "COUNTRY_ID", foreignKey = @ForeignKey(name = "FK_COUNTRY_TO_COUNTRY_LIMIT"))
	public CountryEntity getCountryId()
	{
		return countryId;
	}

	public void setCountryId(CountryEntity countryId)
	{
		this.countryId = countryId;
	}

	@Column(name = "CAMPAIGN_TYPE")
	public Long getCampaignType()
	{
		return campaignType;
	}

	public void setCampaignType(Long campaignType)
	{
		this.campaignType = campaignType;
	}

	@Column(name = "MAX_BID_LIMIT", nullable = false, precision = 10, scale = 5)
	public Double getMaxBidLimit() 
	{
		return maxBidLimit;
	}

	public void setMaxBidLimit(Double maxBidLimit)
	{
		this.maxBidLimit = maxBidLimit;
	}

	@Column(name = "MIN_BID_LIMIT", nullable = false, precision = 10, scale = 5)
	public Double getMinBidLimit() 
	{
		return minBidLimit;
	}

	public void setMinBidLimit(Double minBidLimit)
	{
		this.minBidLimit = minBidLimit;
	}

	@Column(name = "MAX_DEFAULT_BID_LIMIT", nullable = false, precision = 10, scale = 5)
	public Double getMaxDefaultBidLimit() 
	{
		return maxDefaultBidLimit;
	}

	public void setMaxDefaultBidLimit(Double maxDefaultBidLimit)
	{
		this.maxDefaultBidLimit = maxDefaultBidLimit;
	}

	@Column(name = "MIN_DEFAULT_BID_LIMIT", nullable = false, precision = 10, scale = 5)
	public Double getMinDefaultBidLimit() 
	{
		return minDefaultBidLimit;
	}

	public void setMinDefaultBidLimit(Double minDefaultBidLimit)
	{
		this.minDefaultBidLimit = minDefaultBidLimit;
	}
}


