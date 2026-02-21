package com.flywheel.catalog.resource.model.slicer;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SlicerAsinGroupValuesResourceModel {

    private Long asinId;
    private String asin;

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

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
    private List<SlicerValuePercentageResourceModel> data;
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

    public List<SlicerValuePercentageResourceModel> getData() {
        return data;
    }

    public void setData(List<SlicerValuePercentageResourceModel> data) {
        this.data = data;
    }

    public List<String> getDateKeys() {
        return dateKeys;
    }

    public void setDateKeys(List<String> dateKeys) {
        this.dateKeys = dateKeys;
    }
}
