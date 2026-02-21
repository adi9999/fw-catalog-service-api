package com.flywheel.catalog.resource.model.sov;

/**
 * @author akhawar
 */
public class SovTabularResourceModel {

    private String searchTerm;
    private String date;
    private Long sfr;
    private Double weight;

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Long getSfr() {
        return sfr;
    }

    public void setSfr(Long sfr) {
        this.sfr = sfr;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }
}
