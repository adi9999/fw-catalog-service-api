/**
 * 
 */
package com.flywheel.catalog.resource.model.asinavailibilty;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author z.shahid
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinAvailabilityPriceListResourceModel {

	private List<AsinAvailabilityPriceResourceModel> resourceModels;

	private AsinAvailabilityPriceListResourceModel(List<AsinAvailabilityPriceResourceModel> resourceModels) {

		this.resourceModels = resourceModels;
	}

	public static AsinAvailabilityPriceListResourceModel build(List<AsinAvailabilityPriceResourceModel> resourceModels) {
	
		return new AsinAvailabilityPriceListResourceModel(resourceModels);
	}
	
	public List<AsinAvailabilityPriceResourceModel> getResourceModels() {
		return resourceModels;
	}

	public void setResourceModels(List<AsinAvailabilityPriceResourceModel> resourceModels) {
		this.resourceModels = resourceModels;
	}

}
