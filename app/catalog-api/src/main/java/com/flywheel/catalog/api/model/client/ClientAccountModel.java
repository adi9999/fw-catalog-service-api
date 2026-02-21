package com.flywheel.catalog.api.model.client;

import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.datatype.ClientAccountType;
import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Size.List;

/**
 * @author mhameed
 *
 */
public class ClientAccountModel extends AbstractModel {

	private String name;

	private ClientAccountType clientType = ClientAccountType.SELLER;

	private ClientAccountCategory clientCategory = ClientAccountCategory.BASIC;

	private String username;

	private String password;

	private String qrCodeImageUrl;

	private String region;

	private Boolean active = Boolean.TRUE;

	@NotNull(message = "Name is required")
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@NotNull(message = "Type is required")
	public ClientAccountType getClientType() {
		return clientType;
	}

	public void setClientType(ClientAccountType clientType) {
		this.clientType = clientType;
	}

	@NotNull(message = "Category is required")
	public ClientAccountCategory getClientCategory() {
		return clientCategory;
	}

	public void setClientCategory(ClientAccountCategory clientCategory) {
		this.clientCategory = clientCategory;
	}

	@NotNull(message = "Username is required")
	@List({ @Size(min = 1, message = "Username is required"),
			@Size(max = 100, message = "Username should not be more than 100 characters long") })
	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	@NotNull(message = "Password is required")
	@List({ @Size(min = 1, message = "Password is required"),
			@Size(max = 50, message = "Password should not be more than 50 characters long") })
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getQrCodeImageUrl() {
		return qrCodeImageUrl;
	}

	public void setQrCodeImageUrl(String qrCodeImageUrl) {
		this.qrCodeImageUrl = qrCodeImageUrl;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	@Override
	public String toString() {
		return "ClientAccountModel [name=" + name + ", clientType=" + clientType + ", clientCategory=" + clientCategory
				+ ", username=" + username + "]";
	}

}
