package com.flywheel.catalog.api.model.poandinventorytracker;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author akhawar
 */

public class AsinPoTrackerModel {

    private Long asinId;
    private String asin;
    private String asinTitle;
    private String clientAccountName;
    private String productImage;
    private String vendorCode;
    private Double submittedOrders;
    private Double acceptedOrders;
    private String lastOrderedOnDate;
    private Boolean isPriorityAsin;

    public AsinPoTrackerModel(){

    }

    private AsinPoTrackerModel(ResultSet resultSet) throws SQLException {

        this.asinId = resultSet.getLong("asinId");
        this.asinId = resultSet.wasNull() ? null : this.asinId;

        this.asin = resultSet.getString("asin");
        this.asin = resultSet.wasNull() ? null : this.asin;

        this.asinTitle = resultSet.getString("asinTitle");
        this.asinTitle = resultSet.wasNull() ? null : this.asinTitle;

        this.clientAccountName = resultSet.getString("clientAccountName");
        this.clientAccountName = resultSet.wasNull() ? null : this.clientAccountName;

        this.productImage = resultSet.getString("productImage");
        this.productImage = resultSet.wasNull() ? null : this.productImage;

        this.vendorCode = resultSet.getString("vendorCode");
        this.vendorCode = resultSet.wasNull() ? null : this.vendorCode;

        this.submittedOrders = resultSet.getDouble("submittedOrders");
        this.submittedOrders = resultSet.wasNull() ? null : this.submittedOrders;

        this.acceptedOrders = resultSet.getDouble("acceptedOrders");
        this.acceptedOrders = resultSet.wasNull() ? null : this.acceptedOrders;

        this.lastOrderedOnDate = resultSet.getString("lastOrderedOnDate");
        this.lastOrderedOnDate = resultSet.wasNull() ? null : this.lastOrderedOnDate;

        this.isPriorityAsin = resultSet.getBoolean("priorityAsin");
        this.isPriorityAsin = resultSet.wasNull() ? null : this.isPriorityAsin;
    }

    public static AsinPoTrackerModel build(ResultSet resultset) throws SQLException {
        return new AsinPoTrackerModel(resultset);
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

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public String getVendorCode() {
        return vendorCode;
    }

    public void setVendorCode(String vendorCode) {
        this.vendorCode = vendorCode;
    }

    public Double getSubmittedOrders() {
        return submittedOrders;
    }

    public void setSubmittedOrders(Double submittedOrders) {
        this.submittedOrders = submittedOrders;
    }

    public Double getAcceptedOrders() {
        return acceptedOrders;
    }

    public void setAcceptedOrders(Double acceptedOrders) {
        this.acceptedOrders = acceptedOrders;
    }

    public String getLastOrderedOnDate() {
        return lastOrderedOnDate;
    }

    public void setLastOrderedOnDate(String lastOrderedOnDate) {
        this.lastOrderedOnDate = lastOrderedOnDate;
    }

    public Boolean getPriorityAsin() {
        return isPriorityAsin;
    }

    public void setPriorityAsin(Boolean priorityAsin) {
        isPriorityAsin = priorityAsin;
    }
}
