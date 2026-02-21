package com.flywheel.catalog.resource.model.pdp;

import java.util.List;

/**
 * @author z.shahid
 *
 */
public class PdpDownloadPreviewResourceModel {

	String asin;

	String asinTitle;

	private String clientAccountName;

	String category;

	String subCategory;

	String segment;

	String date;

	List<PdpColumnResourceModel> columns;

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

	public List<PdpColumnResourceModel> getColumns() {
		return columns;
	}

	public void setColumns(List<PdpColumnResourceModel> columns) {
		this.columns = columns;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

}
