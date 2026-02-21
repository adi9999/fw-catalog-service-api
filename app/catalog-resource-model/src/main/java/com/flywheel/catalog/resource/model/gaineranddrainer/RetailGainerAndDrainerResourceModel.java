package com.flywheel.catalog.resource.model.gaineranddrainer;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RetailGainerAndDrainerResourceModel {

    private Long asinId;
    private String asin;
    private String asinTitle;
    private String clientAccountName;
    private String segmentationValue;
    private String productImage;
    private Double currentMetric;
    private Double previousMetric;
    private Double lastMetric;
    private Double currentAsp;
    private Double previousAsp;
    private Double lastAsp;
    private Double segmentPercentShare;
    private Double mtdPacing;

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

    public String getSegmentationValue() {
        return segmentationValue;
    }

    public void setSegmentationValue(String segmentationValue) {
        this.segmentationValue = segmentationValue;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public Double getCurrentMetric() {
        return currentMetric;
    }

    public void setCurrentMetric(Double currentMetric) {
        this.currentMetric = currentMetric;
    }

    public Double getPreviousMetric() {
        return previousMetric;
    }

    public void setPreviousMetric(Double previousMetric) {
        this.previousMetric = previousMetric;
    }

    public Double getLastMetric() {
        return lastMetric;
    }

    public void setLastMetric(Double lastMetric) {
        this.lastMetric = lastMetric;
    }

    public Double getCurrentAsp() {
        return currentAsp;
    }

    public void setCurrentAsp(Double currentAsp) {
        this.currentAsp = currentAsp;
    }

    public Double getPreviousAsp() {
        return previousAsp;
    }

    public void setPreviousAsp(Double previousAsp) {
        this.previousAsp = previousAsp;
    }

    public Double getLastAsp() {
        return lastAsp;
    }

    public void setLastAsp(Double lastAsp) {
        this.lastAsp = lastAsp;
    }

    public Double getSegmentPercentShare() {
        return segmentPercentShare;
    }

    public void setSegmentPercentShare(Double segmentPercentShare) {
        this.segmentPercentShare = segmentPercentShare;
    }

    public Double getMtdPacing() {
        return mtdPacing;
    }

    public void setMtdPacing(Double mtdPacing) {
        this.mtdPacing = mtdPacing;
    }
}
