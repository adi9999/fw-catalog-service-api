package com.flywheel.catalog.resource.model.scratchpad;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RetailAsinLevelScratchpadResourceModel {
    private Long asinId;
    private String asin;
    private String title;

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public String getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(String businessUnit) {
        this.businessUnit = businessUnit;
    }

    private Long businessUnitId;
    private String businessUnit;
    private String clientAccountName;
    private RetailAsinLevelScratchpadMetricsResourceModel asinScratchpadData;

    public RetailAsinLevelScratchpadResourceModel() {
        asinScratchpadData = new RetailAsinLevelScratchpadMetricsResourceModel();
    }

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getClientAccountName() {
        return clientAccountName;
    }

    public void setClientAccountName(String clientAccountName) {
        this.clientAccountName = clientAccountName;
    }

    public RetailAsinLevelScratchpadMetricsResourceModel getAsinScratchpadData() {
        return asinScratchpadData;
    }

    public void setAsinScratchpadData(RetailAsinLevelScratchpadMetricsResourceModel asinScratchpadData) {
        this.asinScratchpadData = asinScratchpadData;
    }
}
