package com.flywheel.catalog.api.model.region;

import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Size.List;

/**
 * @author mhameed
 *
 */
public class CountryModel extends AbstractModel {

	private String name;

	private String code;

	private String platForm;

	private String currencySymbol;

	private String currencyCode;

	private String timeZone;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	@NotNull(message = "Country name is required")
	@List({ @Size(min = 1, message = "Country name is required"),
			@Size(max = 100, message = "Country name should not be more than 100 characters long") })
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@NotNull(message = "Country code is required")
	@List({ @Size(min = 1, message = "Country code is required"),
			@Size(max = 5, message = "Country code should not be more than 5 characters long") })
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	@NotNull(message = "Platform is required")
	@List({ @Size(min = 1, message = "Platform is required"),
			@Size(max = 50, message = "Platform should not be more than 50 characters long") })
	public String getPlatForm() {
		return platForm;
	}

	public void setPlatForm(String platForm) {
		this.platForm = platForm;
	}

	public String getCurrencySymbol() {
		return currencySymbol;
	}

	public void setCurrencySymbol(String currencySymbol) {
		this.currencySymbol = currencySymbol;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}

	public String getTimeZone() {
		return timeZone;
	}

	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
	}

	public Boolean getActive() {
		return active;
	}

	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

}
