package com.flywheel.catalog.resource.model.profitability;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 *
 * @author z.tariq
 *
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfitabilityNetPpmTotalResourceModel {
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
