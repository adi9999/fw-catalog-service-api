package com.flywheel.catalog.resource.model.datadownload;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author mhameed
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataDownloadPreviewListResourceModel {

	private List<DataDownloadPreviewResourceModel> dataList;

	public static DataDownloadPreviewListResourceModel build(List<DataDownloadPreviewResourceModel> dataList) {
		DataDownloadPreviewListResourceModel resourceModelList = new DataDownloadPreviewListResourceModel(dataList);
		return resourceModelList;
	}

	private DataDownloadPreviewListResourceModel(List<DataDownloadPreviewResourceModel> dataList) {
		this.dataList = dataList;
	}

	public List<DataDownloadPreviewResourceModel> getDataList() {
		return dataList;
	}

}