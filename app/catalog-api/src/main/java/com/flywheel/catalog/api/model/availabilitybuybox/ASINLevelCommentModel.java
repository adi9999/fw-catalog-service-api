/**
 * 
 */
package com.flywheel.catalog.api.model.availabilitybuybox;

/**
 * @author fmushtaq
 *
 */
public class ASINLevelCommentModel {

	private String asin;

	private String productTitle;

	private Boolean isPriorityASIN;

	private String productImage;

	private String comment;

	public static ASINLevelCommentModel build(String asin, String productTitle, Boolean isPriorityASIN,
			String productImage, String comment) {

		ASINLevelCommentModel model = new ASINLevelCommentModel();
		model.setAsin(asin);
		model.setProductTitle(productTitle);
		model.setIsPriorityASIN(isPriorityASIN);
		model.setProductImage(productImage);
		model.setComment(comment);
		return model;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getProductTitle() {
		return productTitle;
	}

	public void setProductTitle(String productTitle) {
		this.productTitle = productTitle;
	}

	public Boolean getIsPriorityASIN() {
		return isPriorityASIN;
	}

	public void setIsPriorityASIN(Boolean isPriorityASIN) {
		this.isPriorityASIN = isPriorityASIN;
	}

	public String getProductImage() {
		return productImage;
	}

	public void setProductImage(String productImage) {
		this.productImage = productImage;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

}
