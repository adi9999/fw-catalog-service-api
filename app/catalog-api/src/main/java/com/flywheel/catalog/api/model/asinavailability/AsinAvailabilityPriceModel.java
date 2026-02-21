/**
 * 
 */
package com.flywheel.catalog.api.model.asinavailability;

import java.math.BigDecimal;
import java.util.List;
import com.flywheel.commons.model.AbstractModel;

/**
 * @author z.shahid
 *
 */
public class AsinAvailabilityPriceModel extends AbstractModel {

	private Long asinId;

	private String region;

	private String asin;

	private String productImage;

	private String asinTitle;

	private BigDecimal lastMonthCogsPercentage;

	private Boolean isPirorityAsin;

	private String uri;

	private String comment;

	private Boolean deletedAsin;
	
	private String clientAccountName;

	private List<AsinAvailabilityPriceInfoModel> asinAvailabilityPriceInfoModelList;

	public static AsinAvailabilityPriceModel build(Long asinId, String region, String asin, String productImage,
			String asinTitle, BigDecimal lastMonthCogsPercentage, Boolean isPirorityAsin, String uri, String comment,
			Boolean deletedAsin, String clientAccountName, List<AsinAvailabilityPriceInfoModel> infoModelList) {

		AsinAvailabilityPriceModel model = new AsinAvailabilityPriceModel();

		model.setAsinId(asinId);
		model.setRegion(region);
		model.setAsin(asin);
		model.setProductImage(productImage);
		model.setAsinTitle(asinTitle);
		model.setLastMonthCogsPercentage(lastMonthCogsPercentage);
		model.setIsPirorityAsin(isPirorityAsin);
		model.setUri(uri);
		model.setComment(comment);
		model.setDeletedAsin(deletedAsin);
		model.setClientAccountName(clientAccountName);
		model.setAsinAvailabilityPriceInfoModelList(infoModelList);

		return model;
	}

	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getProductImage() {
		return productImage;
	}

	public void setProductImage(String productImage) {
		this.productImage = productImage;
	}

	public String getAsinTitle() {
		return asinTitle;
	}

	public void setAsinTitle(String asinTitle) {
		this.asinTitle = asinTitle;
	}

	public Boolean getIsPirorityAsin() {
		return isPirorityAsin;
	}

	public void setIsPirorityAsin(Boolean isPirorityAsin) {
		this.isPirorityAsin = isPirorityAsin;
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public List<AsinAvailabilityPriceInfoModel> getAsinAvailabilityPriceInfoModelList() {
		return asinAvailabilityPriceInfoModelList;
	}

	public void setAsinAvailabilityPriceInfoModelList(
			List<AsinAvailabilityPriceInfoModel> asinAvailabilityPriceInfoModelList) {
		this.asinAvailabilityPriceInfoModelList = asinAvailabilityPriceInfoModelList;
	}

	public BigDecimal getLastMonthCogsPercentage() {
		return lastMonthCogsPercentage;
	}

	public void setLastMonthCogsPercentage(BigDecimal lastMonthCogsPercentage) {
		this.lastMonthCogsPercentage = lastMonthCogsPercentage;
	}

	public Boolean getDeletedAsin() {
		return deletedAsin;
	}

	public void setDeletedAsin(Boolean deletedAsin) {
		this.deletedAsin = deletedAsin;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

}
