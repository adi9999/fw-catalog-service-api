package com.flywheel.catalog.persistence.entity;

import javax.persistence.*;

import org.hibernate.annotations.Type;

import com.flywheel.catalog.persistence.entity.asin.AsinEntity;
import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author z.shahid
 *
 */
@Entity
@Table(name = "T_PO_GOLDEN_DATA")
@NamedQueries({ @NamedQuery(query = "SELECT pogde FROM PoGoldenDataEntity pogde " + "WHERE pogde.active = true "
		+ "AND pogde.asin.id IN :asinIds", name = PoGoldenDataEntity.GET_PO_GOLDEN_DATA),
		@NamedQuery(query = "SELECT pogde FROM PoGoldenDataEntity pogde " + "WHERE pogde.active = true "
				+ "AND pogde.asin.id = :asinIds", name = PoGoldenDataEntity.GET_PO_GOLDEN_DATA_BY_ASIN_ID)})
public class PoGoldenDataEntity extends AbstractEntity {

	public static final String GET_PO_GOLDEN_DATA = "GET_PO_GOLDEN_DATA";

	public static final String GET_PO_GOLDEN_DATA_BY_ASIN_ID = "GET_PO_GOLDEN_DATA_BY_ASIN_ID";

	private AsinEntity asin;

	private String GTIN;

	private String UPC;

	private String modelNumber;

	private String clientOrderingStatus;

	private Long casePackSize;

	private Double casePriceCost;

	private String vendorProductIdentifierType;

	private String sku;

	private String isbn;

	private Boolean active;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ASIN_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_PO_GOLDEN_DATA_TO_ASIN"))
	public AsinEntity getAsin() {
		return asin;
	}

	public void setAsin(AsinEntity asin) {
		this.asin = asin;
	}

	@Column(name = "GTIN")
	public String getGTIN() {
		return GTIN;
	}

	public void setGTIN(String gTIN) {
		GTIN = gTIN;
	}

	@Column(name = "UPC")
	public String getUPC() {
		return UPC;
	}

	public void setUPC(String uPC) {
		UPC = uPC;
	}

	@Column(name = "MODEL_NUMBER")
	public String getModelNumber() {
		return modelNumber;
	}

	public void setModelNumber(String modelNumber) {
		this.modelNumber = modelNumber;
	}

	@Column(name = "CLIENT_ORDERING_STATUS")
	public String getClientOrderingStatus() {
		return clientOrderingStatus;
	}

	public void setClientOrderingStatus(String clientOrderingStatus) {
		this.clientOrderingStatus = clientOrderingStatus;
	}

	@Column(name = "CASE_PACK_SIZE")
	public Long getCasePackSize() {
		return casePackSize;
	}

	public void setCasePackSize(Long casePackSize) {
		this.casePackSize = casePackSize;
	}

	@Column(name = "CASE_PRICE_COST")
	public Double getCasePriceCost() {
		return casePriceCost;
	}

	public void setCasePriceCost(Double casePriceCost) {
		this.casePriceCost = casePriceCost;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_ACTIVE")
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	@Column(name = "VENDOR_PRODUCT_IDENTIFIER_TYPE")
	public String getVendorProductIdentifierType() {
		return vendorProductIdentifierType;
	}

	public void setVendorProductIdentifierType(String vendorProductIdentifierType) {
		this.vendorProductIdentifierType = vendorProductIdentifierType;
	}

	@Column(name = "SKU")
	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	@Column(name = "ISBN")
	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}
}
