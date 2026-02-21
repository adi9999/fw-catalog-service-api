package com.flywheel.catalog.resource.model.datadownload;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author mhameed
 *
 */
@JsonInclude(Include.NON_NULL)
public class DataDownloadPreviewResourceModel {

	private String asin;

	private String asinTitle;

	private String clientAccountName;

	private String category;

	private String subCategory;

	private String segment;

	private String downloadDate;

	private List<DataDownloadColumnResourceModel> columns;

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

	public String getDownloadDate() {
		return downloadDate;
	}

	public void setDownloadDate(String downloadDate) {
		this.downloadDate = downloadDate;
	}

	public List<DataDownloadColumnResourceModel> getColumns() {
		return columns;
	}

	public void setColumns(List<DataDownloadColumnResourceModel> columns) {
		this.columns = columns;
	}

}