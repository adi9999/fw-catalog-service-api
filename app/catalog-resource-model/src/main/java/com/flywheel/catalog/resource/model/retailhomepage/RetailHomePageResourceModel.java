/**
 * 
 */
package com.flywheel.catalog.resource.model.retailhomepage;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class RetailHomePageResourceModel {

	private Long asinId;

	private String asin;

	private String asinTitle;

	private String asinUrl;

	private String lwCogs;

	private String lwCogsChangePercentage;

	private String calendarYtdCogs;

	private String lwShippedRevenue;

	private String lwShippedRevenueChangePercentage;

	private String calendarYtdShippedRevenue;

	private String lwLbb;

	private String lwRepOos;

	private String wos;

	private String orderedInventory;

	private String availabilityIssue;

	private String corruptVariation;

	private String corruptVariationGroup;

	private String glanceViews;

	private String conversionRate;

	private String asp;

	private String amsClicks;

	private String clientAccountName;

	private String distributorView;

	private Integer priceIncrease;

	private String availabilityGroup;

	private String accountType;

	private Integer glanceViewsChangeIndicator;

	private Integer amsClicksChangeIndicator;

	private Integer conversionRateChangeIndicator;

	private Double lwPpu;

	private Integer lwPpuChgIndicator;

	private Integer lwAvailableInv;

	private Integer lwAvailableInvChgIndicator;

	private String procurableOOS;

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

	public String getAsinTitle() {
		return asinTitle;
	}

	public void setAsinTitle(String asinTitle) {
		this.asinTitle = asinTitle;
	}

	public String getAsinUrl() {
		return asinUrl;
	}

	public void setAsinUrl(String asinUrl) {
		this.asinUrl = asinUrl;
	}

	public String getLwCogs() {
		return lwCogs;
	}

	public void setLwCogs(String lwCogs) {
		this.lwCogs = lwCogs;
	}

	public String getLwCogsChangePercentage() {
		return lwCogsChangePercentage;
	}

	public void setLwCogsChangePercentage(String lwCogsChangePercentage) {
		this.lwCogsChangePercentage = lwCogsChangePercentage;
	}

	public String getCalendarYtdCogs() {
		return calendarYtdCogs;
	}

	public void setCalendarYtdCogs(String calendarYtdCogs) {
		this.calendarYtdCogs = calendarYtdCogs;
	}

	public String getLwShippedRevenue() {
		return lwShippedRevenue;
	}

	public void setLwShippedRevenue(String lwShippedRevenue) {
		this.lwShippedRevenue = lwShippedRevenue;
	}

	public String getLwShippedRevenueChangePercentage() {
		return lwShippedRevenueChangePercentage;
	}

	public void setLwShippedRevenueChangePercentage(String lwShippedRevenueChangePercentage) {
		this.lwShippedRevenueChangePercentage = lwShippedRevenueChangePercentage;
	}

	public String getCalendarYtdShippedRevenue() {
		return calendarYtdShippedRevenue;
	}

	public void setCalendarYtdShippedRevenue(String calendarYtdShippedRevenue) {
		this.calendarYtdShippedRevenue = calendarYtdShippedRevenue;
	}

	public String getLwLbb() {
		return lwLbb;
	}

	public void setLwLbb(String lwLbb) {
		this.lwLbb = lwLbb;
	}

	public String getLwRepOos() {
		return lwRepOos;
	}

	public void setLwRepOos(String lwRepOos) {
		this.lwRepOos = lwRepOos;
	}

	public String getWos() {
		return wos;
	}

	public void setWos(String wos) {
		this.wos = wos;
	}

	public String getOrderedInventory() {
		return orderedInventory;
	}

	public void setOrderedInventory(String orderedInventory) {
		this.orderedInventory = orderedInventory;
	}

	public String getAvailabilityIssue() {
		return availabilityIssue;
	}

	public void setAvailabilityIssue(String availabilityIssue) {
		this.availabilityIssue = availabilityIssue;
	}

	public String getCorruptVariation() {
		return corruptVariation;
	}

	public void setCorruptVariation(String corruptVariation) {
		this.corruptVariation = corruptVariation;
	}

	public String getGlanceViews() {
		return glanceViews;
	}

	public void setGlanceViews(String glanceViews) {
		this.glanceViews = glanceViews;
	}

	public String getConversionRate() {
		return conversionRate;
	}

	public void setConversionRate(String conversionRate) {
		this.conversionRate = conversionRate;
	}

	public String getAsp() {
		return asp;
	}

	public void setAsp(String asp) {
		this.asp = asp;
	}

	public String getAmsClicks() {
		return amsClicks;
	}

	public void setAmsClicks(String amsClicks) {
		this.amsClicks = amsClicks;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public String getDistributorView() {
		return distributorView;
	}

	public void setDistributorView(String distributorView) {
		this.distributorView = distributorView;
	}

	public Integer getPriceIncrease() {
		return priceIncrease;
	}

	public void setPriceIncrease(Integer priceIncrease) {
		this.priceIncrease = priceIncrease;
	}

	public String getAvailabilityGroup() {
		return availabilityGroup;
	}

	public void setAvailabilityGroup(String availabilityGroup) {
		this.availabilityGroup = availabilityGroup;
	}

	public String getCorruptVariationGroup() {
		return corruptVariationGroup;
	}

	public void setCorruptVariationGroup(String corruptVariationGroup) {
		this.corruptVariationGroup = corruptVariationGroup;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public Integer getGlanceViewsChangeIndicator() {
		return glanceViewsChangeIndicator;
	}

	public void setGlanceViewsChangeIndicator(Integer glanceViewsChangeIndicator) {
		this.glanceViewsChangeIndicator = glanceViewsChangeIndicator;
	}

	public Integer getAmsClicksChangeIndicator() {
		return amsClicksChangeIndicator;
	}

	public void setAmsClicksChangeIndicator(Integer amsClicksChangeIndicator) {
		this.amsClicksChangeIndicator = amsClicksChangeIndicator;
	}

	public Integer getConversionRateChangeIndicator() {
		return conversionRateChangeIndicator;
	}

	public void setConversionRateChangeIndicator(Integer conversionRateChangeIndicator) {
		this.conversionRateChangeIndicator = conversionRateChangeIndicator;
	}

	public Double getLwPpu() {
		return lwPpu;
	}

	public void setLwPpu(Double lwPpu) {
		this.lwPpu = lwPpu;
	}

	public Integer getLwPpuChgIndicator() {
		return lwPpuChgIndicator;
	}

	public void setLwPpuChgIndicator(Integer lwPpuChgIndicator) {
		this.lwPpuChgIndicator = lwPpuChgIndicator;
	}

	public Integer getLwAvailableInv() { return lwAvailableInv; }

	public void setLwAvailableInv(Integer lwAvailableInv) {
		this.lwAvailableInv = lwAvailableInv;
	}

	public Integer getLwAvailableInvChgIndicator() { return lwAvailableInvChgIndicator; }

	public void setLwAvailableInvChgIndicator(Integer lwAvailableInvChgIndicator) {
		this.lwAvailableInvChgIndicator = lwAvailableInvChgIndicator;
	}


	public String getProcurableOOS() {
		return procurableOOS;
	}

	public void setProcurableOOS(String procurableOOS) {
		this.procurableOOS = procurableOOS;
	}
}
