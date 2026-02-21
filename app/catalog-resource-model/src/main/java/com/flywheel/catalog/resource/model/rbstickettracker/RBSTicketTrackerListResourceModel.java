package com.flywheel.catalog.resource.model.rbstickettracker;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public class RBSTicketTrackerListResourceModel {

	private List<RBSTicketTrackerResourceModel> modelList;

	private RBSTicketTrackerListResourceModel(List<RBSTicketTrackerResourceModel> modelList) {
		this.modelList = modelList;
	}

	public static RBSTicketTrackerListResourceModel build(List<RBSTicketTrackerResourceModel> models) {
		return new RBSTicketTrackerListResourceModel(models);
	}

	public List<RBSTicketTrackerResourceModel> getModelList() {
		return modelList;
	}

	public void setModelList(List<RBSTicketTrackerResourceModel> modelList) {
		this.modelList = modelList;
	}

}
