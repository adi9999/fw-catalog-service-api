package com.flywheel.catalog.persistence.entity.client;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author mhameed
 *
 */
@Entity
@Table(name = "T_BUSINESS_UNIT_CONFIG", uniqueConstraints = @UniqueConstraint(columnNames = {"BUSINESS_UNIT_ID", "CAMPAIGN_TYPE"}))
@NamedQuery(query = "SELECT buc FROM BusinessUnitConfigEntity buc WHERE buc.businessUnit.id = :businessUnitId", name = BusinessUnitConfigEntity.GET_CONFIG_BY_BUSINESS_UNIT)
public class BusinessUnitConfigEntity extends AbstractEntity {

	public final static String GET_CONFIG_BY_BUSINESS_UNIT = "GET_CONFIG_BY_BUSINESS_UNIT";

	private Double maxBid;

	private Double minBid;

	private Double maxDefaultBid;

	private Double minDefaultBid;

	private BusinessUnitEntity businessUnit;
	
	private Long campaignType;

	@Column(name = "MAX_BID", nullable = false, precision = 10, scale = 5)
	public Double getMaxBid() {
		return maxBid;
	}

	public void setMaxBid(Double maxBid) {
		this.maxBid = maxBid;
	}

	@Column(name = "MIN_BID", nullable = false, precision = 10, scale = 5)
	public Double getMinBid() {
		return minBid;
	}

	public void setMinBid(Double minBid) {
		this.minBid = minBid;
	}

	@Column(name = "MAX_DEFAULT_BID", nullable = false, precision = 10, scale = 5)
	public Double getMaxDefaultBid() {
		return maxDefaultBid;
	}

	public void setMaxDefaultBid(Double maxDefaultBid) {
		this.maxDefaultBid = maxDefaultBid;
	}

	@Column(name = "MIN_DEFAULT_BID", nullable = false, precision = 10, scale = 5)
	public Double getMinDefaultBid() {
		return minDefaultBid;
	}

	public void setMinDefaultBid(Double minDefaultBid) {
		this.minDefaultBid = minDefaultBid;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_CONFIG_TO_BUSINESS_UNIT"))
	public BusinessUnitEntity getBusinessUnit() {
		return businessUnit;
	}

	public void setBusinessUnit(BusinessUnitEntity businessUnit) {
		this.businessUnit = businessUnit;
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
}