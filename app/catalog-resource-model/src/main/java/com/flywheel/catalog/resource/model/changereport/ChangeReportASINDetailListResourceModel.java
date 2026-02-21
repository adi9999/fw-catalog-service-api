/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportASINDetailListResourceModel {
	
	private List<ChangeReportASINDetailResourceModel> changeReportASINDetail;

	private ChangeReportASINDetailListResourceModel (List<ChangeReportASINDetailResourceModel> changeReportASINDetail) {
		this.changeReportASINDetail = changeReportASINDetail;
	}

	@JsonProperty("changeReportASINDetailData")
	public List<ChangeReportASINDetailResourceModel> getChangeReportASINDetail() {
		return changeReportASINDetail;
	}

	public static ChangeReportASINDetailListResourceModel build(List<ChangeReportASINDetailResourceModel> changeReportASINDetail) {
		ChangeReportASINDetailListResourceModel crsListRM = new ChangeReportASINDetailListResourceModel(changeReportASINDetail);
		return crsListRM;
	}

}
