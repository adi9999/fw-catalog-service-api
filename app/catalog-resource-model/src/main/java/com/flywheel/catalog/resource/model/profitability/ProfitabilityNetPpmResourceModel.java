package com.flywheel.catalog.resource.model.profitability;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 *
 * @author z.tariq
 *
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfitabilityNetPpmResourceModel {

    private String asin;

    private String brand;

    private String vcAccount;

    private String productTitle;

    private String subcategory;

    private String segment;

    private Double averageSalePrice;

    private Double cost;

    private Double ppu;

    private Double base;

    private Double freight;

    private Double da;

    private Double net_ppu;

    private Long shippedUnits;

    private Double netPpuGrossProfit;

    private Double net_ppm;

    private Double netPpmAmz;

    private List<ProfitabilityNetPpmResourceModel> resourceModels;

    public ProfitabilityNetPpmResourceModel() {
    }

    private ProfitabilityNetPpmResourceModel(List<ProfitabilityNetPpmResourceModel> resourceModels){
        this.resourceModels = resourceModels;
    }

    public static ProfitabilityNetPpmResourceModel build(List<ProfitabilityNetPpmResourceModel> resourceModels){
        return new ProfitabilityNetPpmResourceModel(resourceModels);
    }

    public List<ProfitabilityNetPpmResourceModel> getResourceModels() {
        return resourceModels;
    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public String getSubcategory() {
        return subcategory;
    }

    public void setSubcategory(String subcategory) {
        this.subcategory = subcategory;
    }

    public String getSegment() {
        return segment;
    }

    public void setSegment(String segment) {
        this.segment = segment;
    }

    public Double getAverageSalePrice() {
        return averageSalePrice;
    }

    public void setAverageSalePrice(Double averageSalePrice) {
        this.averageSalePrice = averageSalePrice;
    }

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }

    public Double getPpu() {
        return ppu;
    }

    public void setPpu(Double ppu) {
        this.ppu = ppu;
    }

    public Double getBase() {
        return base;
    }

    public void setBase(Double base) {
        this.base = base;
    }

    public Double getFreight() {
        return freight;
    }

    public void setFreight(Double freight) {
        this.freight = freight;
    }

    public Double getDa() {
        return da;
    }

    public void setDa(Double da) {
        this.da = da;
    }

    public Double getNet_ppu() {
        return net_ppu;
    }

    public void setNet_ppu(Double net_ppu) {
        this.net_ppu = net_ppu;
    }

    public Double getNet_ppm() {
        return net_ppm;
    }

    public void setNet_ppm(Double net_ppm) {
        this.net_ppm = net_ppm;
    }

    public String getVcAccount() {
        return vcAccount;
    }

    public void setVcAccount(String vcAccount) {
        this.vcAccount = vcAccount;
    }

    public Long getShippedUnits() {
        return shippedUnits;
    }

    public void setShippedUnits(Long shippedUnits) {
        this.shippedUnits = shippedUnits;
    }

    public Double getNetPpuGrossProfit() {
        return netPpuGrossProfit;
    }

    public void setNetPpuGrossProfit(Double netPpuGrossProfit) {
        this.netPpuGrossProfit = netPpuGrossProfit;
    }

    public Double getNetPpmAmz() { return netPpmAmz; }

    public void setNetPpmAmz(Double netPpmAmz) { this.netPpmAmz = netPpmAmz; }
}
