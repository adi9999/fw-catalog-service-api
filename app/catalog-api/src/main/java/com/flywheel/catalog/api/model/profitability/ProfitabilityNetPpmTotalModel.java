package com.flywheel.catalog.api.model.profitability;

import com.flywheel.commons.model.AbstractModel;

import java.math.BigDecimal;
import java.util.Map;

/**
 *
 * @author z.tariq
 *
 */

public class ProfitabilityNetPpmTotalModel extends AbstractModel {

    private Double totalAverageSalePrice;

    private Double totalCost;

    private Double totalPpu;

    private Double totalBase;

    private Double totalFreight;

    private Double totalDa;

    private Double totalNet_ppu;

    private Long totalShippedUnits;

    private Double totalPpuGrossProfit;

    private Double totalNet_ppm;

    private Double totalNetPpmAmz;

    public ProfitabilityNetPpmTotalModel(Map<String, Object> row) {
        this.totalAverageSalePrice = row.getOrDefault("totalAverageSalePrice", null) == null ? null
                : ((BigDecimal) row.get("totalAverageSalePrice")).doubleValue();
        this.totalCost = row.getOrDefault("totalCost", null) == null ? null
                : ((BigDecimal) row.get("totalCost")).doubleValue();
        this.totalPpu = row.getOrDefault("totalPpu", null) == null ? null
                : ((BigDecimal) row.get("totalPpu")).doubleValue();
        this.totalBase = row.getOrDefault("totalBase", null) == null ? null
                : ((BigDecimal) row.get("totalBase")).doubleValue();
        this.totalFreight = row.getOrDefault("totalFreight", null) == null ? null
                : ((BigDecimal) row.get("totalFreight")).doubleValue();
        this.totalDa = row.getOrDefault("totalDa", null) == null ? null
                : ((BigDecimal) row.get("totalDa")).doubleValue();
        this.totalNet_ppu = row.getOrDefault("totalNet_ppu", null) == null ? null
                : ((BigDecimal) row.get("totalNet_ppu")).doubleValue();
        this.totalShippedUnits = (Long) row.getOrDefault("totalShippedUnits", null);
        this.totalPpuGrossProfit = row.getOrDefault("totalPpuGrossProfit", null) == null ? null
                : ((BigDecimal) row.get("totalPpuGrossProfit")).doubleValue();
        this.totalNet_ppm = row.getOrDefault("totalNet_ppm", null) == null ? null
                : ((BigDecimal) row.get("totalNet_ppm")).doubleValue();
        this.totalNetPpmAmz = row.getOrDefault("total_net_ppm_amz", null) == null ? null
                : (Double) row.get("total_net_ppm_amz");

    }

    public ProfitabilityNetPpmTotalModel() {
    }

    public static ProfitabilityNetPpmTotalModel build(Map<String, Object> row) {
        return new ProfitabilityNetPpmTotalModel(row);
    }

    public Double getTotalAverageSalePrice() {
        return totalAverageSalePrice;
    }

    public void setTotalAverageSalePrice(Double totalAverageSalePrice) {
        this.totalAverageSalePrice = totalAverageSalePrice;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public Double getTotalPpu() {
        return totalPpu;
    }

    public void setTotalPpu(Double totalPpu) {
        this.totalPpu = totalPpu;
    }

    public Double getTotalBase() {
        return totalBase;
    }

    public void setTotalBase(Double totalBase) {
        this.totalBase = totalBase;
    }

    public Double getTotalFreight() {
        return totalFreight;
    }

    public void setTotalFreight(Double totalFreight) {
        this.totalFreight = totalFreight;
    }

    public Double getTotalDa() {
        return totalDa;
    }

    public void setTotalDa(Double totalDa) {
        this.totalDa = totalDa;
    }

    public Double getTotalNet_ppu() {
        return totalNet_ppu;
    }

    public void setTotalNet_ppu(Double totalNet_ppu) {
        this.totalNet_ppu = totalNet_ppu;
    }

    public Long getTotalShippedUnits() {
        return totalShippedUnits;
    }

    public void setTotalShippedUnits(Long totalShippedUnits) {
        this.totalShippedUnits = totalShippedUnits;
    }

    public Double getTotalPpuGrossProfit() {
        return totalPpuGrossProfit;
    }

    public void setTotalPpuGrossProfit(Double totalPpuGrossProfit) {
        this.totalPpuGrossProfit = totalPpuGrossProfit;
    }

    public Double getTotalNet_ppm() {
        return totalNet_ppm;
    }

    public void setTotalNet_ppm(Double totalNet_ppm) {
        this.totalNet_ppm = totalNet_ppm;
    }

    public Double getTotalNetPpmAmz() { return totalNetPpmAmz; }

    public void setTotalNetPpmAmz(Double totalNetPpmAmz) { this.totalNetPpmAmz = totalNetPpmAmz; }
}
