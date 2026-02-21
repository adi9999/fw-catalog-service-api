package com.flywheel.catalog.api.model.pogoldendata;

import java.math.BigInteger;
import java.util.List;

import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;

/**
 * @author z.shahid
 *
 */
public class PoGoldenDataSegmentationModel {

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

	private List<SegmentationDetailFragmentModel> segmentationDetailFragments;

	private PoGoldenDataSegmentationModel(Object[] objects) {

		super();

		this.asinId = objects[0] == null ? null : ((BigInteger) objects[0]).longValue();
		this.asin = objects[1] == null ? null : (String) objects[1];
		this.clientAccountName = objects[2] == null ? null : (String) objects[2];
		this.vendorCode = objects[3] == null ? null : (String) objects[3];
		this.latestTitle = objects[4] == null ? null : (String) objects[4];
		this.asinUrl = objects[5] == null ? null : (String) objects[5];
		this.countryOfOrigin = objects[6] == null ? null : (String) objects[6];		
		this.GTIN = objects[7] == null ? null : (String) objects[7];
		this.UPC = objects[8] == null ? null : (String) objects[8];
		this.modelNumber = objects[9] == null ? null : (String) objects[9];
		this.clientOrderingStatus = objects[10] == null ? null : (String) objects[10];
		this.casePackSize = objects[11] == null ? null : ((BigInteger) objects[11]).longValue();
		this.casePriceCost = objects[12] == null ? null : (Double) objects[12];
		this.vendorProductIdentifierType = objects [13] == null ? null : (String) objects[13];
		this.sku = objects [14] == null ? null : (String) objects[14];
		this.isbn = objects [15] == null ? null : (String) objects[15];

	}

	public static PoGoldenDataSegmentationModel build(Object[] objects) {
		return new PoGoldenDataSegmentationModel(objects);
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

	public String getLatestTitle() {
		return latestTitle;
	}

	public void setLatestTitle(String latestTitle) {
		this.latestTitle = latestTitle;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}
	
	

	public String getVendorCode() {
		return vendorCode;
	}

	public void setVendorCode(String vendorCode) {
		this.vendorCode = vendorCode;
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

	public List<SegmentationDetailFragmentModel> getSegmentationDetailFragments() {
		return segmentationDetailFragments;
	}

	public void setSegmentationDetailFragments(List<SegmentationDetailFragmentModel> segmentationDetailFragments) {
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
