package com.flywheel.catalog.api.model.pdp;

import java.util.List;

/**
 * @author z.shahid
 * 
 */

public class PdpDownloadPreviewModel {

	String asin;

	String asinTitle;

	private String clientAccountName;

	String category;

	String subCategory;

	String segment;

	String date;

	List<PdpColumnModel> columns;

	public static PdpDownloadPreviewModel build(String asin, String asinTitle, String clientAccountName,
			String category, String subCategory, String segment, String date, List<PdpColumnModel> columns) {
		PdpDownloadPreviewModel model = new PdpDownloadPreviewModel();
		model.setAsin(asin);
		model.setAsinTitle(asinTitle);
		model.setClientAccountName(clientAccountName);
		model.setCategory(category);
		model.setSubCategory(subCategory);
		model.setSegment(segment);
		model.setDate(date);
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

	public List<PdpColumnModel> getColumns() {
		return columns;
	}

	public void setColumns(List<PdpColumnModel> columns) {
		this.columns = columns;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

}
