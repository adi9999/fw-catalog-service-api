package com.flywheel.catalog.api.model.sov;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.SortedMap;

/**
* @author oharoon
*
*/

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReverseSovPlacementGroupingModel
{
	private String placement;

	private SortedMap<String, String> datesAndShares;

	private SortedMap<String, String> datesAndBrandCounts;

	private SortedMap<String, String> datesAndKeywordCounts;

	public String getPlacement()
	{
		return placement;
	}

	public void setPlacement(String placement)
	{
		this.placement = placement;
	}

	public SortedMap<String, String> getDatesAndShares() {
		return datesAndShares;
	}

	public void setDatesAndShares(SortedMap<String, String> datesAndShares) {
		this.datesAndShares = datesAndShares;
	}

	public SortedMap<String, String> getDatesAndBrandCounts() {
		return datesAndBrandCounts;
	}

	public void setDatesAndBrandCounts(SortedMap<String, String> datesAndBrandCounts) {
		this.datesAndBrandCounts = datesAndBrandCounts;
	}

	public SortedMap<String, String> getDatesAndKeywordCounts() {
		return datesAndKeywordCounts;
	}

	public void setDatesAndKeywordCounts(SortedMap<String, String> datesAndKeywordCounts) {
		this.datesAndKeywordCounts = datesAndKeywordCounts;
	}
}
