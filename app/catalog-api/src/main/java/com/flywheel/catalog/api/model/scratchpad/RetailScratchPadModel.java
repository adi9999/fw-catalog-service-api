package com.flywheel.catalog.api.model.scratchpad;

import org.apache.commons.lang3.StringUtils;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author fmushtaq
 *
 */
public class RetailScratchPadModel {

	public String downloadDate;

	public String orderedRevenue;

	public String orderedUnits;

	public String shippedCogs;

	public String shippedUnits;

	public String shippedRevenue;

	public String averageSellingPrice;

	public String unitsInStock;

	public String attributedSales14d;

	public String attributedUnits14d;

	public String salesPercent;

	public String clicks;

	public String spend;

	public String cpc;

	public String cpa;

	public String glanceViews;

	public String lostOpportunity;

	public String weightedRepOos;

	public  String sbSales;

	public  String sbSpend;

	public  String sdSales;

	public  String sdSpend;

	public String lbbLostOpportunity;

	public String conversionRate;

	public String totalOrderItems;

	public String totalSessions;

	public String totalPageviews;

	public String buyBoxPercentage;

	public RetailScratchPadModel() {
	}

	private RetailScratchPadModel(Map<String, Object> row) {
		this.downloadDate = row.get("date_sk") == null ? StringUtils.EMPTY : ((Date) (row.get("date_sk"))).toString();
		this.orderedRevenue = row.get("s_orderedrevenue") == null ? StringUtils.EMPTY
				: row.get("s_orderedrevenue").toString();
		this.orderedUnits = row.get("s_orderedunits") == null ? StringUtils.EMPTY
				: row.get("s_orderedunits").toString();
		this.shippedCogs = row.get("s_shippedcogs") == null ? StringUtils.EMPTY : (row.get("s_shippedcogs").toString());
		this.shippedUnits = row.get("s_shippedUnits") == null ? StringUtils.EMPTY
				: row.get("s_shippedUnits").toString();
		this.shippedRevenue = row.get("s_shippedrevenue") == null ? StringUtils.EMPTY
				: row.get("s_shippedrevenue").toString();
		this.averageSellingPrice = row.get("asp") == null ? StringUtils.EMPTY : row.get("asp").toString();
		this.unitsInStock = row.get("s_unitsinstock") == null ? StringUtils.EMPTY
				: row.get("s_unitsinstock").toString();
		this.attributedSales14d = row.get("s_attributedSales14d") == null ? StringUtils.EMPTY
				: row.get("s_attributedSales14d").toString();
		this.attributedUnits14d = row.get("attributedUnits14d") == null ? StringUtils.EMPTY
				: row.get("attributedUnits14d").toString();
		this.salesPercent = row.get("salesPercent") == null ? StringUtils.EMPTY : row.get("salesPercent").toString();
		this.clicks = row.get("clicks") == null ? StringUtils.EMPTY : row.get("clicks").toString();
		this.spend = row.get("spend") == null ? StringUtils.EMPTY : row.get("spend").toString();
		this.cpc = row.get("cpc") == null ? StringUtils.EMPTY : row.get("cpc").toString();
		this.cpa = row.get("cpa") == null ? StringUtils.EMPTY : row.get("cpa").toString();
		this.glanceViews = row.get("glanceViews") == null ? StringUtils.EMPTY : row.get("glanceViews").toString();
		this.lostOpportunity = row.get("lost_opportunity") == null ? StringUtils.EMPTY : row.get("lost_opportunity").toString();
		this.weightedRepOos = row.get("weighted_rep_oos") == null ? StringUtils.EMPTY : row.get("weighted_rep_oos").toString();
		this.sbSales = row.get("sbsales") == null ? StringUtils.EMPTY : row.get("sbsales").toString();
		this.sbSpend = row.get("sbspend") == null ? StringUtils.EMPTY : row.get("sbspend").toString();
		this.sdSales = row.get("sdsales") == null ? StringUtils.EMPTY : row.get("sdsales").toString();
		this.sdSpend = row.get("sdspend") == null ? StringUtils.EMPTY : row.get("sdspend").toString();
		this.lbbLostOpportunity = row.getOrDefault("lbb_lost_opportunity", null) == null ? StringUtils.EMPTY :
				row.get("lbb_lost_opportunity").toString();
		this.conversionRate = row.get("conversionRate") == null ? StringUtils.EMPTY : row.get("conversionRate").toString();
		this.totalOrderItems = row.get("totalOrderItems") == null ? StringUtils.EMPTY : row.get("totalOrderItems").toString();
		this.totalSessions = row.get("totalSessions") == null ? StringUtils.EMPTY : row.get("totalSessions").toString();
		this.totalPageviews = row.get("totalPageviews") == null ? StringUtils.EMPTY : row.get("totalPageviews").toString();
		this.buyBoxPercentage = row.get("buyBoxPercentage") == null ? StringUtils.EMPTY : row.get("buyBoxPercentage").toString();

	}

	public static RetailScratchPadModel build(Map<String, Object> row) {
		return new RetailScratchPadModel(row);
	}

	public static RetailScratchPadModel generateCsvModel(List<RetailScratchPadModel> models) {
		RetailScratchPadModel model = new RetailScratchPadModel();
		model.setDownloadDate(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getDownloadDate).collect(Collectors.toList()), ","));
		model.setOrderedRevenue(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getOrderedRevenue).collect(Collectors.toList()), ","));
		model.setOrderedUnits(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getOrderedUnits).collect(Collectors.toList()), ","));
		model.setShippedCogs(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getShippedCogs).collect(Collectors.toList()), ","));
		model.setShippedUnits(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getShippedUnits).collect(Collectors.toList()), ","));
		model.setShippedRevenue(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getShippedRevenue).collect(Collectors.toList()), ","));
		model.setAverageSellingPrice(StringUtils.join(
				models.stream().map(RetailScratchPadModel::getAverageSellingPrice).collect(Collectors.toList()), ","));
		model.setUnitsInStock(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getUnitsInStock).collect(Collectors.toList()), ","));
		model.setAttributedSales14d(StringUtils.join(
				models.stream().map(RetailScratchPadModel::getAttributedSales14d).collect(Collectors.toList()), ","));
		model.setAttributedUnits14d(StringUtils.join(
				models.stream().map(RetailScratchPadModel::getAttributedUnits14d).collect(Collectors.toList()), ","));
		model.setSalesPercent(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getSalesPercent).collect(Collectors.toList()), ","));
		model.setClicks(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getClicks).collect(Collectors.toList()), ","));
		model.setSpend(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getSpend).collect(Collectors.toList()), ","));
		model.setCpc(
				StringUtils.join(models.stream().map(RetailScratchPadModel::getCpc).collect(Collectors.toList()), ","));
		model.setCpa(
				StringUtils.join(models.stream().map(RetailScratchPadModel::getCpa).collect(Collectors.toList()), ","));
		model.setGlanceViews(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getGlanceViews).collect(Collectors.toList()), ","));

		model.setLostOpportunity(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getLostOpportunity).collect(Collectors.toList()), ","));
		model.setWeightedRepOos(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getWeightedRepOos).collect(Collectors.toList()), ","));

		model.setSbSales(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getSbSales).collect(Collectors.toList()), ","));
		model.setSbSpend(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getSbSpend).collect(Collectors.toList()), ","));
		model.setSdSales(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getSdSales).collect(Collectors.toList()), ","));
		model.setSdSpend(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getSdSpend).collect(Collectors.toList()), ","));

		model.setLbbLostOpportunity(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getLbbLostOpportunity).collect(Collectors.toList()), ","));

		model.setConversionRate(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getConversionRate).collect(Collectors.toList()), ","));

		model.setTotalOrderItems(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getTotalOrderItems).collect(Collectors.toList()), ","));

		model.setTotalPageviews(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getTotalPageviews).collect(Collectors.toList()), ","));

		model.setTotalSessions(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getTotalSessions).collect(Collectors.toList()), ","));

		model.setBuyBoxPercentage(StringUtils
				.join(models.stream().map(RetailScratchPadModel::getBuyBoxPercentage).collect(Collectors.toList()), ","));

		return model;
	}

	public String getDownloadDate() {
		return downloadDate;
	}

	public void setDownloadDate(String downloadDate) {
		this.downloadDate = downloadDate;
	}

	public String getOrderedRevenue() {
		return orderedRevenue;
	}

	public void setOrderedRevenue(String orderedRevenue) {
		this.orderedRevenue = orderedRevenue;
	}

	public String getOrderedUnits() {
		return orderedUnits;
	}

	public void setOrderedUnits(String orderedUnits) {
		this.orderedUnits = orderedUnits;
	}

	public String getShippedCogs() {
		return shippedCogs;
	}

	public void setShippedCogs(String shippedCogs) {
		this.shippedCogs = shippedCogs;
	}

	public String getShippedUnits() {
		return shippedUnits;
	}

	public void setShippedUnits(String shippedUnits) {
		this.shippedUnits = shippedUnits;
	}

	public String getShippedRevenue() {
		return shippedRevenue;
	}

	public void setShippedRevenue(String shippedRevenue) {
		this.shippedRevenue = shippedRevenue;
	}

	public String getAverageSellingPrice() {
		return averageSellingPrice;
	}

	public void setAverageSellingPrice(String averageSellingPrice) {
		this.averageSellingPrice = averageSellingPrice;
	}

	public String getUnitsInStock() {
		return unitsInStock;
	}

	public void setUnitsInStock(String unitsInStock) {
		this.unitsInStock = unitsInStock;
	}

	public String getAttributedSales14d() {
		return attributedSales14d;
	}

	public void setAttributedSales14d(String attributedSales14d) {
		this.attributedSales14d = attributedSales14d;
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

	public String getClicks() {
		return clicks;
	}

	public void setClicks(String clicks) {
		this.clicks = clicks;
	}

	public String getSpend() {
		return spend;
	}

	public void setSpend(String spend) {
		this.spend = spend;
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

	public String getSbSales() {
		return sbSales;
	}

	public void setSbSales(String sbSales) {
		this.sbSales = sbSales;
	}

	public String getSbSpend() {
		return sbSpend;
	}

	public void setSbSpend(String sbSpend) {
		this.sbSpend = sbSpend;
	}

	public String getSdSales() {
		return sdSales;
	}

	public void setSdSales(String sdSales) {
		this.sdSales = sdSales;
	}

	public String getSdSpend() {
		return sdSpend;
	}

	public void setSdSpend(String sdSpend) {
		this.sdSpend = sdSpend;
	}

	public String getLbbLostOpportunity() {
		return lbbLostOpportunity;
	}

	public void setLbbLostOpportunity(String lbbLostOpportunity) {
		this.lbbLostOpportunity = lbbLostOpportunity;
	}

	public String getConversionRate() {
		return conversionRate;
	}

	public void setConversionRate(String conversionRate) {
		this.conversionRate = conversionRate;
	}

	public String getTotalOrderItems() { return totalOrderItems; }

	public void setTotalOrderItems(String totalOrderItems) { this.totalOrderItems = totalOrderItems; }

	public String getTotalSessions() { return totalSessions; }

	public void setTotalSessions(String totalSessions) { this.totalSessions = totalSessions; }

	public String getTotalPageviews() { return totalPageviews; }

	public void setTotalPageviews(String totalPageviews) { this.totalPageviews = totalPageviews; }

	public String getBuyBoxPercentage() { return buyBoxPercentage; }

	public void setBuyBoxPercentage(String buyBoxPercentage) { this.buyBoxPercentage = buyBoxPercentage; }
}