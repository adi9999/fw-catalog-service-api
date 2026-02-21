package com.flywheel.catalog.resource.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SovAsinResourceModel {

    private String asin;
    private String asinTitle;
    private List<Long> asinRanks;
    private List<Double> asinShares;
    private List<Long> asinCounts;
    private List<Long> keywordCounts;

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

    public List<Long> getAsinRanks() {
        return asinRanks;
    }

    public void setAsinRanks(List<Long> asinRanks) {
        this.asinRanks = asinRanks;
    }

    public List<Double> getAsinShares() {
        return asinShares;
    }

    public void setAsinShares(List<Double> asinShares) {
        this.asinShares = asinShares;
    }

    public List<Long> getAsinCounts() {
        return asinCounts;
    }

    public void setAsinCounts(List<Long> asinCounts) {
        this.asinCounts = asinCounts;
    }

    public List<Long> getKeywordCounts() { return keywordCounts; }

    public void setKeywordCounts(List<Long> keywordCounts) {
        this.keywordCounts = keywordCounts;
    }
}
