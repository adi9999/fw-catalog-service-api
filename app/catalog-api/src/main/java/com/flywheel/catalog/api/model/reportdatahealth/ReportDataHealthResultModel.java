package com.flywheel.catalog.api.model.reportdatahealth;

import java.util.ArrayList;
import java.util.List;

/**
 * @author akhawar
 */

public class ReportDataHealthResultModel {

    private ReportDataHealthGroupingModel dataHealthItemInfo;
    private List<ReportDataHealthIntervalDatesModel> dataHealthIntervalDates;

    public ReportDataHealthResultModel() {
        this.dataHealthIntervalDates = new ArrayList<>();
    }

    public ReportDataHealthGroupingModel getDataHealthItemInfo() {
        return dataHealthItemInfo;
    }

    public void setDataHealthItemInfo(ReportDataHealthGroupingModel dataHealthItemInfo) {
        this.dataHealthItemInfo = dataHealthItemInfo;
    }

    public List<ReportDataHealthIntervalDatesModel> getDataHealthIntervalDates() {
        return dataHealthIntervalDates;
    }

    public void setDataHealthIntervalDates(List<ReportDataHealthIntervalDatesModel> dataHealthIntervalDates) {
        this.dataHealthIntervalDates = dataHealthIntervalDates;
    }
}
