package com.flywheel.catalog.api.model.pogoldendata;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.commons.model.AbstractModel;

/**
 * @author z.shahid
 *
 */
public class PoGoldenDataModel extends AbstractModel {

	private AsinModel asin;

	private String vendorCode;

	private String countryOfOrigin;

	private String GTIN;

	private String UPC;

	private String modelNumber;

	private String clientOrderingStatus;

	private Long casePackSize;

	private Double casePriceCost;

	private Boolean active;

	private String vendorProductIdentifierType;

	private String sku;

	private String isbn;

	public AsinModel getAsin() {
		return asin;
	}

	public void setAsin(AsinModel asin) {
		this.asin = asin;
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

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public Long getCasePackSize() {
		return casePackSize;
	}

	public void setCasePackSize(Long casePackSize) {
		this.casePackSize = casePackSize;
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
