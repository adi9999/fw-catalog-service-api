package com.flywheel.catalog.resource.model.changereport;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.flywheel.catalog.resource.model.pdp.PdpColumnResourceModel;

/**
 * @author mhameed
 *
 */

@JsonInclude(Include.NON_NULL)
public class ChangeReportResourceModel {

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

	private List<PdpColumnResourceModel> columns;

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

	public List<PdpColumnResourceModel> getColumns() {
		return columns;
	}

	public void setColumns(List<PdpColumnResourceModel> columns) {
		this.columns = columns;
	}

}
