package com.flywheel.catalog.api.model.scratchpad;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Map;

/**
 * @author akhawar
 */

public class RetailAsinLevelScratchpadModel {

    private String downloadDate;
    private Long asinId;
    private String asin;
    private String asinTitle;

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public String getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(String businessUnit) {
        this.businessUnit = businessUnit;
    }

    private Long businessUnitId;
    private String businessUnit;
    private String clientAccountName;
    private Double shippedCogs;
    private Double shippedUnits;
    private Double orderedRevenue;
    private Double orderedUnits;
    private Double averageSellingPrice;
    private Double attributedSales14dSameSku;
    private Double attributedSales14dOtherSku;
    private Double attributedPercentRetail;
    private Double changeGlanceViews;
    private Double repOos;
    private Double changeConversion;
    private Double lbbPrice;
    private Long clicks;
    private Double spend;
    private Double cpa;
    private Double cpc;
    private Long attributedUnits14d;
    private Double shippedRevenue;
    private Long unitsInStock;
    private Long glanceViews;
    private Double lostOpportunity;
    private Double weightedRepOos;
    private Double lbbLostOpportunity;
    private Double procurableOOS;

    public RetailAsinLevelScratchpadModel(){

    }

    private RetailAsinLevelScratchpadModel(Map<String, Object> resultSet) {
        this.downloadDate = resultSet.get("date_sk") !=null ?  resultSet.get("date_sk").toString() : StringUtils.EMPTY;
        this.asinId = resultSet.get("asin_id") !=null ? ((Integer) resultSet.get("asin_id")).longValue() : null;
        this.asin = resultSet.get("asin_bk") !=null ? resultSet.get("asin_bk").toString() : StringUtils.EMPTY;
        this.asinTitle = resultSet.get("asin_title") !=null ? resultSet.get("asin_title").toString() : StringUtils.EMPTY;
        this.clientAccountName = resultSet.get("client_account_name") !=null ? resultSet.get("client_account_name").toString() : StringUtils.EMPTY;
        this.shippedCogs = resultSet.get("s_shippedcogs") !=null ? ((BigDecimal) resultSet.get("s_shippedcogs")).doubleValue() : null;
        if(resultSet.get("s_shippedunits") !=null) {
            Object obj = resultSet.get("s_shippedunits");
            this.shippedUnits = Double.valueOf(obj.toString());
        }
        else this.shippedUnits = null;
        this.orderedRevenue = resultSet.get("s_orderedrevenue") !=null ? ((BigDecimal) resultSet.get("s_orderedrevenue")).doubleValue() : null;
        this.orderedUnits = resultSet.get("s_orderedunits") !=null ? ((Integer) resultSet.get("s_orderedunits")).doubleValue() : null;
        this.averageSellingPrice = resultSet.get("averageSellingPrice") !=null ? ((BigDecimal) resultSet.get("averageSellingPrice")).doubleValue() : null;
        this.attributedSales14dSameSku = resultSet.get("attributedsales14dsamesku") !=null ? ((BigDecimal) resultSet.get("attributedsales14dsamesku")).doubleValue() : null;
        this.attributedSales14dOtherSku = resultSet.get("attributedsales14dothersku") !=null ? ((BigDecimal) resultSet.get("attributedsales14dothersku")).doubleValue() : null;
        this.attributedPercentRetail = resultSet.get("sales_percent") !=null ? ((BigDecimal) resultSet.get("sales_percent")).doubleValue() : null;
        this.changeGlanceViews = resultSet.get("changegvpriorperiod") !=null ? (Double) resultSet.get("changegvpriorperiod") :null;
        this.repOos = resultSet.get("repoos") !=null ? (Double) resultSet.get("repoos") : null;
        this.changeConversion = resultSet.get("changeconversionpriorperiod") !=null ? (Double) resultSet.get("changeconversionpriorperiod") : null;
        this.lbbPrice = resultSet.get("lbbpricepercentage") !=null ? (Double) resultSet.get("lbbpricepercentage") : null;
        this.clicks = resultSet.get("clicks") !=null ? ((BigDecimal) resultSet.get("clicks")).longValue() : null;
        this.spend = resultSet.get("spend") !=null ? ((BigDecimal) resultSet.get("spend")).doubleValue() : null;
        this.cpa = resultSet.get("cpa") !=null ? ((BigDecimal) resultSet.get("cpa")).doubleValue() : null;
        this.cpc = resultSet.get("cpc") !=null ? ((BigDecimal) resultSet.get("cpc")).doubleValue() : null;
        this.attributedUnits14d = resultSet.get("attributedUnits14d") !=null ? ((BigDecimal) resultSet.get("attributedUnits14d")).longValue() : null;
        this.shippedRevenue = resultSet.get("s_shippedrevenue") !=null ? ((BigDecimal) resultSet.get("s_shippedrevenue")).doubleValue() : null;
        this.unitsInStock = resultSet.get("s_unitsinstock") !=null ? Long.valueOf(resultSet.get("s_unitsinstock").toString()) : null;
        if(resultSet.get("glanceViews") !=null) {
            Object obj = resultSet.get("glanceViews");
            this.glanceViews = Long.valueOf(obj.toString());
        }
        else this.glanceViews = null;
        this.lostOpportunity = resultSet.get("lost_opportunity") !=null ? (Double) resultSet.get("lost_opportunity") : null;
        this.weightedRepOos = resultSet.get("weighted_rep_oos") !=null ? (Double) resultSet.get("weighted_rep_oos") : null;
        this.lbbLostOpportunity = resultSet.get("lbb_lost_opportunity") !=null ? (Double) resultSet.get("lbb_lost_opportunity") : null;
        this.procurableOOS = resultSet.get("procurableOOS") !=null ? ((BigDecimal) resultSet.get("procurableOOS")).doubleValue() : null;
    }

    private RetailAsinLevelScratchpadModel(ResultSet resultSet) throws SQLException {
        this.downloadDate = resultSet.getString("date_sk");
        this.downloadDate = resultSet.wasNull() ? null : this.downloadDate;
        this.asinId = resultSet.getLong("asin_id");
        this.asinId = resultSet.wasNull() ? null : this.asinId;
        this.asin = resultSet.getString("asin_bk");
        this.asin = resultSet.wasNull() ? null : this.asin;
        this.asinTitle = resultSet.getString("asin_title");
        this.asinTitle = resultSet.wasNull() ? null : this.asinTitle;
        this.clientAccountName = resultSet.getString("client_account_name");
        this.clientAccountName = resultSet.wasNull() ? null : this.clientAccountName;
        this.shippedCogs = resultSet.getDouble("s_shippedcogs");
        this.shippedCogs = resultSet.wasNull() ? null : this.shippedCogs;
        this.shippedUnits = resultSet.getDouble("s_shippedunits");
        this.shippedUnits = resultSet.wasNull() ? null : this.shippedUnits;
        this.orderedRevenue = resultSet.getDouble("s_orderedrevenue");
        this.orderedRevenue = resultSet.wasNull() ? null : this.orderedRevenue;
        this.orderedUnits = resultSet.getDouble("s_orderedunits");
        this.orderedUnits = resultSet.wasNull() ? null : this.orderedUnits;
        this.averageSellingPrice = resultSet.getDouble("averageSellingPrice");
        this.averageSellingPrice = resultSet.wasNull() ? null : this.averageSellingPrice;
        this.attributedSales14dSameSku = resultSet.getDouble("attributedsales14dsamesku");
        this.attributedSales14dSameSku = resultSet.wasNull() ? null : this.attributedSales14dSameSku;
        this.attributedSales14dOtherSku = resultSet.getDouble("attributedsales14dothersku");
        this.attributedSales14dOtherSku = resultSet.wasNull() ? null : this.attributedSales14dOtherSku;
        this.attributedPercentRetail = resultSet.getDouble("sales_percent");
        this.attributedPercentRetail = resultSet.wasNull() ? null : this.attributedPercentRetail;
        this.changeGlanceViews = resultSet.getDouble("changegvpriorperiod");
        this.changeGlanceViews = resultSet.wasNull() ? null : this.changeGlanceViews;
        this.repOos = resultSet.getDouble("repoos");
        this.repOos = resultSet.wasNull() ? null : this.repOos;
        this.changeConversion = resultSet.getDouble("changeconversionpriorperiod");
        this.changeConversion = resultSet.wasNull() ? null : this.changeConversion;
        this.lbbPrice = resultSet.getDouble("lbbpricepercentage");
        this.lbbPrice = resultSet.wasNull() ? null : this.lbbPrice;
        this.clicks = resultSet.getLong("clicks");
        this.clicks = resultSet.wasNull() ? null : this.clicks;
        this.spend = resultSet.getDouble("spend");
        this.spend = resultSet.wasNull() ? null : this.spend;
        this.cpa = resultSet.getDouble("cpa");
        this.cpa = resultSet.wasNull() ? null : this.cpa;
        this.cpc = resultSet.getDouble("cpc");
        this.cpc = resultSet.wasNull() ? null : this.cpc;
        this.attributedUnits14d = resultSet.getLong("attributedUnits14d");
        this.attributedUnits14d = resultSet.wasNull() ? null : this.attributedUnits14d;
        this.shippedRevenue = resultSet.getDouble("s_shippedrevenue");
        this.shippedRevenue = resultSet.wasNull() ? null : this.shippedRevenue;
        this.unitsInStock = resultSet.getLong("s_unitsinstock");
        this.unitsInStock = resultSet.wasNull() ? null : this.unitsInStock;
        this.glanceViews = resultSet.getLong("glanceViews");
        this.glanceViews = resultSet.wasNull() ? null : this.glanceViews;
        this.lostOpportunity = resultSet.getDouble("lost_opportunity");
        this.lostOpportunity = resultSet.wasNull() ? null : this.lostOpportunity;
        this.weightedRepOos = resultSet.getDouble("weighted_rep_oos");
        this.weightedRepOos = resultSet.wasNull() ? null : this.weightedRepOos;
        this.lbbLostOpportunity = resultSet.getDouble("lbb_lost_opportunity");
        this.lbbLostOpportunity = resultSet.wasNull() ? null : this.lbbLostOpportunity;
        this.procurableOOS = resultSet.getDouble("procurableOOS");
        this.procurableOOS = resultSet.wasNull() ? null : this.procurableOOS;
    }

    public static RetailAsinLevelScratchpadModel build(ResultSet resultSet) throws SQLException {
        return new RetailAsinLevelScratchpadModel(resultSet);
    }

    public static boolean hasColumn(ResultSet resultSet, String columnName) throws SQLException {
        ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
        int columns = resultSetMetaData.getColumnCount();
        for (int x = 1; x <= columns; x++) {
            if (columnName.equals(resultSetMetaData.getColumnName(x))) {
                return true;
            }
        }
        return false;
    }

    public static RetailAsinLevelScratchpadModel build(Map<String, Object> resultSet) {
        return new RetailAsinLevelScratchpadModel(resultSet);
    }

    public String getDownloadDate() {
        return downloadDate;
    }

    public void setDownloadDate(String downloadDate) {
        this.downloadDate = downloadDate;
    }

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

    public String getClientAccountName() {
        return clientAccountName;
    }

    public void setClientAccountName(String clientAccountName) {
        this.clientAccountName = clientAccountName;
    }

    public Double getShippedCogs() {
        return shippedCogs;
    }

    public void setShippedCogs(Double shippedCogs) {
        this.shippedCogs = shippedCogs;
    }

    public Double getShippedUnits() {
        return shippedUnits;
    }

    public void setShippedUnits(Double shippedUnits) {
        this.shippedUnits = shippedUnits;
    }

    public Double getOrderedRevenue() {
        return orderedRevenue;
    }

    public void setOrderedRevenue(Double orderedRevenue) {
        this.orderedRevenue = orderedRevenue;
    }

    public Double getOrderedUnits() {
        return orderedUnits;
    }

    public void setOrderedUnits(Double orderedUnits) {
        this.orderedUnits = orderedUnits;
    }

    public Double getAverageSellingPrice() {
        return averageSellingPrice;
    }

    public void setAverageSellingPrice(Double averageSellingPrice) {
        this.averageSellingPrice = averageSellingPrice;
    }

    public Double getAttributedSales14dSameSku() {
        return attributedSales14dSameSku;
    }

    public void setAttributedSales14dSameSku(Double attributedSales14dSameSku) {
        this.attributedSales14dSameSku = attributedSales14dSameSku;
    }

    public Double getAttributedSales14dOtherSku() {
        return attributedSales14dOtherSku;
    }

    public void setAttributedSales14dOtherSku(Double attributedSales14dOtherSku) {
        this.attributedSales14dOtherSku = attributedSales14dOtherSku;
    }

    public Double getAttributedPercentRetail() {
        return attributedPercentRetail;
    }

    public void setAttributedPercentRetail(Double attributedPercentRetail) {
        this.attributedPercentRetail = attributedPercentRetail;
    }

    public Double getChangeGlanceViews() {
        return changeGlanceViews;
    }

    public void setChangeGlanceViews(Double changeGlanceViews) {
        this.changeGlanceViews = changeGlanceViews;
    }

    public Double getRepOos() {
        return repOos;
    }

    public void setRepOos(Double repOos) {
        this.repOos = repOos;
    }

    public Double getChangeConversion() {
        return changeConversion;
    }

    public void setChangeConversion(Double changeConversion) {
        this.changeConversion = changeConversion;
    }

    public Double getLbbPrice() {
        return lbbPrice;
    }

    public void setLbbPrice(Double lbbPrice) {
        this.lbbPrice = lbbPrice;
    }

    public Long getClicks() {
        return clicks;
    }

    public void setClicks(Long clicks) {
        this.clicks = clicks;
    }

    public Double getSpend() {
        return spend;
    }

    public void setSpend(Double spend) {
        this.spend = spend;
    }

    public Double getCpa() {
        return cpa;
    }

    public void setCpa(Double cpa) {
        this.cpa = cpa;
    }

    public Double getCpc() {
        return cpc;
    }

    public void setCpc(Double cpc) {
        this.cpc = cpc;
    }

    public Long getAttributedUnits14d() {
        return attributedUnits14d;
    }

    public void setAttributedUnits14d(Long attributedUnits14d) {
        this.attributedUnits14d = attributedUnits14d;
    }

    public Double getShippedRevenue() {
        return shippedRevenue;
    }

    public void setShippedRevenue(Double shippedRevenue) {
        this.shippedRevenue = shippedRevenue;
    }

    public Long getUnitsInStock() {
        return unitsInStock;
    }

    public void setUnitsInStock(Long unitsInStock) {
        this.unitsInStock = unitsInStock;
    }

    public Long getGlanceViews() {
        return glanceViews;
    }

    public void setGlanceViews(Long glanceViews) {
        this.glanceViews = glanceViews;
    }

    public Double getLostOpportunity() {
        return lostOpportunity;
    }

    public void setLostOpportunity(Double lostOpportunity) {
        this.lostOpportunity = lostOpportunity;
    }

    public Double getWeightedRepOos() {
        return weightedRepOos;
    }

    public void setWeightedRepOos(Double weightedRepOos) {
        this.weightedRepOos = weightedRepOos;
    }

    public Double getLbbLostOpportunity() {
        return lbbLostOpportunity;
    }

    public void setLbbLostOpportunity(Double lbbLostOpportunity) {
        this.lbbLostOpportunity = lbbLostOpportunity;
    }

    public Double getProcurableOOS() { return procurableOOS; }

    public void setProcurableOOS(Double procurableOOS) { this.procurableOOS = procurableOOS; }
}
