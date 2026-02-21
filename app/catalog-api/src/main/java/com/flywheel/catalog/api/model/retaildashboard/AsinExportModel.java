package com.flywheel.catalog.api.model.retaildashboard;

public class AsinExportModel {

	Long asinId;

	String asin;

	String RBSTicketNumber;

	String comment;

	public static AsinExportModel build(Long asinId, String asin) {

		AsinExportModel model = new AsinExportModel();
		model.setAsinId(asinId);
		model.setAsin(asin);
		model.setRBSTicketNumber("");
		model.setComment("");

		return model;
	}

	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getRBSTicketNumber() {
		return RBSTicketNumber;
	}

	public void setRBSTicketNumber(String rBSTicketNumber) {
		RBSTicketNumber = rBSTicketNumber;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

}
