package com.flywheel.catalog.api.model.competitiveasin;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.commons.model.AbstractModel;

import java.sql.Timestamp;

public class CompetitiveAsinModel extends AbstractModel {

	private BusinessUnitModel busineesUnit;

	private String asin;

	private String country;

	private String title;

	private String platform;

	private String url;

	private Float cost;

	private Timestamp redshiftCreatedOn;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	public BusinessUnitModel getBusineesUnit() {
		return busineesUnit;
	}

	public void setBusineesUnit(BusinessUnitModel busineesUnit) {
		this.busineesUnit = busineesUnit;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getPlatform() {
		return platform;
	}

	public void setPlatform(String platform) {
		this.platform = platform;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public Float getCost() {
		return cost;
	}

	public void setCost(Float cost) {
		this.cost = cost;
	}

	public Timestamp getRedshiftCreatedOn() {
		return redshiftCreatedOn;
	}

	public void setRedshiftCreatedOn(Timestamp redshiftCreatedOn) {
		this.redshiftCreatedOn = redshiftCreatedOn;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

}
