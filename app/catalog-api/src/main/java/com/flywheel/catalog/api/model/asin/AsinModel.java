package com.flywheel.catalog.api.model.asin;

import com.flywheel.catalog.api.model.client.ClientAccountModel;
import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author akhawar
 */

public class AsinModel extends AbstractModel {

	private ClientAccountModel clientAccount;
	
	private String asin;

	private String asinTitle;

	private String upc;

	private Float cost;

	private Boolean isScrapable = Boolean.FALSE;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	private String productImage;

	private String uri;

	@NotNull(message = "Client Account is required")
	public ClientAccountModel getClientAccount() {
		return clientAccount;
	}

	public void setClientAccount(ClientAccountModel clientAccount) {
		this.clientAccount = clientAccount;
	}
	
	@Size.List({ @Size(min = 1, message = "UPC must have at least 1 character"),
			@Size(max = 20, message = "UPC should not be more than 20 characters long") })
	public String getUpc() {
		return upc;
	}

	@NotNull(message = "ASIN is required")
	@Size.List({ @Size(min = 1, message = "ASIN is required"),
			@Size(max = 20, message = "ASIN should not be more than 20 characters long") })
	public String getAsin() {
		return asin;
	}

	public Boolean getActive() {
		return active;
	}

	public Boolean getDeleted() {
		return deleted;
	}

	public Boolean getScrapable() {
		return isScrapable;
	}

	@Size.List({ @Size(min = 1, message = "ASIN title must have at least 1 character"),
			@Size(max = 500, message = "ASIN title should not be more than 500 characters long") })
	public String getAsinTitle() {
		return asinTitle;
	}

	public Float getCost() {
		return cost;
	}

	public void setCost(Float cost) {
		this.cost = cost;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public void setAsinTitle(String asinTitle) {
		this.asinTitle = asinTitle;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public void setScrapable(Boolean scrapable) {
		isScrapable = scrapable;
	}

	public void setUpc(String upc) {
		this.upc = upc;
	}

	public String getProductImage() {
		return productImage;
	}

	public void setProductImage(String productImage) {
		this.productImage = productImage;
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}
}
