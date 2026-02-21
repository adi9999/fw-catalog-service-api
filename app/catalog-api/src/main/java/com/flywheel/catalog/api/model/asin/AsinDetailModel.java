package com.flywheel.catalog.api.model.asin;

import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author akhawar
 */

public class AsinDetailModel extends AbstractModel {

	private AsinModel asin;

	private String asinValue;

	private String latestTitle;

	private String amazonBrand;

	private String amazonManufacturer;

	private String amazonUpc;

	private String platform;

	private String vclProductGroup;

	private String amazonVclCategory;

	private String vclSubCategory;

	public void setAsin(AsinModel asin) {
		this.asin = asin;
	}

    @NotNull(message = "ASIN is required")
    public AsinModel getAsin() {
        return asin;
    }

    @NotNull(message = "ASIN Value is required")
	@Size.List({ @Size(min = 1, message = "ASIN Value is required"),
			@Size(max = 20, message = "ASIN Value should not be more than 20 characters long") })
	public String getAsinValue() {
		return asinValue;
	}

	public void setAsinValue(String asinValue) {
		this.asinValue = asinValue;
	}

	public String getLatestTitle() {
		return latestTitle;
	}

	public void setLatestTitle(String latestTitle) {
		this.latestTitle = latestTitle;
	}

	public String getAmazonBrand() {
		return amazonBrand;
	}

	public void setAmazonBrand(String amazonBrand) {
		this.amazonBrand = amazonBrand;
	}

	public String getAmazonManufacturer() {
		return amazonManufacturer;
	}

	public void setAmazonManufacturer(String amazonManufacturer) {
		this.amazonManufacturer = amazonManufacturer;
	}

	public String getAmazonUpc() {
		return amazonUpc;
	}

	public void setAmazonUpc(String amazonUpc) {
		this.amazonUpc = amazonUpc;
	}

	public String getPlatform() {
		return platform;
	}

	public void setPlatform(String platform) {
		this.platform = platform;
	}

	public String getVclProductGroup() {
		return vclProductGroup;
	}

	public void setVclProductGroup(String vclProductGroup) {
		this.vclProductGroup = vclProductGroup;
	}

	public String getAmazonVclCategory() {
		return amazonVclCategory;
	}

	public void setAmazonVclCategory(String amazonVclCategory) {
		this.amazonVclCategory = amazonVclCategory;
	}

	public String getVclSubCategory() {
		return vclSubCategory;
	}

	public void setVclSubCategory(String vclSubCategory) {
		this.vclSubCategory = vclSubCategory;
	}

}
