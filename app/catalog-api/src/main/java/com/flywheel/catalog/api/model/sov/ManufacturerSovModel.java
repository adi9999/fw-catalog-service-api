package com.flywheel.catalog.api.model.sov;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author aasghar
 */

public class ManufacturerSovModel {

	private List<String> dateTime = new ArrayList<>();
	
	private List<ManufacturerSovQueryPlacementModel> manufacturerSovData  = new ArrayList<>();
	
	/**
	 * @return the dateTime
	 */
	public List<String> getDateTime() {
		return dateTime;
	}

	/**
	 * @param dateTime the dateTime to set
	 */
	public void setDateTime(List<String> dateTime) {
		this.dateTime = dateTime;
	}

	/**
	 * @return the manufacturerSovData
	 */
	public List<ManufacturerSovQueryPlacementModel> getManufacturerSovData() {
		return manufacturerSovData;
	}

	/**
	 * @param manufacturerSovData the manufacturerSovData to set
	 */
	public void setManufacturerSovData(List<ManufacturerSovQueryPlacementModel> manufacturerSovData) {
		this.manufacturerSovData = manufacturerSovData;
	}
	
	public void removeDuplicateNodes() {
        this.manufacturerSovData = this.manufacturerSovData.stream().distinct().collect(Collectors.toList());
    }

    /**
     * @param searchQueries
     * @param placements
     */
    public void sortByOrderOfQueriesAndPlacements(List<String> searchQueries, List<String> placements) {
        Comparator<ManufacturerSovQueryPlacementModel> bySearchQuery =  Comparator.comparing(x -> searchQueries.indexOf(x.getSearchQuery()));
        Comparator<ManufacturerSovQueryPlacementModel> byPlacement = Comparator.comparing(x -> placements.indexOf(x.getPlacement()));
        this.manufacturerSovData.sort(bySearchQuery.thenComparing(byPlacement));
    }
	
}
