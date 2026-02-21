/**
 * 
 */
package com.flywheel.catalog.resource.model.scratchpad;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fmushtaq
 *
 */
public class RetailScratchPadListResourceModel {

	private List<RetailScratchPadResourceModel> scratchPadChart;

	private RetailScratchPadListResourceModel(List<RetailScratchPadResourceModel> scratchPadChart) {
		this.scratchPadChart = scratchPadChart;
	}

	@JsonProperty("scratchPadData")
	public List<RetailScratchPadResourceModel> getScratchPad() {
		return scratchPadChart;
	}

	public static RetailScratchPadListResourceModel build(List<RetailScratchPadResourceModel> changeReportStatus) {
		RetailScratchPadListResourceModel spListRM = new RetailScratchPadListResourceModel(changeReportStatus);
		return spListRM;
	}

}
