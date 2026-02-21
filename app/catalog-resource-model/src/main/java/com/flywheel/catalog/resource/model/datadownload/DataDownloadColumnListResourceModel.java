package com.flywheel.catalog.resource.model.datadownload;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 
 * @author mhameed
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataDownloadColumnListResourceModel {

	private List<DataDownloadColumnResourceModel> columnsList;

	public static DataDownloadColumnListResourceModel build(List<DataDownloadColumnResourceModel> columnsList) {
		DataDownloadColumnListResourceModel resourceModelList = new DataDownloadColumnListResourceModel(columnsList);
		return resourceModelList;
	}

	private DataDownloadColumnListResourceModel(List<DataDownloadColumnResourceModel> columnsList) {
		this.columnsList = columnsList;
	}

	public List<DataDownloadColumnResourceModel> getColumnsList() {
		return columnsList;
	}

}