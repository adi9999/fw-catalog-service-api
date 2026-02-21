package com.flywheel.catalog.resource.model.pogoldendata;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PoGoldenDataResourceModel {
    private String asin;

    private String vendorCode;

    private String countryOfOrigin;

    private String GTIN;

    private String UPC;

    private String modelNumber;

    private String clientOrderingStatus;

    private Long casePackSize;

    private Double casePriceCost;

    private Boolean active;

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getVendorCode() {
        return vendorCode;
    }

    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
    }

    public String getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public void setCountryOfOrigin(String countryOfOrigin) {
        this.countryOfOrigin = countryOfOrigin;
    }

    public String getGTIN() {
        return GTIN;
    }

    public void setGTIN(String GTIN) {
        this.GTIN = GTIN;
    }

    public String getUPC() {
        return UPC;
    }

    public void setUPC(String UPC) {
        this.UPC = UPC;
    }

    public String getModelNumber() {
        return modelNumber;
    }

    public void setModelNumber(String modelNumber) {
        this.modelNumber = modelNumber;
    }

    public String getClientOrderingStatus() {
        return clientOrderingStatus;
    }

    public void setClientOrderingStatus(String clientOrderingStatus) {
        this.clientOrderingStatus = clientOrderingStatus;
    }

    public Long getCasePackSize() {
        return casePackSize;
    }

    public void setCasePackSize(Long casePackSize) {
        this.casePackSize = casePackSize;
    }

    public Double getCasePriceCost() {
        return casePriceCost;
    }

    public void setCasePriceCost(Double casePriceCost) {
        this.casePriceCost = casePriceCost;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
