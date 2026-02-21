/**
 * 
 */
package com.flywheel.catalog.resource.model.retailhomepage;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fmushtaq
 *
 */
public class RetailHomePageListResourceModel {

	private List<RetailHomePageResourceModel> homePage;

	private RetailHomePageListResourceModel(List<RetailHomePageResourceModel> homePage) {
		this.homePage = homePage;
	}

	@JsonProperty("retailHomePageData")
	public List<RetailHomePageResourceModel> getRetailHomePage() {
		return homePage;
	}

	public static RetailHomePageListResourceModel build(List<RetailHomePageResourceModel> homePage) {
		RetailHomePageListResourceModel retailHomePageListRM = new RetailHomePageListResourceModel(homePage);
		return retailHomePageListRM;
	}

}
