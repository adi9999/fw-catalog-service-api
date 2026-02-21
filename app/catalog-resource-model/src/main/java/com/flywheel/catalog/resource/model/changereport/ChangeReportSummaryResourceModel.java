/**
 * 
 */
package com.flywheel.catalog.resource.model.changereport;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(Include.NON_NULL)
public class ChangeReportSummaryResourceModel {

	private String id;

	private String date;

	private String productTitle;

	private String asinId;

	private String asin;

	private String changeDate;

	private String actionId;

	private String status;

	private String productImage;

	private String pcogs;

	private String avgPCOGS;

	private String platform;

	private String consumerAvailability;

	private String unitsInStock;

	private String openPOs;

	private String asinHealth;

	private Boolean isFlywheelASIN;

	private Double avgObservedPrice;

	private Boolean isPriorityASIN;

	private String uri;

	private String instock_Percentage;

	private String pcogsl4weeks;

	private String lbb_Percentage;

	private String amazonPrice;

	private String buyBoxPrice;

	private String productGroup;

	private String productGroupRank;

	private String buyBoxOwner;

	private String searchSuppressed;

	private String rep_code;

	private String newerVersionASIN;

	private String sellerURL;

	private String primeFlag;

	private String commentId;

	private String comment;

	private String commentUserId;

	private Boolean competitor;
	
	private String clientAccountName;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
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

	public String getConsumerAvailability() {
		return consumerAvailability;
	}

	public void setConsumerAvailability(String consumerAvailability) {
		this.consumerAvailability = consumerAvailability;
	}

	public String getUnitsInStock() {
		return unitsInStock;
	}

	public void setUnitsInStock(String unitsInStock) {
		this.unitsInStock = unitsInStock;
	}

	public String getOpenPOs() {
		return openPOs;
	}

	public void setOpenPOs(String openPOs) {
		this.openPOs = openPOs;
	}

	public String getAsinHealth() {
		return asinHealth;
	}

	public void setAsinHealth(String asinHealth) {
		this.asinHealth = asinHealth;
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

	public String getInstock_Percentage() {
		return instock_Percentage;
	}

	public void setInstock_Percentage(String instock_Percentage) {
		this.instock_Percentage = instock_Percentage;
	}

	public String getPcogsl4weeks() {
		return pcogsl4weeks;
	}

	public void setPcogsl4weeks(String pcogsl4weeks) {
		this.pcogsl4weeks = pcogsl4weeks;
	}

	public String getPcogs() {
		return pcogs;
	}

	public void setPcogs(String pcogs) {
		this.pcogs = pcogs;
	}

	public String getLbb_Percentage() {
		return lbb_Percentage;
	}

	public void setLbb_Percentage(String lbb_Percentage) {
		this.lbb_Percentage = lbb_Percentage;
	}

	public String getAmazonPrice() {
		return amazonPrice;
	}

	public void setAmazonPrice(String amazonPrice) {
		this.amazonPrice = amazonPrice;
	}

	public String getBuyBoxPrice() {
		return buyBoxPrice;
	}

	public void setBuyBoxPrice(String buyBoxPrice) {
		this.buyBoxPrice = buyBoxPrice;
	}

	public String getProductGroup() {
		return productGroup;
	}

	public void setProductGroup(String productGroup) {
		this.productGroup = productGroup;
	}

	public String getProductGroupRank() {
		return productGroupRank;
	}

	public void setProductGroupRank(String productGroupRank) {
		this.productGroupRank = productGroupRank;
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

	public String getRep_code() {
		return rep_code;
	}

	public void setRep_code(String rep_code) {
		this.rep_code = rep_code;
	}

	public String getNewerVersionASIN() {
		return newerVersionASIN;
	}

	public void setNewerVersionASIN(String newerVersionASIN) {
		this.newerVersionASIN = newerVersionASIN;
	}

	public String getSellerURL() {
		return sellerURL;
	}

	public void setSellerURL(String sellerURL) {
		this.sellerURL = sellerURL;
	}

	public String getPrimeFlag() {
		return primeFlag;
	}

	public void setPrimeFlag(String primeFlag) {
		this.primeFlag = primeFlag;
	}

	public String getCommentId() {
		return commentId;
	}

	public void setCommentId(String commentId) {
		this.commentId = commentId;
	}

	public String getCommentUserId() {
		return commentUserId;
	}

	public void setCommentUserId(String commentUserId) {
		this.commentUserId = commentUserId;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public Boolean getCompetitor() {
		return competitor;
	}

	public void setCompetitor(Boolean competitor) {
		this.competitor = competitor;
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

}
