/**
 * 
 */
package com.flywheel.catalog.api.model.changereport;

/**
 * @author fmushtaq
 *
 */
public class ChangeReportSummaryModel {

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

	private String pcogsl4weeks;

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

	public static ChangeReportSummaryModel build(String id, String date, String productTitle, String asinId,
			String asin, String changeDate, String actionId, String status, String productImage, String avgPCOGS,
			String platform, Boolean isFlywheelASIN, Double avgObservedPrice, Boolean isPriorityASIN, String uri,
			String consumerAvailability, String unitsInStock, String openPOs, String asinHealth,
			String instock_Percentage, String pcogsl4weeks, String pcogs, String lbb_Percentage, String amazonPrice,
			String buyBoxPrice, String productGroup, String productGroupRank, String buyBoxOwner,
			String searchSuppressed, String rep_code, String newerVersionASIN, String sellerURL, String primeFlag,
			String commentId, String comment, String commentUserId, String clientAccountName) {

		ChangeReportSummaryModel model = new ChangeReportSummaryModel();
		model.setId(id);
		model.setDate(date);
		model.setProductTitle(productTitle);
		model.setAsinId(asinId);
		model.setAsin(asin);
		model.setChangeDate(changeDate);
		model.setActionId(actionId);
		model.setStatus(status);
		model.setProductImage(productImage);
		model.setAvgPCOGS(avgPCOGS);
		model.setPlatform(platform);
		model.setIsFlywheelASIN(isFlywheelASIN);
		model.setAvgObservedPrice(avgObservedPrice);
		model.setIsPriorityASIN(isPriorityASIN);
		model.setUri(uri);
		model.setConsumerAvailability(consumerAvailability);
		model.setUnitsInStock(unitsInStock);
		model.setOpenPOs(openPOs);
		model.setAsinHealth(asinHealth);
		model.setUri(uri);
		model.setInstock_Percentage(instock_Percentage);
		model.setPcogsl4weeks(pcogsl4weeks);
		model.setPcogs(pcogs);
		model.setLbb_Percentage(lbb_Percentage);
		model.setAmazonPrice(amazonPrice);
		model.setBuyBoxPrice(buyBoxPrice);
		model.setProductGroup(productGroup);
		model.setProductGroupRank(productGroupRank);
		model.setBuyBoxOwner(buyBoxOwner);
		model.setSearchSuppressed(searchSuppressed);
		model.setRep_code(rep_code);
		model.setNewerVersionASIN(newerVersionASIN);
		model.setSellerURL(sellerURL);
		model.setPrimeFlag(primeFlag);
		model.setCommentId(commentId);
		model.setComment(comment);
		model.setCommentUserId(commentUserId);
		model.setClientAccountName(clientAccountName);
		
		return model;
	}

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
