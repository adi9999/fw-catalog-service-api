package com.flywheel.catalog.persistence.entity.client;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import org.hibernate.annotations.Type;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author mhameed
 *
 */
@Entity
@Table(name = "T_BUSINESS_UNIT")
@NamedQueries({
		@NamedQuery(query = "SELECT bu FROM BusinessUnitEntity bu WHERE bu.clientCountry.id = :clientCountryId AND deleted = false", name = BusinessUnitEntity.GET_BU_BY_CLIENT_COUNTRY),
		@NamedQuery(query = "SELECT bu FROM BusinessUnitEntity bu WHERE bu.clientCountry.country.id = :countryId AND deleted = false", name = BusinessUnitEntity.GET_BU_BY_COUNTRY),
		@NamedQuery(query = "SELECT bu FROM BusinessUnitEntity bu WHERE bu.name = :name AND deleted = false", name = BusinessUnitEntity.GET_BU_BY_NAME),
		@NamedQuery(query = "SELECT bu FROM BusinessUnitEntity bu WHERE deleted = false", name = BusinessUnitEntity.GET_BU),
		@NamedQuery(query = "SELECT DISTINCT bu FROM BusinessUnitEntity bu INNER JOIN bu.clientCountry clientCountry "
				+ "INNER JOIN clientCountry.client client INNER JOIN clientCountry.country country WHERE "
				+ "client.id IN (:clientIds) AND country.id IN (:countryIds) AND bu.deleted = false "
				+ "AND clientCountry.deleted = false", name = BusinessUnitEntity.GET_BUS_BY_CLIENT_COUNTRIES),
		@NamedQuery(query = "SELECT country.timeZone FROM BusinessUnitEntity bu INNER JOIN bu.clientCountry clientCountry "
				+ "INNER JOIN clientCountry.country country WHERE bu.id = :businessUnitId", name = BusinessUnitEntity.GET_TIMEZONE_BY_BU) })
public class BusinessUnitEntity extends AbstractEntity {

	public static final String GET_BUS_BY_CLIENT_COUNTRIES = "GET_BUS_BY_CLIENT_COUNTRIES";

	public static final String GET_BU_BY_CLIENT_COUNTRY = "GET_BU_BY_CLIENT_COUNTRY";

	public static final String GET_BU_BY_COUNTRY = "GET_BU_BY_COUNTRY";

	public static final String GET_BU_BY_NAME = "GET_BU_BY_NAME";

	public static final String GET_BU = "GET_BU";

	public static final String GET_TIMEZONE_BY_BU = "GET_TIMEZONE_BY_BU";

	private String name;

	private ClientCountryEntity clientCountry;

	private List<BusinessUnitConfigEntity> config;

	private DistributorViewLookupEntity defaultDistributorView;

	private Boolean deleted = Boolean.FALSE;

	private Boolean marketing = Boolean.TRUE;

	private Boolean catalog = Boolean.TRUE;

	@Column(name = "NAME", nullable = false, length = 100)
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@NotFound(action = NotFoundAction.IGNORE)
	@JoinColumn(name = "CLIENT_COUNTRY_ID", nullable = true, foreignKey = @ForeignKey(name = "FK_BUSINESS_UNIT_TO_CLIENT_COUNTRY"))
	public ClientCountryEntity getClientCountry() {
		return clientCountry;
	}

	public void setClientCountry(ClientCountryEntity clientCountry) {
		this.clientCountry = clientCountry;
	}

	@OneToMany(mappedBy = "businessUnit", fetch = FetchType.LAZY)
	public List<BusinessUnitConfigEntity> getConfig() {
		return config;
	}

	public void setConfig(List<BusinessUnitConfigEntity> config) {
		this.config = config;
	}

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "DEFAULT_DISTRIBUTOR_VIEW_ID", foreignKey = @ForeignKey(name = "FK_BUSINESS_UNIT_TO_DISTRIBUTOR_VIEW"))
	public DistributorViewLookupEntity getDefaultDistributorView() {
		return defaultDistributorView;
	}

	public void setDefaultDistributorView(DistributorViewLookupEntity defaultDistributorView) {
		this.defaultDistributorView = defaultDistributorView;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_DELETED", nullable = false, length = 1)
	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_MARKETING", nullable = false, length = 1)
	public Boolean getMarketing() {
		return marketing;
	}

	public void setMarketing(Boolean marketing) {
		this.marketing = marketing;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_CATALOG", nullable = false, length = 1)
	public Boolean getCatalog() {
		return catalog;
	}

	public void setCatalog(Boolean catalog) {
		this.catalog = catalog;
	}
}
