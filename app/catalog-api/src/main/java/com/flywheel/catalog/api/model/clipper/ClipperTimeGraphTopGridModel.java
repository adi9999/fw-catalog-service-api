package com.flywheel.catalog.api.model.clipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClipperTimeGraphTopGridModel {

    private Long totalAutomatedCases;
    private Long automatedCasesCountPP;
    private Double automatedCasePreviousPeriod;
    private Long timeSaved;
    private Double timeSavedPreviousPeriod;
    private Long conversionRate;
    private Double conversionRatePreviousPeriod;

    public ClipperTimeGraphTopGridModel(){};

    public ClipperTimeGraphTopGridModel(Map<String, Object> row) {
        this.totalAutomatedCases = row.getOrDefault("totalAutomatedCases", null) == null ? null
                : ((Long) row.get("totalAutomatedCases"));

        Long automatedCasesPPCount = row.getOrDefault("totalAutomatedPreviousCases", null) == null ? null
                : ((Long) row.get("totalAutomatedPreviousCases"));

        if(automatedCasesPPCount !=null && automatedCasesPPCount != 0) {
            this.automatedCasesCountPP = automatedCasesPPCount;
            if (this.totalAutomatedCases != null) {
                this.automatedCasePreviousPeriod = ((this.totalAutomatedCases - automatedCasesPPCount) * 100D / automatedCasesPPCount);
            }
        }

        this.conversionRate = row.getOrDefault("conversionrate", null) == null ? null
                : ((BigDecimal) row.get("conversionrate")).longValue();

        Double conversionRatePPCount =  row.getOrDefault("previousweek_conversionrate", null) == null ? null
                : ((BigDecimal) row.get("previousweek_conversionrate")).doubleValue();

        if(conversionRatePPCount !=null && this.conversionRate !=null && conversionRatePPCount !=0) {
            this.conversionRatePreviousPeriod = ((this.conversionRate - conversionRatePPCount) / conversionRatePPCount) * 100;
        }
    }

    public static ClipperTimeGraphTopGridModel build(Map<String, Object> row) {
        return new ClipperTimeGraphTopGridModel(row);
    }

    public Long getTotalAutomatedCases() {
        return totalAutomatedCases;
    }

    public void setTotalAutomatedCases(Long totalAutomatedCases) {
        this.totalAutomatedCases = totalAutomatedCases;
    }

    public Long getAutomatedCasesCountPP() {
        return automatedCasesCountPP;
    }

    public void setAutomatedCasesCountPP(Long automatedCasesCountPP) {
        this.automatedCasesCountPP = automatedCasesCountPP;
    }

    public Double getAutomatedCasePreviousPeriod() {
        return automatedCasePreviousPeriod;
    }

    public void setAutomatedCasePreviousPeriod(Double automatedCasePreviousPeriod) {
        this.automatedCasePreviousPeriod = automatedCasePreviousPeriod;
    }

    public Long getTimeSaved() {
        return timeSaved;
    }

    public void setTimeSaved(Long timeSaved) {
        this.timeSaved = timeSaved;
    }

    public Double getTimeSavedPreviousPeriod() {
        return timeSavedPreviousPeriod;
    }

    public void setTimeSavedPreviousPeriod(Double timeSavedPreviousPeriod) {
        this.timeSavedPreviousPeriod = timeSavedPreviousPeriod;
    }

    public Long getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(Long conversionRate) {
        this.conversionRate = conversionRate;
    }

    public Double getConversionRatePreviousPeriod() {
        return conversionRatePreviousPeriod;
    }

    public void setConversionRatePreviousPeriod(Double conversionRatePreviousPeriod) {
        this.conversionRatePreviousPeriod = conversionRatePreviousPeriod;
    }

}
