package com.flywheel.catalog.resource.model.reportdatahealth;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportDataHealthResultResourceModel {

    private ReportDataHealthGroupingResourceModel dataHealthItemInfo;
    private List<ReportDataHealthIntervalDatesResourceModel> dataHealthIntervalDates;

    public ReportDataHealthGroupingResourceModel getDataHealthItemInfo() {
        return dataHealthItemInfo;
    }

    public void setDataHealthItemInfo(ReportDataHealthGroupingResourceModel dataHealthItemInfo) {
        this.dataHealthItemInfo = dataHealthItemInfo;
    }

    public List<ReportDataHealthIntervalDatesResourceModel> getDataHealthIntervalDates() {
        return dataHealthIntervalDates;
    }

    public void setDataHealthIntervalDates(List<ReportDataHealthIntervalDatesResourceModel> dataHealthIntervalDates) {
        this.dataHealthIntervalDates = dataHealthIntervalDates;
    }
}
