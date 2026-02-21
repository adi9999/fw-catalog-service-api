package com.flywheel.catalog.resource.model.asinavailibilty;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author z.shahid
 *
 */
@JsonInclude(Include.NON_NULL)
public class AsinAvailabilityPriceResourceModel {

	private Long asinId;

	private String region;

	private String asin;

	// private Long actionId;

	private String productImage;

	private String asinTitle;

	private BigDecimal lastMonthCogsPercentage;

	private Boolean isPirorityAsin;

	private String uri;

	private String comment;

	private Boolean deletedAsin;

	private String clientAccountName;

	private List<AsinAvailabilityPriceInfoResourceModel> asinAvailabilityPriceInfoModelList;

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

	public BigDecimal getLastMonthCogsPercentage() {
		return lastMonthCogsPercentage;
	}

	public void setLastMonthCogsPercentage(BigDecimal lastMonthCogsPercentage) {
		this.lastMonthCogsPercentage = lastMonthCogsPercentage;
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

	public Boolean getDeletedAsin() {
		return deletedAsin;
	}

	public void setDeletedAsin(Boolean deletedAsin) {
		this.deletedAsin = deletedAsin;
	}

	public List<AsinAvailabilityPriceInfoResourceModel> getAsinAvailabilityPriceInfoModelList() {
		return asinAvailabilityPriceInfoModelList;
	}

	public void setAsinAvailabilityPriceInfoModelList(
			List<AsinAvailabilityPriceInfoResourceModel> asinAvailabilityPriceInfoModelList) {
		this.asinAvailabilityPriceInfoModelList = asinAvailabilityPriceInfoModelList;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

}
