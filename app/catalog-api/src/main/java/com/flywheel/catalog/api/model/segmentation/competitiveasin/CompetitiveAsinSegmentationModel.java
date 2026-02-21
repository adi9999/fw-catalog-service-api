package com.flywheel.catalog.api.model.segmentation.competitiveasin;

import java.math.BigInteger;
import java.util.List;

import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;

public class CompetitiveAsinSegmentationModel {

	private Long asinId;

	private String asin;

	private String latestTitle;

	private String platform;

	private String asinUrl;

	private String amazonBrand;

	private String amazonManufacturer;

	private String amazonUpc;

	private String vclProductGroup;

	private String amazonVclCategory;

	private String vclSubCategory;

	private String releaseDate;

	private String productCatalogAsOfDate;

	private Float cost;

	private List<SegmentationDetailFragmentModel> segmentationDetailFragments;

	public CompetitiveAsinSegmentationModel() {
	}

	private CompetitiveAsinSegmentationModel(Object[] objects) {

		super();

		this.asinId = objects[0] == null ? null : ((BigInteger) objects[0]).longValue();
		this.asin = objects[1] == null ? null : (String) objects[1];
		this.latestTitle = objects[2] == null ? null : (String) objects[2];
		this.platform = objects[3] == null ? null : (String) objects[3];
		this.asinUrl = objects[4] == null ? null : (String) objects[4];
		this.cost = objects[5] == null ? null : (Float) objects[5];
	}

	public static CompetitiveAsinSegmentationModel build(Object[] objects) {
		return new CompetitiveAsinSegmentationModel(objects);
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

	public String getPlatform() {
		return platform;
	}

	public void setPlatform(String platform) {
		this.platform = platform;
	}

	public List<SegmentationDetailFragmentModel> getSegmentationDetailFragments() {
		return segmentationDetailFragments;
	}

	public void setSegmentationDetailFragments(List<SegmentationDetailFragmentModel> segmentationDetailFragments) {
		this.segmentationDetailFragments = segmentationDetailFragments;
	}

	public String getAsinUrl() {
		return asinUrl;
	}

	public void setAsinUrl(String asinUrl) {
		this.asinUrl = asinUrl;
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

	public String getReleaseDate() {
		return releaseDate;
	}

	public void setReleaseDate(String releaseDate) {
		this.releaseDate = releaseDate;
	}

	public String getProductCatalogAsOfDate() {
		return productCatalogAsOfDate;
	}

	public void setProductCatalogAsOfDate(String productCatalogAsOfDate) {
		this.productCatalogAsOfDate = productCatalogAsOfDate;
	}

	public Float getCost() {
		return cost;
	}

	public void setCost(Float cost) {
		this.cost = cost;
	}

}
