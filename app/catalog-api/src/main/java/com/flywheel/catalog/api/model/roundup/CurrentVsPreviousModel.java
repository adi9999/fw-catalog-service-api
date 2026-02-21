package com.flywheel.catalog.api.model.roundup;

import com.flywheel.commons.currency.CurrencyContaining;
import com.flywheel.commons.datatype.Interval;
import com.flywheel.commons.datatype.ReportingMetric;
import com.flywheel.commons.validation.ParameterCheck;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author akhawar
 */

public class CurrentVsPreviousModel implements CurrencyContaining {

	private String segmentationType;
	private String segmentationValue;
	private String asin;
	private String asinTitle;
	private String clientAccountName;
	private Integer hour;
	private Integer day;
	private Integer month;
	private Integer week;
	private Integer year;
	private Double revenue;
	private Double shippedCogs;
	private Double units;
	private Double orderedUnits;
	private Double orderedRevenue;
	private Double current;
	private Double previous;
	private Double last;
	private Double percentageChange;
	private Double averageSellingPrice;
	private String rowKey;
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
	
	private String countryCode;			// the country of the BU
	private String currencyCode;		// the currency identifier of the monetary values

	private Integer totalpages;

	private Double changeFromLastYear;
	private Double changeFromPreviousPeriod;
	private Boolean isRealTimeSalesData = false;
	public CurrentVsPreviousModel() {
	}

	// Copy Constructor
	public CurrentVsPreviousModel(CurrentVsPreviousModel model) {
		this.segmentationType = model.segmentationType;
		this.segmentationValue = model.segmentationValue;
		this.asin = model.asin;
		this.asinTitle = model.asinTitle;
		this.clientAccountName = model.clientAccountName;
		this.hour = model.hour;
		this.day = model.day;
		this.month = model.month;
		this.week = model.week;
		this.year = model.year;
		this.revenue = model.revenue;
		this.shippedCogs = model.shippedCogs;
		this.units = model.units;
		this.orderedUnits = model.orderedUnits;
		this.orderedRevenue = model.orderedRevenue;
		this.current = model.current;
		this.previous = model.previous;
		this.last = model.last;
		this.percentageChange = model.percentageChange;
		this.averageSellingPrice = model.averageSellingPrice;
		this.rowKey = model.rowKey;
		this.segmentationTypeId = model.segmentationTypeId;
		this.segmentationValueId = model.segmentationValueId;
		this.isPriorityAsin = model.isPriorityAsin;
		this.asinId = model.asinId;
		this.iya = model.iya;
		this.previousPercent = model.previousPercent;
		this.lastPercent = model.lastPercent;
		this.changeFromLastYear = model.changeFromLastYear;
		this.changeFromPreviousPeriod = model.changeFromPreviousPeriod;
		this.isRealTimeSalesData = model.isRealTimeSalesData;
	}

	private CurrentVsPreviousModel(ReportingMetric reportingMetric, Map<String, Object> entry) {

		super();

		asinId = (Long) entry.getOrDefault("asinId", null);
		isPriorityAsin = (Boolean) entry.getOrDefault("isPriorityAsin", null);

		segmentationType = (String) entry.getOrDefault("segmentation_name", null);
		segmentationValue = (String) entry.getOrDefault("segmentation_value", null);
		asin = (String) entry.getOrDefault("asin", null);

		asinTitle = (String) entry.getOrDefault("asin_title", null);

		clientAccountName = (String) entry.getOrDefault("clientAccountName", null);

		week = (Integer) entry.getOrDefault("weekofyear", null);
		month = (Integer) entry.getOrDefault("month", null);
		year = (Integer) entry.getOrDefault("year", null);
		day = (Integer) entry.getOrDefault("dayofyear", null);
		hour = (Integer) entry.getOrDefault("hour", null);

		final String reportMetricSpecificKey = reportingMetric == ReportingMetric.SHIPPED_COGS ? "shippedCogs"
				: reportingMetric == ReportingMetric.SHIPPED_UNITS ? "units"
						: reportingMetric == ReportingMetric.ORDERED_REVENUE ? "revenue"
								: reportingMetric == ReportingMetric.ORDERED_UNITS ? "units"
										: reportingMetric == ReportingMetric.SHIPPED_REVENUE ? "revenue"
												: StringUtils.EMPTY;

		revenue = entry.getOrDefault("revenue", null) == null ? null
				: ((BigDecimal) entry.get("revenue")).doubleValue();

		shippedCogs = entry.getOrDefault("shippedCogs", null) == null ? null
				: ((BigDecimal) entry.get("shippedCogs")).doubleValue();

		units = entry.getOrDefault("units", null) == null ? null : ((BigDecimal) entry.get("units")).doubleValue();

		orderedUnits = entry.getOrDefault("orderedUnits", null) == null ? null
				: ((BigDecimal) entry.get("orderedUnits")).doubleValue();

		orderedRevenue = entry.getOrDefault("orderedRevenue", null) == null ? null
				: ((BigDecimal) entry.get("orderedRevenue")).doubleValue();

		current = entry.getOrDefault(reportMetricSpecificKey, null) == null ? null
				: ((BigDecimal) entry.get(reportMetricSpecificKey)).doubleValue();

		averageSellingPrice = entry.getOrDefault("averageSellingPrice", null) == null ? null
				: ((BigDecimal) entry.getOrDefault("averageSellingPrice", null)).doubleValue();

		rowKey = (String) entry.getOrDefault("rowKey", null);

		segmentationTypeId = entry.getOrDefault("typeId", null) == null ? null : (Long) entry.get("typeId");

		segmentationValueId = entry.getOrDefault("valueId", null) == null ? null : (Long) entry.get("valueId");

		businessUnitId = Long.valueOf(entry.getOrDefault("business_unit_id", "0").toString());
		businessUnitName = (String) entry.getOrDefault("business_unit_name", null);
		platform = (String) entry.getOrDefault("platform", null);
		String source = (String) entry.getOrDefault("currentSource", null);
		if(source !=null && source.equalsIgnoreCase("REAL TIME INGESTION")) {
			isRealTimeSalesData = true;
		} else {
			isRealTimeSalesData = false;
		}
		
		countryCode = (String) entry.getOrDefault("countryregion", null);
		countryCode = countryCode != null ? countryCode.trim() : null;
		changeFromLastYear = (current == null ? 0 : current) - (last == null ? 0 : last);
		changeFromPreviousPeriod = (current == null ? 0 : current) - (previous == null ? 0 : previous);

	}

	public CurrentVsPreviousModel(Double current) {
		this.current = current;
		this.shippedCogs = current;
		this.revenue = current;
		this.units = current;
	}

	public CurrentVsPreviousModel(Interval interval, Integer intervalValue, Integer year) {

		if (interval == Interval.MONTHLY)
			this.month = intervalValue;
		else if (interval == Interval.WEEKLY)
			this.week = intervalValue;
		else if (interval == Interval.DAILY)
			this.day = intervalValue;

		this.year = year;
	}

	public static CurrentVsPreviousModel build(ReportingMetric reportingMetric, Map<String, Object> entry) {
		return new CurrentVsPreviousModel(reportingMetric, entry);
	}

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

	public Integer getWeek() {
		return week;
	}

	public void setWeek(Integer week) {
		this.week = week;
	}

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer year) {
		this.year = year;
	}

	public Double getRevenue() {
		return revenue;
	}

	public void setRevenue(Double revenue) {
		this.revenue = revenue;
	}

	public Double getShippedCogs() {
		return shippedCogs;
	}

	public void setShippedCogs(Double shippedCogs) {
		this.shippedCogs = shippedCogs;
	}

	public Double getUnits() {
		return units;
	}

	public void setUnits(Double units) {
		this.units = units;
	}

	public Double getOrderedUnits() {
		return orderedUnits;
	}

	public void setOrderedUnits(Double orderedUnits) {
		this.orderedUnits = orderedUnits;
	}

	public Double getOrderedRevenue() {
		return orderedRevenue;
	}

	public void setOrderedRevenue(Double orderedRevenue) {
		this.orderedRevenue = orderedRevenue;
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

	public String getRowKey() {
		return rowKey;
	}

	public void setRowKey(String rowKey) {
		this.rowKey = rowKey;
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

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}

	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
	
	public String getBusinessUnit() {
		return String.format("%d - %s", businessUnitId, businessUnitName);
	}

	public Integer getTotalpages() {
		return totalpages;
	}

	public void setTotalpages(Integer totalpages) {
		this.totalpages = totalpages;
	}
	
	@Override
	public String getCountry() {
		return countryCode;
	}
	
	@Override
	public String getCurrency() {
		return currencyCode;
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

	@Override
	public void convertCurrency(String currencyCode, Double exchangeRate) {

		ParameterCheck.notNull(currencyCode, "currencyCode");
		ParameterCheck.isStrictlyPositive(exchangeRate, "exchangeRate");

		this.currencyCode = currencyCode;
		this.revenue = this.revenue != null ? exchangeRate * this.revenue : null;
		this.averageSellingPrice = this.averageSellingPrice != null ? exchangeRate * this.averageSellingPrice : null;
		this.shippedCogs = this.shippedCogs != null ? exchangeRate * this.shippedCogs : null;
		this.orderedRevenue = this.orderedRevenue != null ? exchangeRate * this.orderedRevenue : null;
		this.current = this.current != null ? exchangeRate * this.current : null;
	}

	public CurrentVsPreviousModel add(CurrentVsPreviousModel model)
	{
		if (model != null && model.getCurrent() != null && this.getCurrent() != null) {
			this.current = this.getCurrent() + model.getCurrent();
		} else {
			if(model != null && model.getCurrent()!=null)
			{
				this.current = model.getCurrent();
			}
		}

		if (model != null && model.getUnits() != null && this.getUnits() != null) {
			this.units = this.getUnits() + model.getUnits();
		} else {
			if(model != null && model.getUnits()!=null)
			{
				this.units = model.getUnits();
			}
		}

		if (model != null && model.getRevenue() != null && this.getRevenue() != null) {
			this.revenue = this.getRevenue() + model.getRevenue();
		} else {
			if(model != null && model.getRevenue()!=null)
			{
				this.revenue = model.getRevenue();
			}
		}


		if (model != null && model.getShippedCogs() != null && this.getShippedCogs() != null) {
			this.shippedCogs = this.getShippedCogs() + model.getShippedCogs();
		} else {
			if(model != null && model.getShippedCogs()!=null)
			{
				this.shippedCogs = model.getShippedCogs();
			}
		}


		if (model != null && model.getOrderedRevenue() != null && this.getOrderedRevenue() != null) {
			this.orderedRevenue = this.getOrderedRevenue() + model.getOrderedRevenue();
		} else {
			if(model != null && model.getOrderedRevenue()!=null)
			{
				this.orderedRevenue = model.getOrderedRevenue();
			}
		}


		if (model != null && model.getAverageSellingPrice() != null && this.getAverageSellingPrice() != null) {
			this.averageSellingPrice = this.getAverageSellingPrice() + model.getAverageSellingPrice();
		} else {
			if(model != null && model.getAverageSellingPrice()!=null)
			{
				this.averageSellingPrice = model.getAverageSellingPrice();
			}
		}
		return this;
	}

}
