package com.flywheel.catalog.api.model.masterdata;

import java.sql.Timestamp;

/**
 * @author fmushtaq
 *
 */
public class MasterDataAsinLogModel {

	private Long asinId;

	private String asin;

	private String vendorCode;

	private String countryOfOrigin;

	private String parentAsin;

	private String parentAsinTitle;

	private String upc;

	private String color;

	private String size;

	private String style;

	private String flavor;

	private Double wholeSalePrice;

	private Boolean active;

	private String latestTitle;

	private String productTitle;

	private Double amazonCost;

	private Double pgdCost;

	private Double msrp;

	private Double map;

	private Boolean directFulfillment;

	private Double directImportCost;

	private String profitability;

	private String bullet1;

	private String bullet2;

	private String bullet3;

	private String bullet4;

	private String bullet5;

	private String description;

	private String keywords;

	private String ingredients;

	private String shelfLife;

	private String directions;

	private Boolean aPlus;

	private Boolean video;

	private Boolean image360;

	private Boolean hazmat;

	private Boolean prop65;

	private String coo;

	private String htsCode;

	private Double productLength;

	private Double productWidth;

	private Double productHeight;

	private Double productWeight;

	private Double packagedLength;

	private Double packagedWidth;

	private Double packagedHeight;

	private Double packagedWeight;

	private Double caseLength;

	private Double caseWidth;

	private Double caseHeight;

	private Double caseWeight;

	private Integer caseQuantity;

	private String caseGtin14;

	private Integer gtinCaseQuantity;

	private String innerGtin14;

	private Integer innerGtinQuantity;

	private String itk;

	private String primaryBrowseNode;

	private String secondaryBrowseNode;

	private Boolean pantryAsin;

	private String variatedAsins;

	private String variatedBy;

	private String userName;

	private Timestamp asinCreatedOn;

	private String scent;

	private String variationGroup;

	private String preparationType;

	private String ean;

	private String itemTypeKeyword;

	private String itemTypeName;

	private String modelName;

	private String productType;

	private String department;

	private String modelNameOpt;

	private String styleOptGrouping;

	private String closureType;

	private String itemForm;

	private String modelNumber;

	private String bullet6;

	public MasterDataAsinLogModel(Long asinId, String asin, String vendorCode, String countryOfOrigin,
			String productTitle, String parentAsin, String upc, String color, String size, String style, String flavor,
			Double wholeSalePrice, String active, Double amazonCost, Double pgdCost, Double msrp, Double map,
			String directFulfillment, Double directImportCost, String bullet1, String bullet2, String bullet3,
			String bullet4, String bullet5, String description, String keywords, String ingredients, String shelfLife,
			String directions, String aPlus, String video, String image360, String hazmat, String prop65, String coo,
			String htsCode, String preparationType, Double productLength, Double productWidth, Double productHeight,
			Double productWeight, Double packagedLength, Double packagedWidth, Double packagedHeight,
			Double packagedWeight, Double caseLength, Double caseWidth, Double caseHeight, Double caseWeight,
			Integer caseQuantity, String caseGtin14, String innerGtin14, Integer innerGtinQuantity,
			String itk, String primaryBrowseNode, String secondaryBrowseNode, String pantryAsin, String variatedAsins,
			String variatedBy, Timestamp asinCreatedOn, String userName, String profitability, String latestTitle, String parentAsinTitle,
			String ean, String scent, String variationGroup, String itemTypeKeyword, String itemTypeName, String modelName, String productType,
			String department, String modelNameOpt, String styleOptGrouping, String closureType,
			String itemForm, String modelNumber, String bullet6 ) {

		this.asinId = asinId;
		this.asin = asin == null ? "" : asin;
		this.vendorCode = vendorCode == null ? "" : vendorCode;
		this.countryOfOrigin = countryOfOrigin == null ? "" : countryOfOrigin;
		this.parentAsin = parentAsin == null ? "" : parentAsin;
		this.parentAsinTitle = parentAsinTitle == null ? "" : parentAsinTitle;
		this.upc = upc == null ? "" : upc;
		this.ean = ean == null ? "" : ean;
		this.color = color == null ? "" : color;
		this.size = size == null ? "" : size;
		this.style = style == null ? "" : style;
		this.flavor = flavor == null ? "" : flavor;
		this.wholeSalePrice = wholeSalePrice;
		this.active = active == null ? null : ((String) active).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.latestTitle = latestTitle == null ? "" : latestTitle;
		this.productTitle = productTitle == null ? "" : productTitle;
		this.amazonCost = amazonCost;
		this.pgdCost = pgdCost;
		this.msrp = msrp;
		this.map = map;
		this.directFulfillment = directFulfillment == null ? null
				: ((String) directFulfillment).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.directImportCost = directImportCost;
		this.profitability = profitability == null ? "" : profitability;
		this.bullet1 = bullet1 == null ? "" : bullet1;
		this.bullet2 = bullet2 == null ? "" : bullet2;
		this.bullet3 = bullet3 == null ? "" : bullet3;
		this.bullet4 = bullet4 == null ? "" : bullet4;
		this.bullet5 = bullet5 == null ? "" : bullet5;
		this.description = description == null ? "" : description;
		this.keywords = keywords == null ? "" : keywords;
		this.ingredients = ingredients == null ? "" : ingredients;
		this.shelfLife = shelfLife == null ? "" : shelfLife;
		this.directions = directions == null ? "" : directions;
		this.aPlus = aPlus == null ? null : ((String) aPlus).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.video = video == null ? null : ((String) video).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.image360 = image360 == null ? null : ((String) image360).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.hazmat = hazmat == null ? null : ((String) hazmat).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.prop65 = prop65 == null ? null : ((String) prop65).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.coo = coo == null ? "" : coo;
		this.htsCode = htsCode == null ? "" : htsCode;
		this.preparationType = preparationType == null ? "" : preparationType;
		this.productLength = productLength;
		this.productWidth = productWidth;
		this.productHeight = productHeight;
		this.productWeight = productWeight;
		this.packagedLength = packagedLength;
		this.packagedWidth = packagedWidth;
		this.packagedHeight = packagedHeight;
		this.packagedWeight = packagedWeight;
		this.caseLength = caseLength;
		this.caseWidth = caseWidth;
		this.caseHeight = caseHeight;
		this.caseWeight = caseWeight;
		this.caseQuantity = caseQuantity;
		this.caseGtin14 = caseGtin14 == null ? "" : caseGtin14;
		this.innerGtin14 = innerGtin14 == null ? "" : innerGtin14;
		this.innerGtinQuantity = innerGtinQuantity;
		this.itk = itk == null ? "" : itk;
		this.primaryBrowseNode = primaryBrowseNode == null ? "" : primaryBrowseNode;
		this.secondaryBrowseNode = secondaryBrowseNode == null ? "" : secondaryBrowseNode;
		this.pantryAsin = pantryAsin == null ? null : ((String) pantryAsin).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.variatedAsins = variatedAsins == null ? "" : variatedAsins;
		this.variatedBy = variatedBy == null ? "" : variatedBy;
		this.asinCreatedOn = asinCreatedOn;
		this.scent = scent == null ? "" : scent;
		this.variationGroup = variationGroup == null ? "" : variationGroup;
		this.userName = userName == null ? "" : userName;
		this.itemTypeKeyword = itemTypeKeyword;
		this.itemTypeName = itemTypeName;
		this.modelName = modelName;
		this.productType = productType;
		this.department = department;
		this.modelNameOpt = modelNameOpt;
		this.styleOptGrouping = styleOptGrouping;
		this.closureType = closureType;
		this.itemForm = itemForm;
		this.modelNumber = modelNumber;
		this.bullet6 = bullet6;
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

	public String getParentAsin() {
		return parentAsin;
	}

	public void setParentAsin(String parentAsin) {
		this.parentAsin = parentAsin;
	}

	public String getParentAsinTitle() {
		return parentAsinTitle;
	}

	public void setParentAsinTitle(String parentAsinTitle) {
		this.parentAsinTitle = parentAsinTitle;
	}

	public String getUpc() {
		return upc;
	}

	public void setUpc(String upc) {
		this.upc = upc;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public String getSize() {
		return size;
	}

	public void setSize(String size) {
		this.size = size;
	}

	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	public String getFlavor() {
		return flavor;
	}

	public void setFlavor(String flavor) {
		this.flavor = flavor;
	}

	public Double getWholeSalePrice() {
		return wholeSalePrice;
	}

	public void setWholeSalePrice(Double wholeSalePrice) {
		this.wholeSalePrice = wholeSalePrice;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public String getProductTitle() {
		return productTitle;
	}

	public void setProductTitle(String productTitle) {
		this.productTitle = productTitle;
	}

	public String getLatestTitle() {
		return latestTitle;
	}

	public void setLatestTitle(String latestTitle) {
		this.latestTitle = latestTitle;
	}

	public Double getAmazonCost() {
		return amazonCost;
	}

	public void setAmazonCost(Double amazonCost) {
		this.amazonCost = amazonCost;
	}

	public Double getPgdCost() {
		return pgdCost;
	}

	public void setPgdCost(Double pgdCost) {
		this.pgdCost = pgdCost;
	}

	public Double getMsrp() {
		return msrp;
	}

	public void setMsrp(Double msrp) {
		this.msrp = msrp;
	}

	public Double getMap() {
		return map;
	}

	public void setMap(Double map) {
		this.map = map;
	}

	public Boolean getDirectFulfillment() {
		return directFulfillment;
	}

	public void setDirectFulfillment(Boolean directFulfillment) {
		this.directFulfillment = directFulfillment;
	}

	public Double getDirectImportCost() {
		return directImportCost;
	}

	public void setDirectImportCost(Double directImportCost) {
		this.directImportCost = directImportCost;
	}

	public String getProfitability() {
		return profitability;
	}

	public void setProfitability(String profitability) {
		this.profitability = profitability;
	}

	public String getBullet1() {
		return bullet1;
	}

	public void setBullet1(String bullet1) {
		this.bullet1 = bullet1;
	}

	public String getBullet2() {
		return bullet2;
	}

	public void setBullet2(String bullet2) {
		this.bullet2 = bullet2;
	}

	public String getBullet3() {
		return bullet3;
	}

	public void setBullet3(String bullet3) {
		this.bullet3 = bullet3;
	}

	public String getBullet4() {
		return bullet4;
	}

	public void setBullet4(String bullet4) {
		this.bullet4 = bullet4;
	}

	public String getBullet5() {
		return bullet5;
	}

	public void setBullet5(String bullet5) {
		this.bullet5 = bullet5;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getKeywords() {
		return keywords;
	}

	public void setKeywords(String keywords) {
		this.keywords = keywords;
	}

	public String getIngredients() {
		return ingredients;
	}

	public void setIngredients(String ingredients) {
		this.ingredients = ingredients;
	}

	public String getShelfLife() {
		return shelfLife;
	}

	public void setShelfLife(String shelfLife) {
		this.shelfLife = shelfLife;
	}

	public String getDirections() {
		return directions;
	}

	public void setDirections(String directions) {
		this.directions = directions;
	}

	public Boolean getaPlus() {
		return aPlus;
	}

	public void setaPlus(Boolean aPlus) {
		this.aPlus = aPlus;
	}

	public Boolean getVideo() {
		return video;
	}

	public void setVideo(Boolean video) {
		this.video = video;
	}

	public Boolean getImage360() {
		return image360;
	}

	public void setImage360(Boolean image360) {
		this.image360 = image360;
	}

	public Boolean getHazmat() {
		return hazmat;
	}

	public void setHazmat(Boolean hazmat) {
		this.hazmat = hazmat;
	}

	public Boolean getProp65() {
		return prop65;
	}

	public void setProp65(Boolean prop65) {
		this.prop65 = prop65;
	}

	public String getCoo() {
		return coo;
	}

	public void setCoo(String coo) {
		this.coo = coo;
	}

	public String getHtsCode() {
		return htsCode;
	}

	public void setHtsCode(String htsCode) {
		this.htsCode = htsCode;
	}

	public Double getProductLength() {
		return productLength;
	}

	public void setProductLength(Double productLength) {
		this.productLength = productLength;
	}

	public Double getProductWidth() {
		return productWidth;
	}

	public void setProductWidth(Double productWidth) {
		this.productWidth = productWidth;
	}

	public Double getProductHeight() {
		return productHeight;
	}

	public void setProductHeight(Double productHeight) {
		this.productHeight = productHeight;
	}

	public Double getProductWeight() {
		return productWeight;
	}

	public void setProductWeight(Double productWeight) {
		this.productWeight = productWeight;
	}

	public Double getPackagedLength() {
		return packagedLength;
	}

	public void setPackagedLength(Double packagedLength) {
		this.packagedLength = packagedLength;
	}

	public Double getPackagedWidth() {
		return packagedWidth;
	}

	public void setPackagedWidth(Double packagedWidth) {
		this.packagedWidth = packagedWidth;
	}

	public Double getPackagedHeight() {
		return packagedHeight;
	}

	public void setPackagedHeight(Double packagedHeight) {
		this.packagedHeight = packagedHeight;
	}

	public Double getPackagedWeight() {
		return packagedWeight;
	}

	public void setPackagedWeight(Double packagedWeight) {
		this.packagedWeight = packagedWeight;
	}

	public Double getCaseLength() {
		return caseLength;
	}

	public void setCaseLength(Double caseLength) {
		this.caseLength = caseLength;
	}

	public Double getCaseWidth() {
		return caseWidth;
	}

	public void setCaseWidth(Double caseWidth) {
		this.caseWidth = caseWidth;
	}

	public Double getCaseHeight() {
		return caseHeight;
	}

	public void setCaseHeight(Double caseHeight) {
		this.caseHeight = caseHeight;
	}

	public Double getCaseWeight() {
		return caseWeight;
	}

	public void setCaseWeight(Double caseWeight) {
		this.caseWeight = caseWeight;
	}

	public Integer getCaseQuantity() {
		return caseQuantity;
	}

	public void setCaseQuantity(Integer caseQuantity) {
		this.caseQuantity = caseQuantity;
	}

	public String getCaseGtin14() {
		return caseGtin14;
	}

	public void setCaseGtin14(String caseGtin14) {
		this.caseGtin14 = caseGtin14;
	}

	public Integer getGtinCaseQuantity() {
		return gtinCaseQuantity;
	}

	public void setGtinCaseQuantity(Integer gtinCaseQuantity) {
		this.gtinCaseQuantity = gtinCaseQuantity;
	}

	public String getInnerGtin14() {
		return innerGtin14;
	}

	public void setInnerGtin14(String innerGtin14) {
		this.innerGtin14 = innerGtin14;
	}

	public Integer getInnerGtinQuantity() {
		return innerGtinQuantity;
	}

	public void setInnerGtinQuantity(Integer innerGtinQuantity) {
		this.innerGtinQuantity = innerGtinQuantity;
	}

	public String getItk() {
		return itk;
	}

	public void setItk(String itk) {
		this.itk = itk;
	}

	public String getPrimaryBrowseNode() {
		return primaryBrowseNode;
	}

	public void setPrimaryBrowseNode(String primaryBrowseNode) {
		this.primaryBrowseNode = primaryBrowseNode;
	}

	public String getSecondaryBrowseNode() {
		return secondaryBrowseNode;
	}

	public void setSecondaryBrowseNode(String secondaryBrowseNode) {
		this.secondaryBrowseNode = secondaryBrowseNode;
	}

	public Boolean getPantryAsin() { return pantryAsin; }

	public void setPantryAsin(Boolean pantryAsin) { this.pantryAsin = pantryAsin; }

	public String getVariatedAsins() {
		return variatedAsins;
	}

	public void setVariatedAsins(String variatedAsins) {
		this.variatedAsins = variatedAsins;
	}

	public String getVariatedBy() {
		return variatedBy;
	}

	public void setVariatedBy(String variatedBy) {
		this.variatedBy = variatedBy;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Timestamp getAsinCreatedOn() { return asinCreatedOn; }

	public void setAsinCreatedOn(Timestamp asinCreatedOn) { this.asinCreatedOn = asinCreatedOn; }

	public String getPreparationType() {
		return preparationType;
	}

	public void setPreparationType(String preparationType) {
		this.preparationType = preparationType;
	}

	public String getEan() {
		return ean;
	}

	public void setEan(String ean) {
		this.ean = ean;
	}

	public String getScent() {
		return scent;
	}

	public void setScent(String scent) {
		this.scent = scent;
	}

	public String getVariationGroup() {
		return variationGroup;
	}

	public void setVariationGroup(String variationGroup) {
		this.variationGroup = variationGroup;
	}

	public String getItemTypeKeyword() {
		return itemTypeKeyword;
	}

	public void setItemTypeKeyword(String itemTypeKeyword) {
		this.itemTypeKeyword = itemTypeKeyword;
	}

	public String getItemTypeName() {
		return itemTypeName;
	}

	public void setItemTypeName(String itemTypeName) {
		this.itemTypeName = itemTypeName;
	}

	public String getModelName() {
		return modelName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public String getProductType() {
		return productType;
	}

	public void setProductType(String productType) {
		this.productType = productType;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getModelNameOpt() {
		return modelNameOpt;
	}

	public void setModelNameOpt(String modelNameOpt) {
		this.modelNameOpt = modelNameOpt;
	}

	public String getStyleOptGrouping() {
		return styleOptGrouping;
	}

	public void setStyleOptGrouping(String styleOptGrouping) {
		this.styleOptGrouping = styleOptGrouping;
	}

	public String getClosureType() {
		return closureType;
	}

	public void setClosureType(String closureType) {
		this.closureType = closureType;
	}

	public String getItemForm() {
		return itemForm;
	}

	public void setItemForm(String itemForm) {
		this.itemForm = itemForm;
	}

	public String getModelNumber() {
		return modelNumber;
	}

	public void setModelNumber(String modelNumber) {
		this.modelNumber = modelNumber;
	}

	public String getBullet6() {
		return bullet6;
	}

	public void setBullet6(String bullet6) {
		this.bullet6 = bullet6;
	}
}
