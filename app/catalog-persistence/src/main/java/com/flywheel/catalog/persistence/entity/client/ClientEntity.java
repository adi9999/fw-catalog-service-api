package com.flywheel.catalog.persistence.entity.client;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.hibernate.annotations.Type;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author mhameed
 *
 */
@Entity
@Table(name = "T_CLIENT")
@NamedQueries({
		@NamedQuery(query = "SELECT c FROM ClientEntity c WHERE c.name = :name AND c.active = true AND c.deleted = false", name = ClientEntity.GET_CLIENT_BY_NAME) })
public class ClientEntity extends AbstractEntity {

	public static final String GET_CLIENT_BY_NAME = "GET_CLIENT_BY_NAME";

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

	@Column(name = "NAME", nullable = false, length = 100)
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Column(name = "LOGO_URL", nullable = true, length = 500)
	public String getLogoUrl() {
		return logoUrl;
	}

	public void setLogoUrl(String logoUrl) {
		this.logoUrl = logoUrl;
	}

	@Column(name = "FISCAL_YEAR_START_MONTH", nullable = false)
	public Integer getFiscalYearStartMonth() {
		return fiscalYearStartMonth;
	}

	public void setFiscalYearStartMonth(Integer fiscalYearStartMonth) {
		this.fiscalYearStartMonth = fiscalYearStartMonth;
	}

	@Column(name = "FISCAL_YEAR_START_DAY", nullable = false)
	public Integer getFiscalYearStartDay() {
		return fiscalYearStartDay;
	}

	public void setFiscalYearStartDay(Integer fiscalYearStartDay) {
		this.fiscalYearStartDay = fiscalYearStartDay;
	}

	@Column(name = "FISCAL_YEAR_END_MONTH", nullable = false)
	public Integer getFiscalYearEndMonth() {
		return fiscalYearEndMonth;
	}

	public void setFiscalYearEndMonth(Integer fiscalYearEndMonth) {
		this.fiscalYearEndMonth = fiscalYearEndMonth;
	}

	@Column(name = "FISCAL_YEAR_END_DAY", nullable = false)
	public Integer getFiscalYearEndDay() {
		return fiscalYearEndDay;
	}

	public void setFiscalYearEndDay(Integer fiscalYearEndDay) {
		this.fiscalYearEndDay = fiscalYearEndDay;
	}

	@Type(type = "yes_no")
	@Column(name = "REQUIRES_SUPPORTING_DOCUMENTS", nullable = false, length = 1)
	public Boolean getRequiresSupportingDocuments() {
		return requiresSupportingDocuments;
	}

	public void setRequiresSupportingDocuments(Boolean requiresSupportingDocuments) {
		this.requiresSupportingDocuments = requiresSupportingDocuments;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_RETAILERS", nullable = false, length = 1)
	public Boolean getRetailers() {
		return retailers;
	}

	public void setRetailers(Boolean retailers) {
		this.retailers = retailers;
	}


	@Column(name = "3P_SELLER", nullable = true)
	public String getThirdPartySeller() {
		return thirdPartySeller;
	}

	@Column(name = "ASIN_DASHBOARD_SHOW_ME", nullable = true)
	public String getAsinDashboardShowMe() {
		return asinDashboardShowMe;
	}

	public void setAsinDashboardShowMe(String asinDashboardShowMe) {
		this.asinDashboardShowMe = asinDashboardShowMe;
	}

	public void setThirdPartySeller(String thirdPartySeller) {
		this.thirdPartySeller = thirdPartySeller;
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

}
