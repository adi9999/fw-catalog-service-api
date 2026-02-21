package com.flywheel.catalog.api.model.sov;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author aasghar
 */

public class ManufacturerSovQueryPlacementModel {
	
	private String searchQuery;
	
	private String placement;
	
	private List<ManufacturerSovAsinModel> manufacturerData;
	
	private Map<String, ManufacturerSovAsinModel> lookup = new HashMap<>();

	/**
	 * @return the searchQuery
	 */
	public String getSearchQuery() {
		return searchQuery;
	}

	/**
	 * @param searchQuery the searchQuery to set
	 */
	public void setSearchQuery(String searchQuery) {
		this.searchQuery = searchQuery;
	}

	/**
	 * @return the placement
	 */
	public String getPlacement() {
		return placement;
	}

	/**
	 * @param placement the placement to set
	 */
	public void setPlacement(String placement) {
		this.placement = placement;
	}

	/**
	 * @return the manufacturerData
	 */
	public List<ManufacturerSovAsinModel> getManufacturerData() {
		return manufacturerData;
	}

	/**
	 * @param manufacturerData the manufacturerData to set
	 */
	public void setManufacturerData(List<ManufacturerSovAsinModel> manufacturerData) {
		this.manufacturerData = manufacturerData;
	}
	
	public static ManufacturerSovQueryPlacementModel buildForManufacturerSov(String searchQuery, String placement) {
        ManufacturerSovQueryPlacementModel manufacturerSovQueryPlacementModel = new ManufacturerSovQueryPlacementModel();
        manufacturerSovQueryPlacementModel.searchQuery = searchQuery;
        manufacturerSovQueryPlacementModel.placement = placement;
        manufacturerSovQueryPlacementModel.manufacturerData = new ArrayList<>();
        
        return manufacturerSovQueryPlacementModel;
    }
	
	public void addNodeForManufacturerSov(String manufacturer, String colorCode, Double sharePercentage) {
        if (lookup.containsKey(manufacturer)) {
            ManufacturerSovAsinModel manufacturerSovAsinModel = lookup.get(manufacturer);
            manufacturerSovAsinModel.getSharePercentages().add(sharePercentage);
        } else {
        	ManufacturerSovAsinModel manufacturerSovAsinModel = new ManufacturerSovAsinModel();
        	manufacturerSovAsinModel.setManufacturer(manufacturer);
        	manufacturerSovAsinModel.setColorCode(colorCode);
        	manufacturerSovAsinModel.setSharePercentages(new ArrayList<>());
        	manufacturerSovAsinModel.getSharePercentages().add(sharePercentage);
            lookup.put(manufacturer, manufacturerSovAsinModel);
            
            this.manufacturerData.add(manufacturerSovAsinModel);
        }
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

        if (!ManufacturerSovQueryPlacementModel.class.isAssignableFrom(obj.getClass())) {
            return false;
        }

        final ManufacturerSovQueryPlacementModel other = (ManufacturerSovQueryPlacementModel) obj;

        return searchQuery != null && searchQuery.equals(other.searchQuery) && placement != null
                && placement.equals(other.placement);
    }

}
