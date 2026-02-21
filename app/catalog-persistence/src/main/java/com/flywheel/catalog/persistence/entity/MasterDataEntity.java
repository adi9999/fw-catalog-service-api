package com.flywheel.catalog.persistence.entity;

import com.flywheel.catalog.persistence.entity.asin.AsinEntity;
import com.flywheel.commons.entity.AbstractEntity;
import org.hibernate.annotations.Type;

import javax.persistence.*;

/**
 * @author z.shahid
 */
@Entity
@Table(name = "T_PRODUCT_DETAILS")
@NamedQueries({@NamedQuery(query = "SELECT mde FROM MasterDataEntity mde " +
        " WHERE mde.asin.id IN :asinIds", name = MasterDataEntity.GET_MASTER_DATA)})
public class MasterDataEntity extends AbstractEntity {

    public static final String GET_MASTER_DATA = "GET_MASTER_DATA";

    private AsinEntity asin;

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

    private String variationGroup;

    private String scent;

    private String preparationType;

    private Boolean active = Boolean.TRUE;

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

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ASIN_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_MASTER_DATA_TO_ASIN"))
    public AsinEntity getAsin() {
        return asin;
    }

    public void setAsin(AsinEntity asin) {
        this.asin = asin;
    }

    public static String getGetMasterData() {
        return GET_MASTER_DATA;
    }

    @Column(name = "PARENT_ASIN")
    public String getParentAsin() {
        return parentAsin;
    }

    public void setParentAsin(String parentAsin) {
        this.parentAsin = parentAsin;
    }

    @Column(name = "PARENT_ASIN_TITLE")
    public String getParentAsinTitle() {
        return parentAsinTitle;
    }

    public void setParentAsinTitle(String parentAsinTitle) {
        this.parentAsinTitle = parentAsinTitle;
    }

    @Column(name = "UPC")
    public String getUpc() {
        return upc;
    }

    public void setUpc(String upc) {
        this.upc = upc;
    }

    @Column(name = "EAN")
    public String getEan() {
        return ean;
    }

    public void setEan(String ean) {
        this.ean = ean;
    }

    @Column(name = "PRODUCT_TITLE")
    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    @Column(name = "COLOR")
    public String getColor() { return color; }

    public void setColor(String color) { this.color = color; }

    @Column(name = "SIZE")
    public String getSize() { return size; }

    public void setSize(String size) { this.size = size; }

    @Column(name = "STYLE")
    public String getStyle() { return style; }

    public void setStyle(String style) { this.style = style; }

    @Column(name = "FLAVOR")
    public String getFlavor() { return flavor; }

    public void setFlavor(String flavor) { this.flavor = flavor; }

    @Column(name = "WHOLE_SALE_PRICE")
    public Double getWholeSalePrice() { return wholeSalePrice; }

    public void setWholeSalePrice(Double wholeSalePrice) { this.wholeSalePrice = wholeSalePrice; }

    @Column(name = "AMAZON_COST")
    public Double getAmazonCost() {
        return amazonCost;
    }

    public void setAmazonCost(Double amazonCost) {
        this.amazonCost = amazonCost;
    }

    @Column(name = "PGD_COST")
    public Double getPgdCost() {
        return pgdCost;
    }

    public void setPgdCost(Double pgdCost) {
        this.pgdCost = pgdCost;
    }

    @Column(name = "MSRP")
    public Double getMsrp() {
        return msrp;
    }

    public void setMsrp(Double msrp) {
        this.msrp = msrp;
    }

    @Column(name = "MAP")
    public Double getMap() {
        return map;
    }

    public void setMap(Double map) {
        this.map = map;
    }

    @Type(type = "yes_no")
    @Column(name = "DIRECT_FULFILLMENT")
    public Boolean getDirectFulfillment() {
        return directFulfillment;
    }

    public void setDirectFulfillment(Boolean directFulfillment) {
        this.directFulfillment = directFulfillment;
    }

    @Column(name = "DIRECT_IMPORT_COST")
    public Double getDirectImportCost() {
        return directImportCost;
    }

    public void setDirectImportCost(Double directImportCost) {
        this.directImportCost = directImportCost;
    }

    @Column(name = "PROFITABILITY")
    public String getProfitability() {
        return profitability;
    }

    public void setProfitability(String profitability) {
        this.profitability = profitability;
    }

    @Column(name = "BULLET_1")
    public String getBullet1() {
        return bullet1;
    }

    public void setBullet1(String bullet1) {
        this.bullet1 = bullet1;
    }

    @Column(name = "BULLET_2")
    public String getBullet2() {
        return bullet2;
    }

    public void setBullet2(String bullet2) {
        this.bullet2 = bullet2;
    }

    @Column(name = "BULLET_3")
    public String getBullet3() {
        return bullet3;
    }

    public void setBullet3(String bullet3) {
        this.bullet3 = bullet3;
    }

    @Column(name = "BULLET_4")
    public String getBullet4() {
        return bullet4;
    }

    public void setBullet4(String bullet4) {
        this.bullet4 = bullet4;
    }

    @Column(name = "BULLET_5")
    public String getBullet5() {
        return bullet5;
    }

    public void setBullet5(String bullet5) {
        this.bullet5 = bullet5;
    }

    @Column(name = "DESCRIPTION")
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Column(name = "KEYWORDS")
    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    @Column(name = "INGREDIENTS")
    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    @Column(name = "SHELF_LIFE")
    public String getShelfLife() {
        return shelfLife;
    }

    public void setShelfLife(String shelfLife) {
        this.shelfLife = shelfLife;
    }

    @Column(name = "DIRECTIONS")
    public String getDirections() {
        return directions;
    }

    public void setDirections(String directions) {
        this.directions = directions;
    }

    @Type(type = "yes_no")
    @Column(name = "A_PLUS")
    public Boolean getaPlus() {
        return aPlus;
    }

    public void setaPlus(Boolean aPlus) {
        this.aPlus = aPlus;
    }

    @Type(type = "yes_no")
    @Column(name = "VIDEO")
    public Boolean getVideo() {
        return video;
    }

    public void setVideo(Boolean video) {
        this.video = video;
    }

    @Type(type = "yes_no")
    @Column(name = "IMAGE_360")
    public Boolean getImage360() {
        return image360;
    }

    public void setImage360(Boolean image360) {
        this.image360 = image360;
    }

    @Type(type = "yes_no")
    @Column(name = "HAZMAT")
    public Boolean getHazmat() {
        return hazmat;
    }

    public void setHazmat(Boolean hazmat) {
        this.hazmat = hazmat;
    }

    @Type(type = "yes_no")
    @Column(name = "PROP_65")
    public Boolean getProp65() {
        return prop65;
    }

    public void setProp65(Boolean prop65) {
        this.prop65 = prop65;
    }

    @Column(name = "COO")
    public String getCoo() {
        return coo;
    }

    public void setCoo(String coo) {
        this.coo = coo;
    }

    @Column(name = "HTS_CODE")
    public String getHtsCode() {
        return htsCode;
    }

    public void setHtsCode(String htsCode) {
        this.htsCode = htsCode;
    }

    @Column(name = "PRODUCT_LENGTH")
    public Double getProductLength() {
        return productLength;
    }

    public void setProductLength(Double productLength) {
        this.productLength = productLength;
    }

    @Column(name = "PRODUCT_WIDTH")
    public Double getProductWidth() {
        return productWidth;
    }

    public void setProductWidth(Double productWidth) {
        this.productWidth = productWidth;
    }

    @Column(name = "PRODUCT_HEIGHT")
    public Double getProductHeight() {
        return productHeight;
    }

    public void setProductHeight(Double productHeight) {
        this.productHeight = productHeight;
    }

    @Column(name = "PRODUCT_WEIGHT")
    public Double getProductWeight() {
        return productWeight;
    }

    public void setProductWeight(Double productWeight) {
        this.productWeight = productWeight;
    }

    @Column(name = "PACKAGED_LENGTH")
    public Double getPackagedLength() {
        return packagedLength;
    }

    public void setPackagedLength(Double packagedLength) {
        this.packagedLength = packagedLength;
    }

    @Column(name = "PACKAGED_WIDTH")
    public Double getPackagedWidth() {
        return packagedWidth;
    }

    public void setPackagedWidth(Double packagedWidth) {
        this.packagedWidth = packagedWidth;
    }

    @Column(name = "PACKAGED_HEIGHT")
    public Double getPackagedHeight() {
        return packagedHeight;
    }

    public void setPackagedHeight(Double packagedHeight) {
        this.packagedHeight = packagedHeight;
    }

    @Column(name = "PACKAGED_WEIGHT")
    public Double getPackagedWeight() {
        return packagedWeight;
    }

    public void setPackagedWeight(Double packagedWeight) {
        this.packagedWeight = packagedWeight;
    }

    @Column(name = "CASE_LENGTH")
    public Double getCaseLength() {
        return caseLength;
    }

    public void setCaseLength(Double caseLength) {
        this.caseLength = caseLength;
    }

    @Column(name = "CASE_WIDTH")
    public Double getCaseWidth() {
        return caseWidth;
    }

    public void setCaseWidth(Double caseWidth) {
        this.caseWidth = caseWidth;
    }

    @Column(name = "CASE_HEIGHT")
    public Double getCaseHeight() {
        return caseHeight;
    }

    public void setCaseHeight(Double caseHeight) {
        this.caseHeight = caseHeight;
    }

    @Column(name = "CASE_WEIGHT")
    public Double getCaseWeight() {
        return caseWeight;
    }

    public void setCaseWeight(Double caseWeight) {
        this.caseWeight = caseWeight;
    }

    @Column(name = "CASE_QTY")
    public Integer getCaseQuantity() {
        return caseQuantity;
    }

    public void setCaseQuantity(Integer caseQuantity) {
        this.caseQuantity = caseQuantity;
    }

    @Column(name = "CASE_GTIN_14")
    public String getCaseGtin14() {
        return caseGtin14;
    }

    public void setCaseGtin14(String caseGtin14) {
        this.caseGtin14 = caseGtin14;
    }

    @Column(name = "INNER_GTIN_14")
    public String getInnerGtin14() {
        return innerGtin14;
    }

    public void setInnerGtin14(String innerGtin14) {
        this.innerGtin14 = innerGtin14;
    }

    @Column(name = "INNER_GTIN_QTY")
    public Integer getInnerGtinQuantity() {
        return innerGtinQuantity;
    }

    public void setInnerGtinQuantity(Integer innerGtinQuantity) {
        this.innerGtinQuantity = innerGtinQuantity;
    }

    @Column(name = "ITK")
    public String getItk() {
        return itk;
    }

    public void setItk(String itk) {
        this.itk = itk;
    }

    @Column(name = "PRIMARY_BROWSE_NODE")
    public String getPrimaryBrowseNode() {
        return primaryBrowseNode;
    }

    public void setPrimaryBrowseNode(String primaryBrowseNode) {
        this.primaryBrowseNode = primaryBrowseNode;
    }

    @Column(name = "SECONDARY_BROWSE_NODE")
    public String getSecondaryBrowseNode() {
        return secondaryBrowseNode;
    }

    public void setSecondaryBrowseNode(String secondaryBrowseNode) {
        this.secondaryBrowseNode = secondaryBrowseNode;
    }

    @Type(type = "yes_no")
    @Column(name = "IS_PANTRY_ASIN")
    public Boolean getPantryAsin() {
        return pantryAsin;
    }

    public void setPantryAsin(Boolean pantryAsin) {
        this.pantryAsin = pantryAsin;
    }

    @Column(name = "VARIATED_ASINS")
    public String getVariatedAsins() {
        return variatedAsins;
    }

    public void setVariatedAsins(String variatedAsins) {
        this.variatedAsins = variatedAsins;
    }

    @Column(name = "VARIATED_BY")
    public String getVariatedBy() {
        return variatedBy;
    }

    public void setVariatedBy(String variatedBy) {
        this.variatedBy = variatedBy;
    }

    @Column(name = "VARIATION_GROUP")
    public String getVariationGroup() { return variationGroup; }

    public void setVariationGroup(String variationGroup) { this.variationGroup = variationGroup; }

    @Column(name = "SCENT")
    public String getScent() { return scent; }

    public void setScent(String scent) { this.scent = scent; }

    @Type(type = "yes_no")
    @Column(name = "IS_ACTIVE")
    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @Column(name = "PREPARATION_TYPE")
    public String getPreparationType() {
        return preparationType;
    }

    public void setPreparationType(String preparationType) {
        this.preparationType = preparationType;
    }

    @Column(name = "ITEM_TYPE_KEYWORD")
    public String getItemTypeKeyword() {
        return itemTypeKeyword;
    }

    public void setItemTypeKeyword(String itemTypeKeyword) {
        this.itemTypeKeyword = itemTypeKeyword;
    }

    @Column(name = "ITEM_TYPE_NAME")
    public String getItemTypeName() {
        return itemTypeName;
    }

    public void setItemTypeName(String itemTypeName) {
        this.itemTypeName = itemTypeName;
    }

    @Column(name = "MODEL_NAME")
    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    @Column(name = "PRODUCT_TYPE")
    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    @Column(name = "DEPARTMENT")
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Column(name = "MODEL_NAME_OPT")
    public String getModelNameOpt() {
        return modelNameOpt;
    }

    public void setModelNameOpt(String modelNameOpt) {
        this.modelNameOpt = modelNameOpt;
    }

    @Column(name = "STYLE_OPT_GROUPING")
    public String getStyleOptGrouping() {
        return styleOptGrouping;
    }

    public void setStyleOptGrouping(String styleOptGrouping) {
        this.styleOptGrouping = styleOptGrouping;
    }

    @Column(name = "CLOSURE_TYPE")
    public String getClosureType() {
        return closureType;
    }

    public void setClosureType(String closureType) {
        this.closureType = closureType;
    }

    @Column(name = "ITEM_FORM")
    public String getItemForm() {
        return itemForm;
    }

    public void setItemForm(String itemForm) {
        this.itemForm = itemForm;
    }

    @Column(name = "MODEL_NUMBER")
    public String getModelNumber() {
        return modelNumber;
    }

    public void setModelNumber(String modelNumber) {
        this.modelNumber = modelNumber;
    }

    @Column(name = "BULLET_6")
    public String getBullet6() {
        return bullet6;
    }

    public void setBullet6(String bullet6) {
        this.bullet6 = bullet6;
    }
}
