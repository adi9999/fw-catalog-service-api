package com.flywheel.catalog.api.model.gaineranddrainer;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author akhawar
 */

public class RetailGainerAndDrainerModel {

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
    private Double difference;

    public RetailGainerAndDrainerModel(){

    }

    private RetailGainerAndDrainerModel(Map<String, Object> entry){

        super();

        asinId = (Long) entry.getOrDefault("asinId", null);
        asin = (String) entry.getOrDefault("asin", null);
        asinTitle = (String) entry.getOrDefault("asin_title", null);
        clientAccountName = (String) entry.getOrDefault("client_account_name", null);
        segmentationValue = (String) entry.getOrDefault("segmentation_value", null);
        productImage = (String) entry.getOrDefault("product_image", null);

        try{
            currentMetric = entry.getOrDefault("sumCurrent", null) == null ? null : ((BigDecimal) entry.get("sumCurrent")).doubleValue();
        } catch (java.lang.ClassCastException ex){
            currentMetric = entry.getOrDefault("sumCurrent", null) == null ? null : ((Long) entry.get("sumCurrent")).doubleValue();
        }

        try{
            previousMetric = entry.getOrDefault("sumPrevious", null) == null ? null : ((BigDecimal) entry.get("sumPrevious")).doubleValue();
        } catch (java.lang.ClassCastException ex){
            previousMetric = entry.getOrDefault("sumPrevious", null) == null ? null : ((Long) entry.get("sumPrevious")).doubleValue();
        }

        try{
            lastMetric = entry.getOrDefault("sumLast", null) == null ? null : ((BigDecimal) entry.get("sumLast")).doubleValue();
        } catch (java.lang.ClassCastException ex){
            lastMetric = entry.getOrDefault("sumLast", null) == null ? null : ((Long) entry.get("sumLast")).doubleValue();
        }

        segmentPercentShare = entry.getOrDefault("percentageOfTotal", null) == null ? null : ((BigDecimal) entry.get("percentageOfTotal")).doubleValue();
        currentAsp = entry.getOrDefault("aspCurrent", null) == null ? null : ((BigDecimal) entry.get("aspCurrent")).doubleValue();
        previousAsp = entry.getOrDefault("aspPrevious", null) == null ? null : ((BigDecimal) entry.get("aspPrevious")).doubleValue();
        lastAsp = entry.getOrDefault("aspLast", null) == null ? null : ((BigDecimal) entry.get("aspLast")).doubleValue();
        difference = entry.getOrDefault("difference", null) == null ? null : ((BigDecimal) entry.get("difference")).doubleValue();
    }

    public static RetailGainerAndDrainerModel build(Map<String, Object> entry){
        return new RetailGainerAndDrainerModel(entry);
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

    public Double getDifference() {
        return difference;
    }

    public void setDifference(Double difference) {
        this.difference = difference;
    }
}
