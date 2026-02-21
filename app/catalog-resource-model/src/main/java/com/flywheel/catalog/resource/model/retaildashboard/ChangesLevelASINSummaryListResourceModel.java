/**
 * 
 */
package com.flywheel.catalog.resource.model.retaildashboard;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fmushtaq
 *
 */
public class ChangesLevelASINSummaryListResourceModel {

	private List<ChangesLevelASINSummaryResourceModel> asinSummary;

	private ChangesLevelASINSummaryListResourceModel(List<ChangesLevelASINSummaryResourceModel> asinSummary) {
		this.asinSummary = asinSummary;
	}

	@JsonProperty("changesLevelASINSummaryData")
	public List<ChangesLevelASINSummaryResourceModel> getChangesLevelASINSummary() {
		return asinSummary;
	}

	public static ChangesLevelASINSummaryListResourceModel build(
			List<ChangesLevelASINSummaryResourceModel> asinSummary) {
		ChangesLevelASINSummaryListResourceModel listRM = new ChangesLevelASINSummaryListResourceModel(asinSummary);
		return listRM;
	}

}
