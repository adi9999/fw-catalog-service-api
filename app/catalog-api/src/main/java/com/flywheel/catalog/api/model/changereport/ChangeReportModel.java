package com.flywheel.catalog.api.model.changereport;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;

import java.util.List;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportModel {

	private String id;

	private String productTitle;

	private String asinId;

	private String asin;

	private String changeDate;

	private String changeType;

	private String newValue;

	private String oldValue;

	private String actionId;

	private String status;

	private String productImage;

	private String avgPCOGS;

	private String platform;

	private String comments;

	private Boolean isFlywheelASIN;

	private Double avgObservedPrice;

	private Boolean isPriorityASIN;

	private String uri;

	private String screenShot_URL;

	private String clientAccountName;

	private String dataSource;

	private List<PdpColumnModel> columns;

	public static ChangeReportModel build(String id, String productTitle, String asinId, String asin, String changeDate,
			String changeType, String newValue, String oldValue, String actionId, String status, String productImage,
			String avgPCOGS, String platform, String comments, Boolean isFlywheelASIN, Double avgObservedPrice,
			Boolean isPriorityASIN, String uri, String screenShot_URL, String clientAccountName, String dataSource,
			List<PdpColumnModel> columns) {

		ChangeReportModel model = new ChangeReportModel();
		model.setId(id);
		model.setAsinId(asinId);
		model.setChangeDate(changeDate);
		model.setChangeType(changeType);
		model.setNewValue(newValue);
		model.setOldValue(oldValue);
		model.setActionId(actionId);
		model.setStatus(status);
		model.setProductImage(productImage);
		model.setAvgPCOGS(avgPCOGS);
		model.setPlatform(platform);
		model.setIsFlywheelASIN(isFlywheelASIN);
		model.setAvgObservedPrice(avgObservedPrice);
		model.setIsPriorityASIN(isPriorityASIN);
		model.setUri(uri);
		model.setScreenShot_URL(screenShot_URL);
		model.setClientAccountName(clientAccountName);
		model.setDataSource(dataSource);
		model.setColumns(columns);
		return model;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getProductTitle() {
		return productTitle;
	}

	public void setProductTitle(String productTitle) {
		this.productTitle = productTitle;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getChangeDate() {
		return changeDate;
	}

	public void setChangeDate(String changeDate) {
		this.changeDate = changeDate;
	}

	public String getChangeType() {
		return changeType;
	}

	public void setChangeType(String changeType) {
		this.changeType = changeType;
	}

	public String getNewValue() {
		return newValue;
	}

	public void setNewValue(String newValue) {
		this.newValue = newValue;
	}

	public String getOldValue() {
		return oldValue;
	}

	public void setOldValue(String oldValue) {
		this.oldValue = oldValue;
	}

	public String getActionId() {
		return actionId;
	}

	public void setActionId(String actionId) {
		this.actionId = actionId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getProductImage() {
		return productImage;
	}

	public void setProductImage(String productImage) {
		this.productImage = productImage;
	}

	public String getAvgPCOGS() {
		return avgPCOGS;
	}

	public void setAvgPCOGS(String avgPCOGS) {
		this.avgPCOGS = avgPCOGS;
	}

	public String getPlatform() {
		return platform;
	}

	public void setPlatform(String platform) {
		this.platform = platform;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public Boolean getIsFlywheelASIN() {
		return isFlywheelASIN;
	}

	public void setIsFlywheelASIN(Boolean isFlywheelASIN) {
		this.isFlywheelASIN = isFlywheelASIN;
	}

	public Double getAvgObservedPrice() {
		return avgObservedPrice;
	}

	public void setAvgObservedPrice(Double avgObservedPrice) {
		this.avgObservedPrice = avgObservedPrice;
	}

	public Boolean getIsPriorityASIN() {
		return isPriorityASIN;
	}

	public void setIsPriorityASIN(Boolean isPriorityASIN) {
		this.isPriorityASIN = isPriorityASIN;
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getScreenShot_URL() {
		return screenShot_URL;
	}

	public void setScreenShot_URL(String screenShot_URL) {
		this.screenShot_URL = screenShot_URL;
	}

	public String getAsinId() {
		return asinId;
	}

	public void setAsinId(String asinId) {
		this.asinId = asinId;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public String getDataSource() {
		return dataSource;
	}

	public void setDataSource(String dataSource) {
		this.dataSource = dataSource;
	}

	public List<PdpColumnModel> getColumns() {
		return columns;
	}

	public void setColumns(List<PdpColumnModel> columns) {
		this.columns = columns;
	}

}
