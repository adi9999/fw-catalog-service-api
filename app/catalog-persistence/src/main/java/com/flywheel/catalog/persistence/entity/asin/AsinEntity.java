package com.flywheel.catalog.persistence.entity.asin;

import javax.persistence.*;

import org.hibernate.annotations.Type;

import com.flywheel.catalog.persistence.entity.client.ClientAccountEntity;
import com.flywheel.commons.entity.AbstractEntity;


/**
 * @author akhawar
 */

@Entity
@NamedQueries({
		@NamedQuery(query =
				"SELECT asin FROM AsinEntity AS asin " +
						"INNER JOIN asin.clientAccount AS clientAccount " +
						"WHERE " +
						"clientAccount.id = :clientAccountId AND " +
						"asin.asin IN (:asins) AND " +
						"asin.deleted = false",
				name = AsinEntity.GET_ASINS_BY_CLIENT_ACCOUNT_AND_ASINS),

		@NamedQuery(query =
				"SELECT asin FROM AsinEntity AS asin " +
						"WHERE " +
						"asin.id IN (:asinIds) AND " +
						"asin.deleted = false AND asin.active = true",
				name = AsinEntity.GET_ALL_BY_ASIN_IDS),

		@NamedQuery(query =
				"SELECT asin FROM AsinEntity AS asin " +
						"INNER JOIN FETCH asin.clientAccount AS clientAccount " +
						"WHERE " +
						"asin.asin IN (:asins) AND " +
						"asin.deleted = false AND asin.active = true",
				name = AsinEntity.GET_ASINS_BY_ASIN_STRING)
})
@Table(name = "T_ASIN")
public class AsinEntity extends AbstractEntity {

	public static final String GET_ASINS_BY_CLIENT_ACCOUNT_AND_ASINS = "GET_ASINS_BY_CLIENT_ACCOUNT_AND_ASINS";

	public static final String GET_ASINS_BY_ASIN_STRING = "GET_ASINS_BY_ASIN_STRING";

	public static final String GET_ALL_BY_ASIN_IDS = "GET_ALL_BY_ASIN_IDS";

	private ClientAccountEntity clientAccount;

	private String asin;

	private String asinTitle;

	private String upc;

	private Float cost;

	private Boolean isScrapable = Boolean.FALSE;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	private String productImage;

	private String uri;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CLIENT_ACCOUNT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ASIN_TO_CLIENT_ACCOUNT"))
	public ClientAccountEntity getClientAccount() {
		return clientAccount;
	}

	public void setClientAccount(ClientAccountEntity clientAccount) {
		this.clientAccount = clientAccount;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_ACTIVE", nullable = false, length = 1)
	public Boolean getActive() {
		return active;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_DELETED", nullable = false, length = 1)
	public Boolean getDeleted() {
		return deleted;
	}

	@Column(name = "ASIN_TITLE", nullable = true, length = 500)
	public String getAsinTitle() {
		return asinTitle;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_SCRAPABLE", nullable = false, length = 1)
	public Boolean getScrapable() {
		return isScrapable;
	}

	@Column(name = "ASIN", nullable = false, length = 20)
	public String getAsin() {
		return asin;
	}

	@Column(name = "UPC")
	public String getUpc() {
		return upc;
	}

	@Column(name = "COST")
	public Float getCost() {
		return cost;
	}

	@Column(name = "product_image")
	public String getProductImage() {
		return productImage;
	}

	@Column(name = "URI")
	public String getUri() {
		return uri;
	}

	public void setCost(Float cost) {
		this.cost = cost;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public void setUpc(String upc) {
		this.upc = upc;
	}

	public void setScrapable(Boolean scrapable) {
		isScrapable = scrapable;
	}

	public void setAsinTitle(String asinTitle) {
		this.asinTitle = asinTitle;
	}

	public void setProductImage(String productImage) { this.productImage = productImage ;}

	public void setUri(String uri) { this.uri = uri; }
}
