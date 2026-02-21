package com.flywheel.catalog.resource.model.segmentation.pogoldendata;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.flywheel.catalog.resource.model.segmentation.SegmentationDetailFragmentResourceModel;

/**
 * @author z.shahid
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PoGoldenDataSegmentationResourceModel {

	private Long asinId;

	private String asin;

	private String asinUrl;

	private String latestTitle;

	private String clientAccountName;

	private String vendorCode;

	private String countryOfOrigin;

	private String GTIN;

	private String UPC;

	private String modelNumber;

	private String clientOrderingStatus;

	private Long casePackSize;

	private Double casePriceCost;

	private String vendorProductIdentifierType;

	private String sku;

	private String isbn;

	private List<SegmentationDetailFragmentResourceModel> segmentationDetailFragments;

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

	public String getLatestTitle() {
		return latestTitle;
	}

	public void setLatestTitle(String latestTitle) {
		this.latestTitle = latestTitle;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public String getVendorCode() {
		return vendorCode;
	}

	public void setVendorCode(String vendorCode) {
		this.vendorCode = vendorCode;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public String getCountryOfOrigin() {
		return countryOfOrigin;
	}

	public void setCountryOfOrigin(String countryOfOrigin) {
		this.countryOfOrigin = countryOfOrigin;
	}

	public String getGTIN() {
		return GTIN;
	}

	public void setGTIN(String gTIN) {
		GTIN = gTIN;
	}

	public String getUPC() {
		return UPC;
	}

	public void setUPC(String uPC) {
		UPC = uPC;
	}

	public String getModelNumber() {
		return modelNumber;
	}

	public void setModelNumber(String modelNumber) {
		this.modelNumber = modelNumber;
	}

	public String getClientOrderingStatus() {
		return clientOrderingStatus;
	}

	public void setClientOrderingStatus(String clientOrderingStatus) {
		this.clientOrderingStatus = clientOrderingStatus;
	}

	public Double getCasePriceCost() {
		return casePriceCost;
	}

	public void setCasePriceCost(Double casePriceCost) {
		this.casePriceCost = casePriceCost;
	}

	public List<SegmentationDetailFragmentResourceModel> getSegmentationDetailFragments() {
		return segmentationDetailFragments;
	}

	public void setSegmentationDetailFragments(
			List<SegmentationDetailFragmentResourceModel> segmentationDetailFragments) {
		this.segmentationDetailFragments = segmentationDetailFragments;
	}

	public Long getCasePackSize() {
		return casePackSize;
	}

	public void setCasePackSize(Long casePackSize) {
		this.casePackSize = casePackSize;
	}

	public String getAsinUrl() {
		return asinUrl;
	}

	public void setAsinUrl(String asinUrl) {
		this.asinUrl = asinUrl;
	}

	public String getVendorProductIdentifierType() {
		return vendorProductIdentifierType;
	}

	public void setVendorProductIdentifierType(String vendorProductIdentifierType) {
		this.vendorProductIdentifierType = vendorProductIdentifierType;
	}

	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}
}
