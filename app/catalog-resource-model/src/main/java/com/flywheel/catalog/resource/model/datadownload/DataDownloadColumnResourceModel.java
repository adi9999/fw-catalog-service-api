package com.flywheel.catalog.resource.model.datadownload;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 
 * @author mhameed
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataDownloadColumnResourceModel {

	private String value;

	private String label;

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

}