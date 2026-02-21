package com.flywheel.catalog.resource.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class SovQueryPlacementResourceModel {
    private String searchQuery;
    private String placement;
    private List<SovBrandAsinResourceModel> brandSovData;
    private List<SovBrandAsinResourceModel> asinSovData;
    private List<GroupedBrandResourceModel> groupedBrands;

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public String getPlacement() {
        return placement;
    }

    public void setPlacement(String placement) {
        this.placement = placement;
    }

    public List<SovBrandAsinResourceModel> getBrandSovData() {
        return brandSovData;
    }

    public void setBrandSovData(List<SovBrandAsinResourceModel> brandSovData) {
        this.brandSovData = brandSovData;
    }

    public List<SovBrandAsinResourceModel> getAsinSovData() {
        return asinSovData;
    }

    public void setAsinSovData(List<SovBrandAsinResourceModel> asinSovData) {
        this.asinSovData = asinSovData;
    }

    public List<GroupedBrandResourceModel> getGroupedBrands() {
        return groupedBrands;
    }

    public void setGroupedBrands(List<GroupedBrandResourceModel> groupedBrands) {
        this.groupedBrands = groupedBrands;
    }
}
