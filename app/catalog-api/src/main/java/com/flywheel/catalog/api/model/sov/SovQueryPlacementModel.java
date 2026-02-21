package com.flywheel.catalog.api.model.sov;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author akhawar
 */

public class SovQueryPlacementModel {
    private String searchQuery;
    private String placement;
    private List<SovBrandAsinModel> brandSovData;
    private List<SovBrandAsinModel> asinSovData;
    private List<GroupedBrandModel> groupedBrands;
    private final Map<String, SovBrandAsinModel> lookup = new HashMap<>();

    public void addNodeForBrandSov(final String brand, final String colorCode, final Double sharePercentage) {
        if(lookup.containsKey(brand)) {
            SovBrandAsinModel sovBrandAsinModel = lookup.get(brand);
            sovBrandAsinModel.getSharePercentages().add(sharePercentage);
        } else {
            SovBrandAsinModel sovBrandAsinModel = new SovBrandAsinModel();
            sovBrandAsinModel.setBrand(brand);
            sovBrandAsinModel.setColorCode(colorCode);
            sovBrandAsinModel.setSharePercentages(new ArrayList<>());
            sovBrandAsinModel.getSharePercentages().add(sharePercentage);
            lookup.put(brand, sovBrandAsinModel);
            brandSovData.add(sovBrandAsinModel);
        }
    }

    public void addNodeForBrandSov(final String brand, final String colorCode, final Double sharePercentage, Long brandId) {
        if(lookup.containsKey(brand)) {
            SovBrandAsinModel sovBrandAsinModel = lookup.get(brand);
            sovBrandAsinModel.getSharePercentages().add(sharePercentage);
        } else {
            SovBrandAsinModel sovBrandAsinModel = new SovBrandAsinModel();
            sovBrandAsinModel.setBrand(brand);
            sovBrandAsinModel.setColorCode(colorCode);
            sovBrandAsinModel.setSharePercentages(new ArrayList<>());
            sovBrandAsinModel.getSharePercentages().add(sharePercentage);
            sovBrandAsinModel.setBrandId(brandId);
            lookup.put(brand, sovBrandAsinModel);
            brandSovData.add(sovBrandAsinModel);
        }
    }

    public void addNodeForBrandSov(final String brand, final String colorCode, final Double sharePercentage, String groupName, String groupColor, Long groupId, Long brandId) {
        if(lookup.containsKey(brand)) {
            SovBrandAsinModel sovBrandAsinModel = lookup.get(brand);
            sovBrandAsinModel.getSharePercentages().add(sharePercentage);
        } else {
            SovBrandAsinModel sovBrandAsinModel = new SovBrandAsinModel();
            sovBrandAsinModel.setBrand(brand);
            sovBrandAsinModel.setColorCode(colorCode);
            sovBrandAsinModel.setGroupName(groupName);
            sovBrandAsinModel.setGroupColor(groupColor);
            sovBrandAsinModel.setGroupId(groupId);
            sovBrandAsinModel.setBrandId(brandId);
            sovBrandAsinModel.setSharePercentages(new ArrayList<>());
            sovBrandAsinModel.getSharePercentages().add(sharePercentage);
            lookup.put(brand, sovBrandAsinModel);
            brandSovData.add(sovBrandAsinModel);
        }
    }


    public void addNodeForAsinSov(final String brand, final String colorCode, final String asin,
                                  final String asinTitle, final Long rank) {

        if(lookup.containsKey(brand)) {
            SovBrandAsinModel sovBrandAsinModel = lookup.get(brand);
            if(sovBrandAsinModel.getGetAsinLookup().containsKey(asin)) {
                sovBrandAsinModel.getGetAsinLookup().get(asin).getAsinRanks().add(rank);
            }
            else {
                SovAsinModel sovAsinModel = new SovAsinModel();
                sovAsinModel.setAsin(asin);
                sovAsinModel.setAsinTitle(asinTitle);
                sovAsinModel.getAsinRanks().add(rank);
                sovBrandAsinModel.getGetAsinLookup().put(asin, sovAsinModel);
                sovBrandAsinModel.getAsinData().add(sovAsinModel);
            }
        } else {
            final SovBrandAsinModel sovBrandAsinModel = new SovBrandAsinModel();
            sovBrandAsinModel.setBrand(brand);
            sovBrandAsinModel.setColorCode(colorCode);
            sovBrandAsinModel.setAsinData(new ArrayList<>());

            final SovAsinModel sovAsinModel = new SovAsinModel();
            sovAsinModel.setAsin(asin);
            sovAsinModel.setAsinTitle(asinTitle);
            sovAsinModel.getAsinRanks().add(rank);
            sovBrandAsinModel.getGetAsinLookup().put(asin, sovAsinModel);
            sovBrandAsinModel.getAsinData().add(sovAsinModel);

            lookup.put(brand, sovBrandAsinModel);
            asinSovData.add(sovBrandAsinModel);
        }
    }

    public void addNodeForGroupedBrandSov(final String brand, final String colorCode, final Double sharePercentage) {
        if(lookup.containsKey(brand)) {
            SovBrandAsinModel sovBrandAsinModel = lookup.get(brand);
            sovBrandAsinModel.getSharePercentages().add(sharePercentage);
        } else {
            SovBrandAsinModel sovBrandAsinModel = new SovBrandAsinModel();
            sovBrandAsinModel.setBrand(brand);
            sovBrandAsinModel.setColorCode(colorCode);
            sovBrandAsinModel.setSharePercentages(new ArrayList<>());
            sovBrandAsinModel.getSharePercentages().add(sharePercentage);
            lookup.put(brand, sovBrandAsinModel);
            brandSovData.add(sovBrandAsinModel);
        }
    }

    public static SovQueryPlacementModel buildForGroupedBrands(String searchQuery, String placement) {
        SovQueryPlacementModel sovQueryPlacementModel = new SovQueryPlacementModel();
        sovQueryPlacementModel.searchQuery = searchQuery;
        sovQueryPlacementModel.placement = placement;
        sovQueryPlacementModel.groupedBrands = new ArrayList<>();
        return sovQueryPlacementModel;
    }

    public static SovQueryPlacementModel buildForBrandSov(String searchQuery, String placement) {
        SovQueryPlacementModel sovQueryPlacementModel = new SovQueryPlacementModel();
        sovQueryPlacementModel.searchQuery = searchQuery;
        sovQueryPlacementModel.placement = placement;
        sovQueryPlacementModel.brandSovData = new ArrayList<>();
        return sovQueryPlacementModel;
    }

    public static SovQueryPlacementModel buildForAsinSov(String searchQuery, String placement) {
        SovQueryPlacementModel sovQueryPlacementModel = new SovQueryPlacementModel();
        sovQueryPlacementModel.searchQuery = searchQuery;
        sovQueryPlacementModel.placement = placement;
        sovQueryPlacementModel.asinSovData = new ArrayList<>();
        return sovQueryPlacementModel;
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

        if (!SovQueryPlacementModel.class.isAssignableFrom(obj.getClass())) {
            return false;
        }

        final SovQueryPlacementModel other = (SovQueryPlacementModel) obj;

        if(searchQuery != null) {
            return searchQuery.equals(other.searchQuery) && placement != null
                    && placement.equals(other.placement);
        }
        else return placement != null && placement.equals(other.placement);
    }
}
