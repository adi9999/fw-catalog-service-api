package com.flywheel.catalog.api.model.sov;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AsinSovQueryPlacementModel {
    private String searchQuery;
    private String placement;
    private List<SovBrandAsinModel> brandSovData;
    private List<SovBrandAsinModel> asinSovData;
    private List<GroupedBrandModel> groupedBrands;
    private final Map<String, SovBrandAsinModel> lookup = new HashMap<>();

    public void addNodeForAsinSov(final String asin,final Double asinShare, final Long asinCount, final Long keywordCount) {

        if(lookup.containsKey(asin)) {
            SovBrandAsinModel sovBrandAsinModel = lookup.get(asin);
            if(sovBrandAsinModel.getGetAsinLookup().containsKey(asin)) {
                sovBrandAsinModel.getGetAsinLookup().get(asin).getAsinShares().add(asinShare);
                sovBrandAsinModel.getGetAsinLookup().get(asin).getAsinCounts().add(asinCount);
                sovBrandAsinModel.getGetAsinLookup().get(asin).getKeywordCounts().add(keywordCount);
            }
            else {
                SovAsinModel sovAsinModel = new SovAsinModel();
                sovAsinModel.setAsin(asin);
             //   sovAsinModel.setAsinTitle(asinTitle);
                sovAsinModel.getAsinShares().add(asinShare);
                sovAsinModel.getAsinCounts().add(asinCount);
                sovAsinModel.getKeywordCounts().add(keywordCount);
                sovBrandAsinModel.getGetAsinLookup().put(asin, sovAsinModel);
                sovBrandAsinModel.getAsinData().add(sovAsinModel);
            }
        } else {
            final SovBrandAsinModel sovBrandAsinModel = new SovBrandAsinModel();
//            sovBrandAsinModel.setBrand(brand);
//            sovBrandAsinModel.setColorCode(colorCode);
            sovBrandAsinModel.setAsinData(new ArrayList<>());

            final SovAsinModel sovAsinModel = new SovAsinModel();
            sovAsinModel.setAsin(asin);
         //   sovAsinModel.setAsinTitle(asinTitle);
            sovAsinModel.getAsinShares().add(asinShare);
            sovAsinModel.getAsinCounts().add(asinCount);
            sovAsinModel.getKeywordCounts().add(keywordCount);
            sovBrandAsinModel.getGetAsinLookup().put(asin, sovAsinModel);
            sovBrandAsinModel.getAsinData().add(sovAsinModel);

            lookup.put(asin, sovBrandAsinModel);
            asinSovData.add(sovBrandAsinModel);
        }
    }

    public static AsinSovQueryPlacementModel buildForAsinSov(String searchQuery, String placement) {
        AsinSovQueryPlacementModel asinSovQueryPlacementModel = new AsinSovQueryPlacementModel();
        asinSovQueryPlacementModel.searchQuery = searchQuery;
        asinSovQueryPlacementModel.placement = placement;
        asinSovQueryPlacementModel.asinSovData = new ArrayList<>();
        return asinSovQueryPlacementModel;
    }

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

    public List<SovBrandAsinModel> getBrandSovData() {
        return brandSovData;
    }

    public void setBrandSovData(List<SovBrandAsinModel> brandSovData) {
        this.brandSovData = brandSovData;
    }

    public List<SovBrandAsinModel> getAsinSovData() {
        return asinSovData;
    }

    public void setAsinSovData(List<SovBrandAsinModel> asinSovData) {
        this.asinSovData = asinSovData;
    }

    public List<GroupedBrandModel> getGroupedBrands() {
        return groupedBrands;
    }

    public void setGroupedBrands(List<GroupedBrandModel> groupedBrands) {
        this.groupedBrands = groupedBrands;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((searchQuery == null) ? 0 : searchQuery.hashCode());
        result = prime * result + ((placement == null) ? 0 : placement.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (!AsinSovQueryPlacementModel.class.isAssignableFrom(obj.getClass())) {
            return false;
        }

        final AsinSovQueryPlacementModel other = (AsinSovQueryPlacementModel) obj;

        if(searchQuery != null) {
            return searchQuery.equals(other.searchQuery) && placement != null
                    && placement.equals(other.placement);
        }
        else return placement != null && placement.equals(other.placement);
    }
}
