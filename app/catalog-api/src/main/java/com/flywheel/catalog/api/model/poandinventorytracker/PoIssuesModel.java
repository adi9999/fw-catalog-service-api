/**
 * 
 */
package com.flywheel.catalog.api.model.poandinventorytracker;

import java.util.List;

/**
 * @author fmushtaq
 *
 */
public class PoIssuesModel {

	private Long gtin;
	private Long upc;
	private Long modelNumber;
	private Long clientOrderingStatus;
	private Long casePackSize;
	private Long costPriceCase;

	public static PoIssuesModel build(Long gtin, Long upc, Long modelNumber, Long clientOrderingStatus,
			Long casePackSize, Long costPriceCase) {

		PoIssuesModel model = new PoIssuesModel();
		model.setGtin(gtin);
		model.setUpc(upc);
		model.setModelNumber(modelNumber);
		model.setClientOrderingStatus(clientOrderingStatus);
		model.setCasePackSize(casePackSize);
		model.setCostPriceCase(costPriceCase);

		return model;
	}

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
