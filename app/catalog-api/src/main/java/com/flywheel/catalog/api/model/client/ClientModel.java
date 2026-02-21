package com.flywheel.catalog.api.model.client;

import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Size.List;

/**
 * @author mhameed
 *
 */
public class ClientModel extends AbstractModel {

	private String name;

	private String logoUrl;

	private String thirdPartySeller;

	private String asinDashboardShowMe;

	private Integer fiscalYearStartMonth;

	private Integer fiscalYearStartDay;

	private Integer fiscalYearEndMonth;

	private Integer fiscalYearEndDay;

	private Boolean requiresSupportingDocuments;

	private Boolean retailers = Boolean.FALSE;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	@NotNull(message = "Client name is required")
	@List({ @Size(min = 1, message = "Vendor name is required"),
			@Size(max = 100, message = "Vendor name should not be more than 100 characters long") })
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getLogoUrl() {
		return logoUrl;
	}

	public void setLogoUrl(String logoUrl) {
		this.logoUrl = logoUrl;
	}

	@NotNull(message = "Fiscal year start month is required")
	public Integer getFiscalYearStartMonth() {
		return fiscalYearStartMonth;
	}

	public void setFiscalYearStartMonth(Integer fiscalYearStartMonth) {
		this.fiscalYearStartMonth = fiscalYearStartMonth;
	}

	@NotNull(message = "Fiscal year start day is required")
	public Integer getFiscalYearStartDay() {
		return fiscalYearStartDay;
	}

	public void setFiscalYearStartDay(Integer fiscalYearStartDay) {
		this.fiscalYearStartDay = fiscalYearStartDay;
	}

	@NotNull(message = "Fiscal year end month is required")
	public Integer getFiscalYearEndMonth() {
		return fiscalYearEndMonth;
	}

	public void setFiscalYearEndMonth(Integer fiscalYearEndMonth) {
		this.fiscalYearEndMonth = fiscalYearEndMonth;
	}

	@NotNull(message = "Fiscal year end day is required")
	public Integer getFiscalYearEndDay() {
		return fiscalYearEndDay;
	}

	public void setFiscalYearEndDay(Integer fiscalYearEndDay) {
		this.fiscalYearEndDay = fiscalYearEndDay;
	}

	public Boolean getRequiresSupportingDocuments() {
		return requiresSupportingDocuments;
	}

	public void setRequiresSupportingDocuments(Boolean requiresSupportingDocuments) {
		this.requiresSupportingDocuments = requiresSupportingDocuments;
	}

	public Boolean getRetailers() {
		return retailers;
	}

	public void setRetailers(Boolean retailers) {
		this.retailers = retailers;
	}

	public String getThirdPartySeller() {
		return thirdPartySeller;
	}

	public void setThirdPartySeller(String thirdPartySeller) {
		this.thirdPartySeller = thirdPartySeller;
	}

	public String getAsinDashboardShowMe() {
		return asinDashboardShowMe;
	}

	public void setAsinDashboardShowMe(String asinDashboardShowMe) {
		this.asinDashboardShowMe = asinDashboardShowMe;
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
