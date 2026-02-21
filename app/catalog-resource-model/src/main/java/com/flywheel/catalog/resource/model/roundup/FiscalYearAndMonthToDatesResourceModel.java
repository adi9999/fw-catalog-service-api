package com.flywheel.catalog.resource.model.roundup;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class FiscalYearAndMonthToDatesResourceModel {

    private Double monthToDate;
    private Double fiscalYearToDate;
    private Double lastFiscalYearToDate;

    public Double getMonthToDate() {
        return monthToDate;
    }

    public void setMonthToDate(Double monthToDate) {
        this.monthToDate = monthToDate;
    }

    public Double getFiscalYearToDate() {
        return fiscalYearToDate;
    }

    public void setFiscalYearToDate(Double fiscalYearToDate) {
        this.fiscalYearToDate = fiscalYearToDate;
    }

    public Double getLastFiscalYearToDate() {
        return lastFiscalYearToDate;
    }

    public void setLastFiscalYearToDate(Double lastFiscalYearToDate) {
        this.lastFiscalYearToDate = lastFiscalYearToDate;
    }
}
