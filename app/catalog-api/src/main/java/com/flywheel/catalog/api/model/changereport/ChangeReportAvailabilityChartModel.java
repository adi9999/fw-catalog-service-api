/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportAvailabilityChartModel {

	private String id;

	private String availability;

	private String downloadDate;

	private String buyBoxPrice;

	private String primeFlag;

	private String buyBoxOwner;

	private String searchSuppressed;

	private String availabilityGroup;

	private String dealPrice;

	private String titleChange;

	private String couponObserved;

	private String imageChange;

	public static ChangeReportAvailabilityChartModel buildChart(String id, String availability,
			String availabilityGroup, String downloadDate, String buyBoxPrice, String primeFlag, String buyBoxOwner,
			String searchSuppressed, String dealPrice, String titleChange, String couponObserved, String imageChange) {

		ChangeReportAvailabilityChartModel model = new ChangeReportAvailabilityChartModel();
		model.setId(id);
		model.setAvailability(availability);
		model.setAvailabilityGroup(availabilityGroup);
		model.setDownloadDate(downloadDate);
		model.setBuyBoxPrice(buyBoxPrice);
		model.setPrimeFlag(primeFlag);
		model.setBuyBoxOwner(buyBoxOwner);
		model.setSearchSuppressed(searchSuppressed);
		model.setDealPrice(dealPrice);
		model.setTitleChange(titleChange);
		model.setCouponObserved(couponObserved);
		model.setImageChange(imageChange);
		return model;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getAvailability() {
		return availability;
	}

	public void setAvailability(String availability) {
		this.availability = availability;
	}

	public String getAvailabilityGroup() {
		return availabilityGroup;
	}

	public void setAvailabilityGroup(String availabilityGroup) {
		this.availabilityGroup = availabilityGroup;
	}

	public String getDownloadDate() {
		return downloadDate;
	}

	public void setDownloadDate(String downloadDate) {
		this.downloadDate = downloadDate;
	}

	public String getBuyBoxPrice() {
		return buyBoxPrice;
	}

	public void setBuyBoxPrice(String buyBoxPrice) {
		this.buyBoxPrice = buyBoxPrice;
	}

	public String getPrimeFlag() {
		return primeFlag;
	}

	public void setPrimeFlag(String primeFlag) {
		this.primeFlag = primeFlag;
	}

	public String getBuyBoxOwner() {
		return buyBoxOwner;
	}

	public void setBuyBoxOwner(String buyBoxOwner) {
		this.buyBoxOwner = buyBoxOwner;
	}

	public String getSearchSuppressed() {
		return searchSuppressed;
	}

	public void setSearchSuppressed(String searchSuppressed) {
		this.searchSuppressed = searchSuppressed;
	}

	public String getDealPrice() {
		return dealPrice;
	}

	public void setDealPrice(String dealPrice) {
		this.dealPrice = dealPrice;
	}

	public String getTitleChange() {
		return titleChange;
	}

	public void setTitleChange(String titleChange) {
		this.titleChange = titleChange;
	}

	public String getCouponObserved() {
		return couponObserved;
	}

	public void setCouponObserved(String couponObserved) {
		this.couponObserved = couponObserved;
	}

	public String getImageChange() {
		return imageChange;
	}

	public void setImageChange(String imageChange) {
		this.imageChange = imageChange;
	}

}
