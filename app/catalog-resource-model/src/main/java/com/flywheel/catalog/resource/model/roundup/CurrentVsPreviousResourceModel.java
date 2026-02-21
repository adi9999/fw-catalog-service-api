package com.flywheel.catalog.resource.model.roundup;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CurrentVsPreviousResourceModel {

	private String segmentationType;
	private String segmentationValue;
	private String asin;
	private String asinTitle;
	private String clientAccountName;
	private Integer hour;
	private Integer day;
	private Integer month;
	private Integer year;
	private Double current;
	private Double previous;
	private Double last;
	private Double percentageChange;
	private Double averageSellingPrice;
	private Long segmentationTypeId;
	private Long segmentationValueId;
	private Boolean isPriorityAsin;
	private Long asinId;
	private Double iya;
	private Double previousPercent;
	private Double lastPercent;

	private Long businessUnitId;
	private String businessUnitName;
	private String platform;

	private Double changeFromLastYear;
	private Double changeFromPreviousPeriod;
	private Boolean isRealTimeSalesData = false;

	public String getSegmentationType() {
		return segmentationType;
	}

	public void setSegmentationType(String segmentationType) {
		this.segmentationType = segmentationType;
	}

	public String getSegmentationValue() {
		return segmentationValue;
	}

	public void setSegmentationValue(String segmentationValue) {
		this.segmentationValue = segmentationValue;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getAsinTitle() {
		return asinTitle;
	}

	public void setAsinTitle(String asinTitle) {
		this.asinTitle = asinTitle;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public Integer getHour() {
		return hour;
	}

	public void setHour(Integer hour) {
		this.hour = hour;
	}

	public Integer getDay() {
		return day;
	}

	public void setDay(Integer day) {
		this.day = day;
	}

	public Integer getMonth() {
		return month;
	}

	public void setMonth(Integer month) {
		this.month = month;
	}

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer year) {
		this.year = year;
	}

	public Double getCurrent() {
		return current;
	}

	public void setCurrent(Double current) {
		this.current = current;
	}

	public Double getPrevious() {
		return previous;
	}

	public void setPrevious(Double previous) {
		this.previous = previous;
	}

	public Double getLast() {
		return last;
	}

	public void setLast(Double last) {
		this.last = last;
	}

	public Double getPercentageChange() {
		return percentageChange;
	}

	public void setPercentageChange(Double percentageChange) {
		this.percentageChange = percentageChange;
	}

	public Double getAverageSellingPrice() {
		return averageSellingPrice;
	}

	public void setAverageSellingPrice(Double averageSellingPrice) {
		this.averageSellingPrice = averageSellingPrice;
	}

	public Long getSegmentationTypeId() {
		return segmentationTypeId;
	}

	public void setSegmentationTypeId(Long segmentationTypeId) {
		this.segmentationTypeId = segmentationTypeId;
	}

	public Long getSegmentationValueId() {
		return segmentationValueId;
	}

	public void setSegmentationValueId(Long segmentationValueId) {
		this.segmentationValueId = segmentationValueId;
	}

	public Boolean getIsPriorityAsin() {
		return isPriorityAsin;
	}

	public void setIsPriorityAsin(Boolean isPriorityAsin) {
		this.isPriorityAsin = isPriorityAsin;
	}

	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	public Double getIya() {
		return iya;
	}

	public void setIya(Double iya) {
		this.iya = iya;
	}

	public Double getPreviousPercent() {
		return previousPercent;
	}

	public void setPreviousPercent(Double previousPercent) {
		this.previousPercent = previousPercent;
	}

	public Double getLastPercent() {
		return lastPercent;
	}

	public void setLastPercent(Double lastPercent) {
		this.lastPercent = lastPercent;
	}

	public Long getBusinessUnitId() {
		return businessUnitId;
	}

	public void setBusinessUnitId(Long businessUnitId) {
		this.businessUnitId = businessUnitId;
	}

	public String getBusinessUnitName() {
		return businessUnitName;
	}

	public void setBusinessUnitName(String businessUnitName) {
		this.businessUnitName = businessUnitName;
	}

	public String getPlatform() {
		return platform;
	}

	public void setPlatform(String platform) {
		this.platform = platform;
	}

	public Double getChangeFromLastYear() {
		return changeFromLastYear;
	}

	public void setChangeFromLastYear(Double changeFromLastYear) {
		this.changeFromLastYear = changeFromLastYear;
	}

	public Double getChangeFromPreviousPeriod() {
		return changeFromPreviousPeriod;
	}

	public void setChangeFromPreviousPeriod(Double changeFromPreviousPeriod) {
		this.changeFromPreviousPeriod = changeFromPreviousPeriod;
	}

	public Boolean getIsRealTimeSalesData() {
		return isRealTimeSalesData;
	}

	public void setIsRealTimeSalesData(Boolean isRealTimeSalesData) {
		this.isRealTimeSalesData = isRealTimeSalesData;
	}

}
