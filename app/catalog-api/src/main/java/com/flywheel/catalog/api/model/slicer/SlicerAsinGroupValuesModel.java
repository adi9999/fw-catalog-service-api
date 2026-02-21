package com.flywheel.catalog.api.model.slicer;

import java.util.List;

/**
 * @author akhawar
 */
public class SlicerAsinGroupValuesModel {

    private Long asinId;
    private String asin;
    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public String getBusinessUnitName() {
        return businessUnitName;
    }

    public void setBusinessUnitName(String businessUnitName) {
        this.businessUnitName = businessUnitName;
    }

    private Long businessUnitId;
    private String businessUnitName;
    private String asinTitle;
    private String clientAccountName;
    private List<SlicerValuePercentageModel> data;
    private List<String> dateKeys;

    public Long getAsinId() {
        return asinId;
    }

    public void setAsinId(Long asinId) {
        this.asinId = asinId;
    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getAsinTitle() {
        return asinTitle;
    }

    public void setAsinTitle(String asinTitle) {
        this.asinTitle = asinTitle;
    }

    public String getClientAccountName() {
        return clientAccountName;
    }

    public void setClientAccountName(String clientAccountName) {
        this.clientAccountName = clientAccountName;
    }

    public List<SlicerValuePercentageModel> getData() {
        return data;
    }

    public void setData(List<SlicerValuePercentageModel> data) {
        this.data = data;
    }

    public List<String> getDateKeys() {
        return dateKeys;
    }

    public void setDateKeys(List<String> dateKeys) {
        this.dateKeys = dateKeys;
    }
}
