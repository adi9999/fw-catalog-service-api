/**
 * 
 */
package com.flywheel.catalog.resource.model.poandinventorytracker;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PoIssuesResourceModel {

	private Long gtin;
	private Long upc;
	private Long modelNumber;
	private Long clientOrderingStatus;
	private Long casePackSize;
	private Long costPriceCase;

	public Long getGtin() {
		return gtin;
	}

	public void setGtin(Long gtin) {
		this.gtin = gtin;
	}

	public Long getUpc() {
		return upc;
	}

	public void setUpc(Long upc) {
		this.upc = upc;
	}

	public Long getModelNumber() {
		return modelNumber;
	}

	public void setModelNumber(Long modelNumber) {
		this.modelNumber = modelNumber;
	}

	public Long getClientOrderingStatus() {
		return clientOrderingStatus;
	}

	public void setClientOrderingStatus(Long clientOrderingStatus) {
		this.clientOrderingStatus = clientOrderingStatus;
	}

	public Long getCasePackSize() {
		return casePackSize;
	}

	public void setCasePackSize(Long casePackSize) {
		this.casePackSize = casePackSize;
	}

	public Long getCostPriceCase() {
		return costPriceCase;
	}

	public void setCostPriceCase(Long costPriceCase) {
		this.costPriceCase = costPriceCase;
	}

}
