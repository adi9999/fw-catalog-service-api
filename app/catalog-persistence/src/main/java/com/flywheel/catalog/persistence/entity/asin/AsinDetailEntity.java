package com.flywheel.catalog.persistence.entity.asin;

import javax.persistence.*;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author akhawar
 */

@Entity
@Table(name = "T_ASIN_DETAIL")
@NamedQueries({
		@NamedQuery(query = "DELETE FROM AsinDetailEntity WHERE asin.id in (:asinIds)", name = AsinDetailEntity.DELETE_BY_ASIN_ID) })
public class AsinDetailEntity extends AbstractEntity {

	public static final String DELETE_BY_ASIN_ID = "DELETE_BY_ASIN_ID";

	private AsinEntity asin;

	private String asinValue;

	private String latestTitle;

	private String amazonBrand;

	private String amazonManufacturer;

	private String amazonUpc;

	private String platform;

	private String vclProductGroup;

	private String amazonVclCategory;

	private String vclSubCategory;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ASIN_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ASIN_DETAIL_TO_ASIN"))
	public AsinEntity getAsin() {
		return asin;
	}

	public void setAsin(AsinEntity asin) {
		this.asin = asin;
	}

	@Column(name = "ASIN_VALUE", length = 20)
	public String getAsinValue() {
		return asinValue;
	}

	public void setAsinValue(String asinValue) {
		this.asinValue = asinValue;
	}

	@Column(name = "LATEST_TITLE", length = 300)
	public String getLatestTitle() {
		return latestTitle;
	}

	public void setLatestTitle(String latestTitle) {
		this.latestTitle = latestTitle;
	}

	@Column(name = "AMAZON_BRAND", length = 100)
	public String getAmazonBrand() {
		return amazonBrand;
	}

	public void setAmazonBrand(String amazonBrand) {
		this.amazonBrand = amazonBrand;
	}

	@Column(name = "AMAZON_MANUFACTURER", length = 100)
	public String getAmazonManufacturer() {
		return amazonManufacturer;
	}

	public void setAmazonManufacturer(String amazonManufacturer) {
		this.amazonManufacturer = amazonManufacturer;
	}

	@Column(name = "AMAZON_UPC", length = 255)
	public String getAmazonUpc() {
		return amazonUpc;
	}

	public void setAmazonUpc(String amazonUpc) {
		this.amazonUpc = amazonUpc;
	}

	@Column(name = "PLATFORM", length = 100)
	public String getPlatform() {
		return platform;
	}

	public void setPlatform(String platform) {
		this.platform = platform;
	}

	@Column(name = "VCL_PRODUCT_GROUP", length = 100)
	public String getVclProductGroup() {
		return vclProductGroup;
	}

	public void setVclProductGroup(String vclProductGroup) {
		this.vclProductGroup = vclProductGroup;
	}

	@Column(name = "AMAZON_VCL_CATEGORY", length = 100)
	public String getAmazonVclCategory() {
		return amazonVclCategory;
	}

	public void setAmazonVclCategory(String amazonVclCategory) {
		this.amazonVclCategory = amazonVclCategory;
	}

	@Column(name = "VCL_SUB_CATEGORY", length = 100)
	public String getVclSubCategory() {
		return vclSubCategory;
	}

	public void setVclSubCategory(String vclSubCategory) {
		this.vclSubCategory = vclSubCategory;
	}

}
