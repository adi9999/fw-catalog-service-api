package com.flywheel.catalog.resource.model.pdp;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author z.shahid
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PdpColumnListResourceModel {

	private List<PdpColumnResourceModel> resourceModels;

	private PdpColumnListResourceModel(List<PdpColumnResourceModel> resourceModels) {
		this.resourceModels = resourceModels;
	}

	public static PdpColumnListResourceModel build(List<PdpColumnResourceModel> resourceModels) {
		return new PdpColumnListResourceModel(resourceModels);
	}

	public List<PdpColumnResourceModel> getResourceModels() {
		return resourceModels;
	}

	public void setResourceModels(List<PdpColumnResourceModel> resourceModels) {
		this.resourceModels = resourceModels;
	}

}
