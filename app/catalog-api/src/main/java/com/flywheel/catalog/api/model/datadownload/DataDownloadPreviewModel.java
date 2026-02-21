package com.flywheel.catalog.api.model.datadownload;

import java.util.List;

/**
 * 
 * @author mhameed
 *
 */
public class DataDownloadPreviewModel {

	private String asin;

	private String asinTitle;

	private String clientAccountName;

	private String category;

	private String subCategory;

	private String segment;

	private String downloadDate;

	private List<DataDownloadColumnModel> columns;

	public static DataDownloadPreviewModel build(String asin, String asinTitle, String clientAccountName,
			String category, String subCategory, String segment, String downloadDate,
			List<DataDownloadColumnModel> columns) {

		DataDownloadPreviewModel model = new DataDownloadPreviewModel();
		model.setAsin(asin);
		model.setAsinTitle(asinTitle);
		model.setClientAccountName(clientAccountName);
		model.setCategory(category);
		model.setSubCategory(subCategory);
		model.setSegment(segment);
		model.setDownloadDate(downloadDate);
		model.setColumns(columns);

		return model;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getAsinTitle() {
		return asinTitle;
	}

	public void setAsinTitle(String asinTitle) {
		this.asinTitle = asinTitle;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getSubCategory() {
		return subCategory;
	}

	public void setSubCategory(String subCategory) {
		this.subCategory = subCategory;
	}

	public String getSegment() {
		return segment;
	}

	public void setSegment(String segment) {
		this.segment = segment;
	}

	public List<DataDownloadColumnModel> getColumns() {
		return columns;
	}

	public void setColumns(List<DataDownloadColumnModel> columns) {
		this.columns = columns;
	}

	public String getDownloadDate() {
		return downloadDate;
	}

	public void setDownloadDate(String downloadDate) {
		this.downloadDate = downloadDate;
	}

}