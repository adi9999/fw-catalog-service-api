package com.flywheel.catalog.api.model.summarytable;

import com.flywheel.catalog.api.model.scratchpad.SummaryChangeModel;

import java.util.Map;

/**
 * @author z.tariq
 */

public class SummaryTableResponseModel {

    private SummaryTableModel summary;
    private SummaryTableModel previousSummary;
    private Map<String, SummaryChangeModel> changeMap;

    public SummaryTableResponseModel() {

    }

    public SummaryTableModel getSummary() {
        return summary;
    }

    public void setSummary(SummaryTableModel summary) {
        this.summary = summary;
    }

    public SummaryTableModel getPreviousSummary() {
        return previousSummary;
    }

    public void setPreviousSummary(SummaryTableModel previousSummary) {
        this.previousSummary = previousSummary;
    }

    public Map<String, SummaryChangeModel> getChangeMap() {
        return changeMap;
    }

    public void setChangeMap(Map<String, SummaryChangeModel> changeMap) {
        this.changeMap = changeMap;
    }
}
