package com.flywheel.catalog.api.model.poandinventorytracker;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author akhawar
 */

public class ComparisonModel {

	private String rowKey;
	private Double submittedOrdersCurrent;
	private Double acceptedOrdersCurrent;
	private Double submittedOrdersPrevious;
	private Double acceptedOrdersPrevious;
	private Double submittedOrdersFytd;
	private Double acceptedOrdersFytd;
	private Double submittedOrdersLfytd;
	private Double acceptedOrdersLfytd;
	private Double cutRate;
	private Double cutRateFytd;
	private Double cutRateLfytd;
	private Double submittedOrdersPercentageChange;
	private Double acceptedOrdersPercentageChange;
	private Double cutRatePercentageChange;
	private Double poQuantityPercentageChange;
	private Double submittedOrdersFytdPercentageChange;
	private Double acceptedOrdersFytdPercentageChange;
	private Double cutRateFytdPercentageChange;
	private Double poQuantityFytdPercentageChange;
	private Double poQuantityCurrent;
	private Double poQuantityPrevious;
	private Double poQuantityFytd;
	private Double poQuantityLfytd;
	private Double rejectedOrdersPercentage;
	private Integer day;
	private Integer weekOrMonth;
	private Integer year;

	public ComparisonModel() {
		this.submittedOrdersCurrent = null;
		this.acceptedOrdersCurrent = null;
		this.submittedOrdersPrevious = null;
		this.acceptedOrdersPrevious = null;
		this.submittedOrdersFytd = null;
		this.acceptedOrdersFytd = null;
		this.submittedOrdersLfytd = null;
		this.acceptedOrdersLfytd = null;
		this.cutRate = null;
		this.cutRateFytd = null;
		this.cutRateLfytd = null;
	}

	public ComparisonModel(Integer day, Integer weekOrMonth, Integer year) {
		this.day = day;
		this.weekOrMonth = weekOrMonth;
		this.year = year;

		this.submittedOrdersCurrent = null;
		this.acceptedOrdersCurrent = null;
		this.submittedOrdersPrevious = null;
		this.acceptedOrdersPrevious = null;
		this.submittedOrdersFytd = null;
		this.acceptedOrdersFytd = null;
		this.submittedOrdersLfytd = null;
		this.acceptedOrdersLfytd = null;
		this.cutRate = null;
		this.cutRateFytd = null;
		this.cutRateLfytd = null;
	}

	private ComparisonModel(ResultSet resultSet) throws SQLException {
		this.rowKey = resultSet.getString("rowKey");

		this.submittedOrdersCurrent = resultSet.getDouble("submittedOrders");
		this.submittedOrdersCurrent = resultSet.wasNull() ? null : this.submittedOrdersCurrent;

		this.acceptedOrdersCurrent = resultSet.getDouble("acceptedOrders");
		this.acceptedOrdersCurrent = resultSet.wasNull() ? null : this.acceptedOrdersCurrent;

		this.cutRate = resultSet.getDouble("cutRate");
		this.cutRate = resultSet.wasNull() ? null : this.cutRate;

		this.poQuantityCurrent = resultSet.getDouble("poQuantity");
		this.poQuantityCurrent = resultSet.wasNull() ? null : this.poQuantityCurrent;

		this.year = resultSet.getInt("aggregatedYear");
		this.year = resultSet.wasNull() ? null : this.year;

		this.weekOrMonth = resultSet.getInt("aggregatedWeekOrMonth");
		this.weekOrMonth = resultSet.wasNull() ? null : this.weekOrMonth;

		this.day = resultSet.getInt("aggregatedDay");
		this.day = resultSet.wasNull() ? null : this.day;
	}

	public static ComparisonModel build(ResultSet resultSet) throws SQLException {
		return new ComparisonModel(resultSet);
	}

	public String getRowKey() {
		return rowKey;
	}

	public void setRowKey(String rowKey) {
		this.rowKey = rowKey;
	}

	public Double getSubmittedOrdersCurrent() {
		return submittedOrdersCurrent;
	}

	public void setSubmittedOrdersCurrent(Double submittedOrdersCurrent) {
		this.submittedOrdersCurrent = submittedOrdersCurrent;
	}

	public Double getAcceptedOrdersCurrent() {
		return acceptedOrdersCurrent;
	}

	public void setAcceptedOrdersCurrent(Double acceptedOrdersCurrent) {
		this.acceptedOrdersCurrent = acceptedOrdersCurrent;
	}

	public Double getSubmittedOrdersPrevious() {
		return submittedOrdersPrevious;
	}

	public void setSubmittedOrdersPrevious(Double submittedOrdersPrevious) {
		this.submittedOrdersPrevious = submittedOrdersPrevious;
	}

	public Double getAcceptedOrdersPrevious() {
		return acceptedOrdersPrevious;
	}

	public void setAcceptedOrdersPrevious(Double acceptedOrdersPrevious) {
		this.acceptedOrdersPrevious = acceptedOrdersPrevious;
	}

	public Double getSubmittedOrdersFytd() {
		return submittedOrdersFytd;
	}

	public void setSubmittedOrdersFytd(Double submittedOrdersFytd) {
		this.submittedOrdersFytd = submittedOrdersFytd;
	}

	public Double getAcceptedOrdersFytd() {
		return acceptedOrdersFytd;
	}

	public void setAcceptedOrdersFytd(Double acceptedOrdersFytd) {
		this.acceptedOrdersFytd = acceptedOrdersFytd;
	}

	public Double getSubmittedOrdersLfytd() {
		return submittedOrdersLfytd;
	}

	public void setSubmittedOrdersLfytd(Double submittedOrdersLfytd) {
		this.submittedOrdersLfytd = submittedOrdersLfytd;
	}

	public Double getAcceptedOrdersLfytd() {
		return acceptedOrdersLfytd;
	}

	public void setAcceptedOrdersLfytd(Double acceptedOrdersLfytd) {
		this.acceptedOrdersLfytd = acceptedOrdersLfytd;
	}

	public Double getCutRate() {
		return cutRate;
	}

	public void setCutRate(Double cutRate) {
		this.cutRate = cutRate;
	}

	public Double getCutRateFytd() {
		return cutRateFytd;
	}

	public void setCutRateFytd(Double cutRateFytd) {
		this.cutRateFytd = cutRateFytd;
	}

	public Double getCutRateLfytd() {
		return cutRateLfytd;
	}

	public void setCutRateLfytd(Double cutRateLfytd) {
		this.cutRateLfytd = cutRateLfytd;
	}

	public Double getSubmittedOrdersPercentageChange() {
		return submittedOrdersPercentageChange;
	}

	public void setSubmittedOrdersPercentageChange(Double submittedOrdersPercentageChange) {
		this.submittedOrdersPercentageChange = submittedOrdersPercentageChange;
	}

	public Double getAcceptedOrdersPercentageChange() {
		return acceptedOrdersPercentageChange;
	}

	public void setAcceptedOrdersPercentageChange(Double acceptedOrdersPercentageChange) {
		this.acceptedOrdersPercentageChange = acceptedOrdersPercentageChange;
	}

	public Double getCutRatePercentageChange() {
		return cutRatePercentageChange;
	}

	public void setCutRatePercentageChange(Double cutRatePercentageChange) {
		this.cutRatePercentageChange = cutRatePercentageChange;
	}

	public Double getSubmittedOrdersFytdPercentageChange() {
		return submittedOrdersFytdPercentageChange;
	}

	public void setSubmittedOrdersFytdPercentageChange(Double submittedOrdersFytdPercentageChange) {
		this.submittedOrdersFytdPercentageChange = submittedOrdersFytdPercentageChange;
	}

	public Double getAcceptedOrdersFytdPercentageChange() {
		return acceptedOrdersFytdPercentageChange;
	}

	public void setAcceptedOrdersFytdPercentageChange(Double acceptedOrdersFytdPercentageChange) {
		this.acceptedOrdersFytdPercentageChange = acceptedOrdersFytdPercentageChange;
	}

	public Double getCutRateFytdPercentageChange() {
		return cutRateFytdPercentageChange;
	}

	public void setCutRateFytdPercentageChange(Double cutRateFytdPercentageChange) {
		this.cutRateFytdPercentageChange = cutRateFytdPercentageChange;
	}

	public Double getPoQuantityCurrent() {
		return poQuantityCurrent;
	}

	public void setPoQuantityCurrent(Double poQuantityCurrent) {
		this.poQuantityCurrent = poQuantityCurrent;
	}

	public Double getPoQuantityPrevious() {
		return poQuantityPrevious;
	}

	public void setPoQuantityPrevious(Double poQuantityPrevious) {
		this.poQuantityPrevious = poQuantityPrevious;
	}

	public Integer getDay() {
		return day;
	}

	public void setDay(Integer day) {
		this.day = day;
	}

	public Integer getWeekOrMonth() {
		return weekOrMonth;
	}

	public void setWeekOrMonth(Integer weekOrMonth) {
		this.weekOrMonth = weekOrMonth;
	}

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer year) {
		this.year = year;
	}

	public Double getPoQuantityFytd() {
		return poQuantityFytd;
	}

	public void setPoQuantityFytd(Double poQuantityFytd) {
		this.poQuantityFytd = poQuantityFytd;
	}

	public Double getPoQuantityLfytd() {
		return poQuantityLfytd;
	}

	public void setPoQuantityLfytd(Double poQuantityLfytd) {
		this.poQuantityLfytd = poQuantityLfytd;
	}

	public Double getPoQuantityPercentageChange() {
		return poQuantityPercentageChange;
	}

	public void setPoQuantityPercentageChange(Double poQuantityPercentageChange) {
		this.poQuantityPercentageChange = poQuantityPercentageChange;
	}

	public Double getPoQuantityFytdPercentageChange() {
		return poQuantityFytdPercentageChange;
	}

	public void setPoQuantityFytdPercentageChange(Double poQuantityFytdPercentageChange) {
		this.poQuantityFytdPercentageChange = poQuantityFytdPercentageChange;
	}

    public Double getRejectedOrdersPercentage() {
        return rejectedOrdersPercentage;
    }

    public void setRejectedOrdersPercentage(Double rejectedOrdersPercentage) {
        this.rejectedOrdersPercentage = rejectedOrdersPercentage;
    }
}
