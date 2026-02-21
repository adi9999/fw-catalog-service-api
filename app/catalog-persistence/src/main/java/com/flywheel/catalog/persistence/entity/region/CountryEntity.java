package com.flywheel.catalog.persistence.entity.region;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Type;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author mhameed
 *
 */

@Entity
@Table(name = "T_COUNTRY")
@NamedQueries({ @NamedQuery(query = "SELECT c FROM CountryEntity c", name = CountryEntity.GET_ACTIVE) })
public class CountryEntity extends AbstractEntity {

	public static final String GET_ACTIVE = "GET_ACTIVE";

	private String name;

	private String code;

	private String platForm;

	private String currencySymbol;

	private String currencyCode;

	private String timeZone;

	private List<CountryLimitEntity> countryLimits;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	@Column(name = "NAME", nullable = false, unique = true, length = 100)
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Column(name = "CODE", nullable = false, unique = true, length = 5)
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@Column(name = "PLATFORM", nullable = false, length = 50)
	public String getPlatForm() {
		return platForm;
	}

	public void setPlatForm(String platForm) {
		this.platForm = platForm;
	}

	@Column(name = "CURRENCY_SYMBOL", nullable = true, length = 5)
	public String getCurrencySymbol() {
		return currencySymbol;
	}

	public void setCurrencySymbol(String currencySymbol) {
		this.currencySymbol = currencySymbol;
	}

	@Column(name = "CURRENCY_CODE", nullable = true, length = 10)
	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	@Column(name = "TIME_ZONE", nullable = false, length = 50)
	public String getTimeZone() {
		return timeZone;
	}

	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_ACTIVE", nullable = false, length = 1)
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_DELETED", nullable = false, length = 1)
	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "countryId")
	public List<CountryLimitEntity> getCountryLimit() {
		return countryLimits;
	}

	public void setCountryLimit(List<CountryLimitEntity> countryLimits) {
		this.countryLimits = countryLimits;
	}

}
