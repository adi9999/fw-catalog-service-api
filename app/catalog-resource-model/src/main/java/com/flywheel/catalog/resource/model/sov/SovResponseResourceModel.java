package com.flywheel.catalog.resource.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SovResponseResourceModel {

    private SovResourceModel brandSov;
    private SovResourceModel asinSov;
    private List<SovTabularResourceModel> placementTabularData;
    private String zipCode;
    private String fulFillmentType;

    public SovResourceModel getBrandSov() {
        return brandSov;
    }

    public void setBrandSov(SovResourceModel brandSov) {
        this.brandSov = brandSov;
    }

    public SovResourceModel getAsinSov() {
        return asinSov;
    }

    public void setAsinSov(SovResourceModel asinSov) {
        this.asinSov = asinSov;
    }

    public List<SovTabularResourceModel> getPlacementTabularData() {
        return placementTabularData;
    }

    public void setPlacementTabularData(List<SovTabularResourceModel> placementTabularData) {
        this.placementTabularData = placementTabularData;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getFulFillmentType() {
        return fulFillmentType;
    }

    public void setFulFillmentType(String fulFillmentType) {
        this.fulFillmentType = fulFillmentType;
    }
}
