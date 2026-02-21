package com.flywheel.catalog.api.model.masterdata;

import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.List;

/**
 * @author z.shahid
 *
 */
public class MasterDataSegmentationModel {

	private Long asinId;

	private String asin;

	private String asinUrl;

	private String latestTitle;

	private String clientAccountName;

	private String vendorCode;

	private String countryOfOrigin;

	private String parentAsin;

	private String parentAsinTitle;

	private String upc;

	private String ean;

	private String productTitle;

	private String color;

	private String size;

	private String style;

	private String flavor;

	private Double wholeSalePrice;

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

	private String innerGtin14;

	private Integer innerGtinQuantity;

	private String itk;

	private String primaryBrowseNode;

	private String secondaryBrowseNode;

	private Boolean pantryAsin;

	private String variatedAsins;

	private String variatedBy;

	private Boolean active;

	private Timestamp asinCreatedOn;

	private String preparationType;

	private String scent;

	private String variationGroup;

	private Timestamp asinUpdatedOn;

	private List<SegmentationDetailFragmentModel> segmentationDetailFragments;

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

	private MasterDataSegmentationModel(Object[] objects) {

		super();

		this.asinId = objects[0] == null ? null : ((BigInteger) objects[0]).longValue();
		this.asin = objects[1] == null ? null : (String) objects[1];
		this.clientAccountName = objects[2] == null ? null : (String) objects[2];
		this.vendorCode = objects[3] == null ? null : (String) objects[3];
		this.latestTitle = objects[4] == null ? null : (String) objects[4];
		this.asinUrl = objects[5] == null ? null : (String) objects[5];
		this.countryOfOrigin = objects[6] == null ? null : (String) objects[6];

		this.productTitle = objects[7] == null ? null : (String) objects[7];
		this.parentAsin = objects[8] == null ? null : (String) objects[8];
		this.parentAsinTitle = objects[9] == null ? null : (String) objects[9];
		this.upc = objects[10] == null ? null : (String) objects[10];
		this.ean = objects[11] == null ? null : (String) objects[11];
		this.amazonCost = objects[12] == null ? null : (Double) objects[12];
		this.pgdCost = objects[13] == null ? null : (Double) objects[13];
		this.msrp = objects[14] == null ? null : (Double) objects[14];
		this.map = objects[15] == null ? null : (Double) objects[15];
		this.directFulfillment = objects[16] == null ? null
				: ((String) objects[16]).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.directImportCost = objects[17] == null ? null : (Double) objects[17];
		this.profitability = objects[18] == null ? null : (String) objects[18];
		this.bullet1 = objects[19] == null ? null : (String) objects[19];
		this.bullet2 = objects[20] == null ? null : (String) objects[20];
		this.bullet3 = objects[21] == null ? null : (String) objects[21];
		this.bullet4 = objects[22] == null ? null : (String) objects[22];
		this.bullet5 = objects[23] == null ? null : (String) objects[23];
		this.description = objects[24] == null ? null : (String) objects[24];
		this.keywords = objects[25] == null ? null : (String) objects[25];
		this.ingredients = objects[26] == null ? null : (String) objects[26];
		this.shelfLife = objects[27] == null ? null : (String) objects[27];
		this.directions = objects[28] == null ? null : (String) objects[28];
		this.aPlus = objects[29] == null ? null : ((String) objects[29]).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.video = objects[30] == null ? null : ((String) objects[30]).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.image360 = objects[31] == null ? null : ((String) objects[31]).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.hazmat = objects[32] == null ? null : ((String) objects[32]).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.prop65 = objects[33] == null ? null : ((String) objects[33]).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.coo = objects[34] == null ? null : (String) objects[34];
		this.htsCode = objects[35] == null ? null : (String) objects[35];
		this.preparationType = objects[36] == null ? "None" : (String) objects[36];
		this.productLength = objects[37] == null ? null : (Double) objects[37];
		this.productWidth = objects[38] == null ? null : (Double) objects[38];
		this.productHeight = objects[39] == null ? null : (Double) objects[39];
		this.productWeight = objects[40] == null ? null : (Double) objects[40];
		this.packagedLength = objects[41] == null ? null : (Double) objects[41];
		this.packagedWidth = objects[42] == null ? null : (Double) objects[42];
		this.packagedHeight = objects[43] == null ? null : (Double) objects[43];
		this.packagedWeight = objects[44] == null ? null : (Double) objects[44];
		this.caseLength = objects[45] == null ? null : (Double) objects[45];
		this.caseWidth = objects[46] == null ? null : (Double) objects[46];
		this.caseHeight = objects[47] == null ? null : (Double) objects[47];
		this.caseWeight = objects[48] == null ? null : (Double) objects[48];
		this.caseQuantity = objects[49] == null ? null : (Integer) objects[49];
		this.caseGtin14 = objects[50] == null ? null : (String) objects[50];
		this.innerGtin14 = objects[51] == null ? null : (String) objects[51];
		this.innerGtinQuantity = objects[52] == null ? null : (Integer) objects[52];
		this.itk = objects[53] == null ? null : (String) objects[53];
		this.primaryBrowseNode = objects[54] == null ? null : (String) objects[54];
		this.secondaryBrowseNode = objects[55] == null ? null : (String) objects[55];
		this.pantryAsin = objects[56] == null ? null
				: ((String) objects[56]).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.variatedAsins = objects[57] == null ? null : (String) objects[57];
		this.variatedBy = objects[58] == null ? null : (String) objects[58];
		this.active = objects[59] == null ? null : ((String) objects[59]).equals("Y") ? Boolean.TRUE : Boolean.FALSE;
		this.asinCreatedOn = objects[60] == null ? null : (Timestamp) objects[60];
		this.color = objects[61] == null ? null : (String) objects[61];
		this.size = objects[62] == null ? null : (String) objects[62];
		this.style = objects[63] == null ? null : (String) objects[63];
		this.flavor = objects[64] == null ? null : (String) objects[64];
		this.wholeSalePrice = objects[65] == null ? null : (Double) objects[65];
		this.scent = objects[66] == null ? null : (String) objects[66];
		this.variationGroup = objects[67] == null ? null : (String) objects[67];
		this.asinUpdatedOn = objects[68] == null ? null : (Timestamp) objects[68];
		if(this.asinUpdatedOn == null) {
			this.asinUpdatedOn = this.asinCreatedOn;
		}
		this.itemTypeKeyword = objects[69] == null ? null : (String) objects[69];
		this.itemTypeName = objects[70] == null ? null : (String) objects[70];
		this.modelName = objects[71] == null ? null : (String) objects[71];
		this.productType = objects[72] == null ? null : (String) objects[72];
		this.department = objects[73] == null ? null : (String) objects[73];
		this.modelNameOpt = objects[74] == null ? null : (String) objects[74];
		this.styleOptGrouping = objects[75] == null ? null : (String) objects[75];
		this.closureType = objects[76] == null ? null : (String) objects[76];
		this.itemForm = objects[77] == null ? null : (String) objects[77];
		this.modelNumber = objects[78] == null ? null : (String) objects[78];
		this.bullet6 = objects[79] == null ? null : (String) objects[79];
	}

	public static MasterDataSegmentationModel build(Object[] objects) {
		return new MasterDataSegmentationModel(objects);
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

	public String getEan() {
		return ean;
	}

	public void setEan(String ean) {
		this.ean = ean;
	}

	public String getProductTitle() {
		return productTitle;
	}

	public void setProductTitle(String productTitle) {
		this.productTitle = productTitle;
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

	public Boolean getPantryAsin() {
		return pantryAsin;
	}

	public void setPantryAsin(Boolean pantryAsin) {
		this.pantryAsin = pantryAsin;
	}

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

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public String getAsinUrl() {
		return asinUrl;
	}

	public void setAsinUrl(String asinUrl) {
		this.asinUrl = asinUrl;
	}

	public String getClientAccountName() {
		return clientAccountName;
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

	public Timestamp getAsinCreatedOn() {
		return asinCreatedOn;
	}

	public void setAsinCreatedOn(Timestamp asinCreatedOn) {
		this.asinCreatedOn = asinCreatedOn;
	}

	public List<SegmentationDetailFragmentModel> getSegmentationDetailFragments() {
		return segmentationDetailFragments;
	}

	public void setSegmentationDetailFragments(List<SegmentationDetailFragmentModel> segmentationDetailFragments) {
		this.segmentationDetailFragments = segmentationDetailFragments;
	}

	public String getVendorCode() {
		return vendorCode;
	}

	public void setVendorCode(String vendorCode) {
		this.vendorCode = vendorCode;
	}

	public String getPreparationType() {
		return preparationType;
	}

	public void setPreparationType(String preparationType) {
		this.preparationType = preparationType;
	}

	public String getProfitability() {
		return profitability;
	}

	public void setProfitability(String profitability) {
		this.profitability = profitability;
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

	public Timestamp getAsinUpdatedOn() {
		return asinUpdatedOn;
	}

	public void setAsinUpdatedOn(Timestamp asinUpdatedOn) {
		this.asinUpdatedOn = asinUpdatedOn;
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
