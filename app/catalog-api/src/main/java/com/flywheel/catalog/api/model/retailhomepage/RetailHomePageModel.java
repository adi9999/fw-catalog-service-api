/**
 * 
 */
package com.flywheel.catalog.api.model.retailhomepage;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;

/**
 * @author fmushtaq
 *
 */
public class RetailHomePageModel {

	private Integer asinId;

	private String asin;

	private String asinTitle;

	private String asinUrl;

	private String lwCogs;

	private String lwCogsChangePercentage;

	private String calendarYtdCogs;

	private String lwShippedRevenue;

	private String lwShippedRevenueChangePercentage;

	private String calendarYtdShippedRevenue;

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

	public RetailHomePageModel() {

	}

	private RetailHomePageModel(Map<String, Object> row) {

		this.asinId = (Integer) row.get("asin_id");
		this.asin = row.get("asin") == null ? StringUtils.EMPTY
				: (String) (row.get("asin")).toString();
		this.asinTitle = row.get("asin_title") == null ? StringUtils.EMPTY
				: (String) (row.get("asin_title")).toString();
		this.lwCogs = row.get("lw_cogs") == null ? StringUtils.EMPTY : (String) (row.get("lw_cogs")).toString();
		this.lwCogsChangePercentage = row.get("lw_cogs_chg_pct") == null ? StringUtils.EMPTY
				: (String) (row.get("lw_cogs_chg_pct")).toString();
		this.calendarYtdCogs = row.get("calendar_ytd_cogs") == null ? StringUtils.EMPTY
				: (String) (row.get("calendar_ytd_cogs")).toString();
		this.lwShippedRevenue = row.get("lw_shipped_rev") == null ? StringUtils.EMPTY
				: (String) (row.get("lw_shipped_rev")).toString();
		this.lwShippedRevenueChangePercentage = row.get("lw_shipped_rev_chg_pct") == null ? StringUtils.EMPTY
				: (String) (row.get("lw_shipped_rev_chg_pct")).toString();
		this.calendarYtdShippedRevenue = row.get("calendar_ytd_shipped_rev") == null ? StringUtils.EMPTY
				: (String) (row.get("calendar_ytd_shipped_rev")).toString();
		this.wos = row.get("wos") == null ? StringUtils.EMPTY : (String) (row.get("wos")).toString();
		this.orderedInventory = row.get("ordered_inventory") == null ? StringUtils.EMPTY
				: (String) (row.get("ordered_inventory")).toString();
		this.availabilityIssue = row.get("availability_issue") == null ? StringUtils.EMPTY
				: (String) (row.get("availability_issue")).toString();
		this.corruptVariation = row.get("corrupt_variation") == null ? StringUtils.EMPTY
				: (String) (row.get("corrupt_variation")).toString();
		this.glanceViews = row.get("glance_views") == null ? StringUtils.EMPTY
				: (String) (row.get("glance_views")).toString();
		this.conversionRate = row.get("conversion_rate") == null ? StringUtils.EMPTY
				: (String) (row.get("conversion_rate")).toString();
		this.asp = row.get("asp") == null ? StringUtils.EMPTY : (String) (row.get("asp")).toString();
		this.amsClicks = row.get("ams_clicks") == null ? StringUtils.EMPTY
				: (String) (row.get("ams_clicks")).toString();
		this.clientAccountName = row.get("client_account_name") == null ? StringUtils.EMPTY
				: (String) (row.get("client_account_name")).toString();
		this.distributorView = row.get("distributorview") == null ? StringUtils.EMPTY
				: (String) (row.get("distributorview")).toString();
		this.priceIncrease = (Integer) row.get("price_chg_indicator");
		this.asinUrl = row.get("asin_url") == null ? StringUtils.EMPTY
				: (String) (row.get("asin_url")).toString();
		this.availabilityGroup = row.get("availability_group") == null ? StringUtils.EMPTY
				: (String) (row.get("availability_group")).toString();
		this.lwPpu = (Double) row.get("lw_ppu");
		//Change for last week available inventory
		this.lwAvailableInv = (Integer) row.get("lw_available_inv");
		this.corruptVariationGroup = row.get("corrupt_variation_group") == null ? StringUtils.EMPTY
				: (String) (row.get("corrupt_variation_group")).toString();
		this.accountType = row.get("account_type") == null ? "VENDOR"
				: (String) (row.get("account_type")).toString();
		this.glanceViewsChangeIndicator = (Integer) row.get("glance_views_chg_indicator");
		this.amsClicksChangeIndicator = (Integer) row.get("ams_clicks_chg_indicator");
		this.conversionRateChangeIndicator = (Integer) row.get("conversion_rate_chg_indicator");
		this.lwPpuChgIndicator = (Integer) row.get("lw_ppu_chg_indicator");
		//Change for last week available inventory indicator
		this.lwAvailableInvChgIndicator = (Integer) row.get("lw_available_inv_chg_indicator");
		this.procurableOOS = row.get("lw_procurableoos") == null ? StringUtils.EMPTY : (String) (row.get("lw_procurableoos")).toString();
	}

	public static RetailHomePageModel build(Map<String, Object> row) {
		return new RetailHomePageModel(row);
	}

	public Integer getAsinId() {
		return asinId;
	}

	public void setAsinId(Integer asinId) {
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

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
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
