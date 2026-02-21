package com.flywheel.catalog.api.model.profitability;

import com.flywheel.commons.model.AbstractModel;

import java.math.BigDecimal;
import java.util.Map;

/**
 *
 * @author z.tariq
 *
 */

public class ProfitabilityNetPpmModel extends AbstractModel {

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

    public ProfitabilityNetPpmModel() {
    }

    private ProfitabilityNetPpmModel(Map<String, Object> row) {
        this.asin = (String) row.getOrDefault("asin", null);
        this.brand = (String) row.getOrDefault("brand", null);
        this.vcAccount = (String) row.getOrDefault("vc_account", null);
        this.productTitle = (String) row.getOrDefault("product_title", null);
        this.subcategory = (String) row.getOrDefault("subcategory", null);
        this.segment = (String) row.getOrDefault("segment", null);
        this.averageSalePrice = row.getOrDefault("avg_sales_price1", null) == null ? null
                : ((BigDecimal) row.get("avg_sales_price1")).doubleValue();
        this.cost = row.getOrDefault("cost1", null) == null ? null
                : ((BigDecimal) row.get("cost1")).doubleValue();
        this.ppu = row.getOrDefault("ppu1", null) == null ? null
                : ((BigDecimal) row.get("ppu1")).doubleValue();
        this.base = row.getOrDefault("base1", null) == null ? null
                : ((BigDecimal) row.get("base1")).doubleValue();
        this.freight = row.getOrDefault("freight1", null) == null ? null
                : ((BigDecimal) row.get("freight1")).doubleValue();
        this.da = row.getOrDefault("da1", null) == null ? null
                : ((BigDecimal) row.get("da1")).doubleValue();
        this.net_ppu = row.getOrDefault("net_ppu1", null) == null ? null
                : ((BigDecimal) row.get("net_ppu1")).doubleValue();
        this.shippedUnits = (Long) row.getOrDefault("shipped_units1", null);
        this.net_ppm = row.getOrDefault("net_ppm", null) == null ? null
                : ((BigDecimal) row.get("net_ppm")).doubleValue();
        this.netPpuGrossProfit = row.getOrDefault("net_ppu_gross_profit", null) == null ? null
                : ((BigDecimal) row.get("net_ppu_gross_profit")).doubleValue();
        this.netPpmAmz = row.getOrDefault("net_ppm_amz", null) == null
                ? null : (Double) row.get("net_ppm_amz");
    }

    public static ProfitabilityNetPpmModel build(Map<String, Object> results) {
        return new ProfitabilityNetPpmModel(results);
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
