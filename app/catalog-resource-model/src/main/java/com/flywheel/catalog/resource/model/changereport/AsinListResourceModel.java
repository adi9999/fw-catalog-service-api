package com.flywheel.catalog.resource.model.changereport;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author mhameed
 *
 */
@JsonInclude(Include.NON_NULL)
public class AsinListResourceModel {

	private List<String> asins;

	private AsinListResourceModel(List<String> asins) {
		this.asins = asins;
	}

	public List<String> getChangeReports() {
		return asins;
	}

	public static AsinListResourceModel build(List<String> asins) {
		AsinListResourceModel ChangeReportListRM = new AsinListResourceModel(asins);
		return ChangeReportListRM;
	}
}
