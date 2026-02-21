package com.flywheel.catalog.persistence.entity.client;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.hibernate.annotations.Type;

import com.flywheel.commons.datatype.ClientAccountCategory;
import com.flywheel.commons.datatype.ClientAccountType;
import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author mhameed
 *
 */
@Entity
@Table(name = "T_CLIENT_ACCOUNT")
@NamedQueries({
		@NamedQuery(query = "SELECT ca FROM ClientAccountEntity ca WHERE ca.name = :clientName", name = ClientAccountEntity.GET_CLIENT_ACCOUNT_BY_NAME) })
public class ClientAccountEntity extends AbstractEntity {

	public static final String GET_CLIENT_ACCOUNT_BY_NAME = "GET_CLIENT_ACCOUNT_BY_NAME";

	private String name;

	private ClientAccountType clientType = ClientAccountType.SELLER;

	private ClientAccountCategory clientCategory = ClientAccountCategory.BASIC;

	private String username;

	private String password;

	private String qrCodeImageUrl;

	private String region;

	private Boolean active = Boolean.TRUE;

	@Column(name = "NAME", nullable = false, unique = true, length = 100)
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Enumerated(EnumType.STRING)
	@Column(name = "ACCOUNT_TYPE", nullable = false, length = 50)
	public ClientAccountType getClientType() {
		return clientType;
	}

	public void setClientType(ClientAccountType clientType) {
		this.clientType = clientType;
	}

	@Enumerated(EnumType.STRING)
	@Column(name = "CATEGORY", nullable = false, length = 20)
	public ClientAccountCategory getClientCategory() {
		return clientCategory;
	}

	public void setClientCategory(ClientAccountCategory clientCategory) {
		this.clientCategory = clientCategory;
	}

	@Column(name = "USERNAME", nullable = false, unique = true, length = 100)
	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	@Column(name = "PASSWORD", nullable = false, length = 50)
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	@Column(name = "QRCODE_IMAGE_URL", nullable = true, length = 500)
	public String getQrCodeImageUrl() {
		return qrCodeImageUrl;
	}

	public void setQrCodeImageUrl(String qrCodeImageUrl) {
		this.qrCodeImageUrl = qrCodeImageUrl;
	}

	@Column(name = "REGION", length = 5)
	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_ACTIVE", nullable = false, length = 1)
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

}
