package com.flywheel.catalog.resource.model.scratchpad;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RetailAsinLevelScratchpadMetricsResourceModel {

    private List<Double> pcogs;
    private List<Double> avgSellingOrObservedPrice;
    private List<String> downloadDate;
    private List<Double> attributedSales14dSameSku;
    private List<Double> attributedSales14dOtherSku;
    private List<Double> attributedPercentRetail;
    private List<Double> orderedRevenue;
    private List<Double> orderedUnit;
    private List<Double> shippedUnit;
    private List<Double> changeGlanceViews;
    private List<Double> repOOS;
    private List<Double> changeConversion;
    private List<Double> lbbPrice;
    private List<Long> clicks;
    private List<Double> spend;
    private List<Double> cpa;
    private List<Double> cpc;
    private List<Long> attributedUnits14d;
    private List<Double> shippedRevenue;
    private List<Long> unitsInStock;
    private List<Long> glanceViews;
    private List<Double> lostOpportunity;
    private List<Double> weightedRepOos;
    private List<Double> lbbLostOpportunity;
    private List<Double> procurableOOS;


    RetailAsinLevelScratchpadMetricsResourceModel(){
        this.pcogs = new ArrayList<>();
        this.avgSellingOrObservedPrice = new ArrayList<>();
        this.downloadDate = new ArrayList<>();
        this.attributedSales14dSameSku = new ArrayList<>();
        this.attributedSales14dOtherSku = new ArrayList<>();
        this.attributedPercentRetail = new ArrayList<>();
        this.orderedRevenue = new ArrayList<>();
        this.orderedUnit = new ArrayList<>();
        this.shippedUnit = new ArrayList<>();
        this.changeGlanceViews = new ArrayList<>();
        this.repOOS = new ArrayList<>();
        this.changeConversion = new ArrayList<>();
        this.lbbPrice = new ArrayList<>();
        this.clicks = new ArrayList<>();
        this.spend = new ArrayList<>();
        this.cpa = new ArrayList<>();
        this.cpc = new ArrayList<>();
        this.attributedUnits14d = new ArrayList<>();
        this.shippedRevenue = new ArrayList<>();
        this.unitsInStock = new ArrayList<>();
        this.glanceViews = new ArrayList<>();
        this.lostOpportunity = new ArrayList<>();
        this.weightedRepOos = new ArrayList<>();
        this.lbbLostOpportunity = new ArrayList<>();
        this.procurableOOS = new ArrayList<>();
    }

    public List<Double> getPcogs() {
        return pcogs;
    }

    public void setPcogs(List<Double> pcogs) {
        this.pcogs = pcogs;
    }

    public List<Double> getAvgSellingOrObservedPrice() {
        return avgSellingOrObservedPrice;
    }

    public void setAvgSellingOrObservedPrice(List<Double> avgSellingOrObservedPrice) {
        this.avgSellingOrObservedPrice = avgSellingOrObservedPrice;
    }

    public List<String> getDownloadDate() {
        return downloadDate;
    }

    public void setDownloadDate(List<String> downloadDate) {
        this.downloadDate = downloadDate;
    }

    public List<Double> getAttributedSales14dSameSku() {
        return attributedSales14dSameSku;
    }

    public void setAttributedSales14dSameSku(List<Double> attributedSales14dSameSku) {
        this.attributedSales14dSameSku = attributedSales14dSameSku;
    }

    public List<Double> getAttributedSales14dOtherSku() {
        return attributedSales14dOtherSku;
    }

    public void setAttributedSales14dOtherSku(List<Double> attributedSales14dOtherSku) {
        this.attributedSales14dOtherSku = attributedSales14dOtherSku;
    }

    public List<Double> getAttributedPercentRetail() {
        return attributedPercentRetail;
    }

    public void setAttributedPercentRetail(List<Double> attributedPercentRetail) {
        this.attributedPercentRetail = attributedPercentRetail;
    }

    public List<Double> getOrderedRevenue() {
        return orderedRevenue;
    }

    public void setOrderedRevenue(List<Double> orderedRevenue) {
        this.orderedRevenue = orderedRevenue;
    }

    public List<Double> getOrderedUnit() {
        return orderedUnit;
    }

    public void setOrderedUnit(List<Double> orderedUnit) {
        this.orderedUnit = orderedUnit;
    }

    public List<Double> getShippedUnit() {
        return shippedUnit;
    }

    public void setShippedUnit(List<Double> shippedUnit) {
        this.shippedUnit = shippedUnit;
    }

    public List<Double> getChangeGlanceViews() {
        return changeGlanceViews;
    }

    public void setChangeGlanceViews(List<Double> changeGlanceViews) {
        this.changeGlanceViews = changeGlanceViews;
    }

    public List<Double> getRepOOS() {
        return repOOS;
    }

    public void setRepOOS(List<Double> repOOS) {
        this.repOOS = repOOS;
    }

    public List<Double> getChangeConversion() {
        return changeConversion;
    }

    public void setChangeConversion(List<Double> changeConversion) {
        this.changeConversion = changeConversion;
    }

    public List<Double> getLbbPrice() {
        return lbbPrice;
    }

    public void setLbbPrice(List<Double> lbbPrice) {
        this.lbbPrice = lbbPrice;
    }

    public List<Long> getClicks() {
        return clicks;
    }

    public void setClicks(List<Long> clicks) {
        this.clicks = clicks;
    }

    public List<Double> getSpend() {
        return spend;
    }

    public void setSpend(List<Double> spend) {
        this.spend = spend;
    }

    public List<Double> getCpa() {
        return cpa;
    }

    public void setCpa(List<Double> cpa) {
        this.cpa = cpa;
    }

    public List<Double> getCpc() {
        return cpc;
    }

    public void setCpc(List<Double> cpc) {
        this.cpc = cpc;
    }

    public List<Long> getAttributedUnits14d() {
        return attributedUnits14d;
    }

    public void setAttributedUnits14d(List<Long> attributedUnits14d) {
        this.attributedUnits14d = attributedUnits14d;
    }

    public List<Double> getShippedRevenue() {
        return shippedRevenue;
    }

    public void setShippedRevenue(List<Double> shippedRevenue) {
        this.shippedRevenue = shippedRevenue;
    }

    public List<Long> getUnitsInStock() {
        return unitsInStock;
    }

    public void setUnitsInStock(List<Long> unitsInStock) {
        this.unitsInStock = unitsInStock;
    }

    public List<Long> getGlanceViews() {
        return glanceViews;
    }

    public void setGlanceViews(List<Long> glanceViews) {
        this.glanceViews = glanceViews;
    }

    public List<Double> getLostOpportunity() {
        return lostOpportunity;
    }

    public void setLostOpportunity(List<Double> lostOpportunity) {
        this.lostOpportunity = lostOpportunity;
    }

    public List<Double> getWeightedRepOos() {
        return weightedRepOos;
    }

    public void setWeightedRepOos(List<Double> weightedRepOos) {
        this.weightedRepOos = weightedRepOos;
    }

    public List<Double> getLbbLostOpportunity() {
        return lbbLostOpportunity;
    }

    public void setLbbLostOpportunity(List<Double> lbbLostOpportunity) {
        this.lbbLostOpportunity = lbbLostOpportunity;
    }

    public List<Double> getProcurableOOS() {
        return procurableOOS;
    }

    public void setProcurableOOS(List<Double> procurableOOS) {
        this.procurableOOS = procurableOOS;
    }
}
