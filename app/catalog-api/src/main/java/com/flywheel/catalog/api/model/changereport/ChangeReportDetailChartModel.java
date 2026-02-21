/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportDetailChartModel {

	private String pcogs;

	private String avgObservedPrice;

	private String downloadDate;

	private String productGroup;

	private String productGroupRank;

	private String messageRep_Code;

	private String messageDownloadDate;

	private String amazon_price;

	private String attributedSales14dSameSku;

	private String attributedSales14dOtherSku;

	private String orderedRevenue;

	private String orderedUnit;

	private String shippedUnit;

	private String avgSellingPrice;

	private String changeGlanceViews;

	private String repOOS;

	private String lbbPrice;

	private String changeConversions;

	private String spend;

	public String glanceViews;

	public String lostOpportunity;

	public String weightedRepOos;

	public String clicks;

	public String cpc;

	public String cpa;

	public String shippedRevenue;

	public String attributedUnits14d;

	public String salesPercent;

	public String unitsInStock;

	public String lbbLostOpportunity;

	private String procurableOOS;
	private String totalOrderItems;
	private String totalSessions;
	private String totalPageViews;
	private String buyBoxPercentage;

	public static ChangeReportDetailChartModel buildDetailChart(
				String pcogs,
				String avgObservedPrice,
				String downloadDate,
				String productGroup,
				String productGroupRank,
				String messageRep_Code,
				String messageDownloadDate,
				String amazon_price,
				String attributedSales14dSameSku,
				String attributedSales14dOtherSku,
				String orderedRevenue,
				String orderedUnit,
				String shippedUnit,
				String avgSellingPrice,
				String changeGlanceViews,
				String repOOS,
				String lbbPrice,
				String changeConversions,
				String spend,
				String glanceViews,
				String lostOpportunity,
				String weightedRepOos,
				String clicks,
				String cpc,
				String cpa,
				String shippedRevenue,
				String attributedUnits14d,
				String salesPercent,
				String unitsInStock,
				String lbbLostOpportunity,
				String procurableOOS,
				String totalOrderItems,
				String totalSessions,
				String totalPageViews,
				String buyBoxPercentage
			) {

		final ChangeReportDetailChartModel model = new ChangeReportDetailChartModel();

		model.setPcogs(pcogs);
		model.setAvgObservedPrice(avgObservedPrice);
		model.setDownloadDate(downloadDate);
		model.setProductGroup(productGroup);
		model.setProductGroupRank(productGroupRank);
		model.setMessageDownloadDate(messageDownloadDate);
		model.setMessageRep_Code(messageRep_Code);
		model.setAmazon_price(amazon_price);
		model.setAttributedSales14dSameSku(attributedSales14dSameSku);
		model.setAttributedSales14dOtherSku(attributedSales14dOtherSku);
		model.setOrderedRevenue(orderedRevenue);
		model.setOrderedUnit(orderedUnit);
		model.setShippedUnit(shippedUnit);
		model.setAvgSellingPrice(avgSellingPrice);
		model.setChangeGlanceViews(changeGlanceViews);
		model.setRepOOS(repOOS);
		model.setLbbPrice(lbbPrice);
		model.setChangeConversions(changeConversions);
		model.setSpend(spend);
		model.setGlanceViews(glanceViews);
		model.setLostOpportunity(lostOpportunity);
		model.setWeightedRepOos(weightedRepOos);
		model.setClicks(clicks);
		model.setCpc(cpc);
		model.setCpa(cpa);
		model.setShippedRevenue(shippedRevenue);
		model.setAttributedUnits14d(attributedUnits14d);
		model.setSalesPercent(salesPercent);
		model.setUnitsInStock(unitsInStock);
		model.setLbbLostOpportunity(lbbLostOpportunity);
		model.setProcurableOOS(procurableOOS);
		model.setTotalOrderItems(totalOrderItems);
		model.setTotalSessions(totalSessions);
		model.setTotalPageViews(totalPageViews);
		model.setBuyBoxPercentage(buyBoxPercentage);

		return model;
	}

	public String getPcogs() {
		return pcogs;
	}

	public void setPcogs(String pcogs) {
		this.pcogs = pcogs;
	}

	public String getAvgObservedPrice() {
		return avgObservedPrice;
	}

	public void setAvgObservedPrice(String avgObservedPrice) {
		this.avgObservedPrice = avgObservedPrice;
	}

	public String getDownloadDate() {
		return downloadDate;
	}

	public void setDownloadDate(String downloadDate) {
		this.downloadDate = downloadDate;
	}

	public String getProductGroup() {
		return productGroup;
	}

	public void setProductGroup(String productGroup) {
		this.productGroup = productGroup;
	}

	public String getProductGroupRank() {
		return productGroupRank;
	}

	public void setProductGroupRank(String productGroupRank) {
		this.productGroupRank = productGroupRank;
	}

	public String getMessageRep_Code() {
		return messageRep_Code;
	}

	public void setMessageRep_Code(String messageRep_Code) {
		this.messageRep_Code = messageRep_Code;
	}

	public String getMessageDownloadDate() {
		return messageDownloadDate;
	}

	public void setMessageDownloadDate(String messageDownloadDate) {
		this.messageDownloadDate = messageDownloadDate;
	}

	public String getAmazon_price() {
		return amazon_price;
	}

	public void setAmazon_price(String amazon_price) {
		this.amazon_price = amazon_price;
	}

	public String getAttributedSales14dSameSku() {
		return attributedSales14dSameSku;
	}

	public void setAttributedSales14dSameSku(String attributedSales14dSameSku) {
		this.attributedSales14dSameSku = attributedSales14dSameSku;
	}

	public String getAttributedSales14dOtherSku() {
		return attributedSales14dOtherSku;
	}

	public void setAttributedSales14dOtherSku(String attributedSales14dOtherSku) {
		this.attributedSales14dOtherSku = attributedSales14dOtherSku;
	}

	public String getOrderedRevenue() {
		return orderedRevenue;
	}

	public void setOrderedRevenue(String orderedRevenue) {
		this.orderedRevenue = orderedRevenue;
	}

	public String getOrderedUnit() {
		return orderedUnit;
	}

	public void setOrderedUnit(String orderedUnit) {
		this.orderedUnit = orderedUnit;
	}

	public String getShippedUnit() {
		return shippedUnit;
	}

	public void setShippedUnit(String shippedUnit) {
		this.shippedUnit = shippedUnit;
	}

	public String getAvgSellingPrice() {
		return avgSellingPrice;
	}

	public void setAvgSellingPrice(String avgSellingPrice) {
		this.avgSellingPrice = avgSellingPrice;
	}

	public String getChangeGlanceViews() {
		return changeGlanceViews;
	}

	public void setChangeGlanceViews(String changeGlanceViews) {
		this.changeGlanceViews = changeGlanceViews;
	}

	public String getRepOOS() {
		return repOOS;
	}

	public void setRepOOS(String repOOS) {
		this.repOOS = repOOS;
	}

	public String getLbbPrice() {
		return lbbPrice;
	}

	public void setLbbPrice(String lbbPrice) {
		this.lbbPrice = lbbPrice;
	}

	public String getChangeConversions() {
		return changeConversions;
	}

	public void setChangeConversions(String changeConversions) {
		this.changeConversions = changeConversions;
	}

	public String getSpend() {
		return spend;
	}

	public void setSpend(String spend) {
		this.spend = spend;
	}

	public String getGlanceViews() {
		return glanceViews;
	}

	public void setGlanceViews(String glanceViews) {
		this.glanceViews = glanceViews;
	}

	public String getLostOpportunity() {
		return lostOpportunity;
	}

	public void setLostOpportunity(String lostOpportunity) {
		this.lostOpportunity = lostOpportunity;
	}

	public String getWeightedRepOos() {
		return weightedRepOos;
	}

	public void setWeightedRepOos(String weightedRepOos) {
		this.weightedRepOos = weightedRepOos;
	}

	public String getClicks() {
		return clicks;
	}

	public void setClicks(String clicks) {
		this.clicks = clicks;
	}

	public String getCpc() {
		return cpc;
	}

	public void setCpc(String cpc) {
		this.cpc = cpc;
	}

	public String getCpa() {
		return cpa;
	}

	public void setCpa(String cpa) {
		this.cpa = cpa;
	}

	public String getShippedRevenue() {
		return shippedRevenue;
	}

	public void setShippedRevenue(String shippedRevenue) {
		this.shippedRevenue = shippedRevenue;
	}

	public String getAttributedUnits14d() {
		return attributedUnits14d;
	}

	public void setAttributedUnits14d(String attributedUnits14d) {
		this.attributedUnits14d = attributedUnits14d;
	}

	public String getSalesPercent() {
		return salesPercent;
	}

	public void setSalesPercent(String salesPercent) {
		this.salesPercent = salesPercent;
	}

	public String getUnitsInStock() {
		return unitsInStock;
	}

	public void setUnitsInStock(String unitsInStock) {
		this.unitsInStock = unitsInStock;
	}

	public String getLbbLostOpportunity() {
		return lbbLostOpportunity;
	}

	public void setLbbLostOpportunity(String lbbLostOpportunity) {
		this.lbbLostOpportunity = lbbLostOpportunity;
	}

	public String getProcurableOOS() {
		return procurableOOS;
	}

	public void setProcurableOOS(String procurableOOS) {
		this.procurableOOS = procurableOOS;
	}

	public String getTotalOrderItems() { return totalOrderItems; }

	public void setTotalOrderItems(String totalOrderItems) { this.totalOrderItems = totalOrderItems; }

	public String getTotalSessions() { return totalSessions; }

	public void setTotalSessions(String totalSessions) { this.totalSessions = totalSessions; }

	public String getTotalPageViews() { return totalPageViews; }

	public void setTotalPageViews(String totalPageViews) { this.totalPageViews = totalPageViews; }

	public String getBuyBoxPercentage() { return buyBoxPercentage; }

	public void setBuyBoxPercentage(String buyBoxPercentage) { this.buyBoxPercentage = buyBoxPercentage; }
}