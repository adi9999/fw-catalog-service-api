package com.flywheel.catalog.persistence.entity.client;

import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.Type;
import org.hibernate.annotations.Where;

import com.flywheel.catalog.persistence.entity.region.CountryEntity;
import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author mhameed
 *
 */
@Entity
@Table(name = "T_CLIENT_COUNTRY")
@NamedQueries({
		@NamedQuery(query = "SELECT cc.country FROM ClientCountryEntity cc WHERE cc.client.id = :clientId AND cc.deleted = false", name = ClientCountryEntity.GET_COUNTRIES_BY_CLIENT),
		@NamedQuery(query =
				"SELECT DISTINCT client FROM ClientCountryEntity cc INNER JOIN cc.client client INNER JOIN cc.country country " +
						"WHERE country.id IN (:countryIds) AND cc.deleted = false AND client.active = true AND " +
						"client.deleted = false", name = ClientCountryEntity.GET_CLIENTS_BY_COUNTRY),
		@NamedQuery(query =
		"SELECT DISTINCT client FROM ClientCountryEntity cc INNER JOIN cc.client client INNER JOIN cc.country country " +
				"WHERE cc.deleted = false AND client.active = true AND " +
				"client.deleted = false", name = ClientCountryEntity.GET_CLIENTS),
		@NamedQuery(query = "SELECT cc FROM ClientCountryEntity cc WHERE cc.country.id = :countryId AND cc.client.id = :clientId", name = ClientCountryEntity.GET_BY_CLIENT_COUNTRY),
		@NamedQuery(query = "DELETE FROM ClientCountryEntity cc WHERE cc.client.id = :clientId", name = ClientCountryEntity.DELETE_BY_CLIENT),
		@NamedQuery(query = "DELETE FROM ClientCountryEntity cc WHERE cc.client.id = :clientId AND cc.country.id = :countryId", name = ClientCountryEntity.DELETE_BY_CLIENT_COUNTRY),
		@NamedQuery(query = "SELECT cc FROM ClientCountryEntity cc WHERE cc.client.id = :name AND cc.deleted = false", name = ClientCountryEntity.GET_BY_CLIENT),
		@NamedQuery(query = "SELECT cc FROM ClientCountryEntity cc WHERE cc.country.name LIKE :name AND cc.deleted = false", name = ClientCountryEntity.GET_BY_COUNTRY) })
public class ClientCountryEntity extends AbstractEntity {

	public static final String GET_COUNTRIES_BY_CLIENT = "GET_COUNTRIES_BY_CLIENT";

	public static final String GET_CLIENTS_BY_COUNTRY = "GET_CLIENTS_BY_COUNTRY";

	public static final String GET_BY_CLIENT_COUNTRY = "GET_BY_CLIENT_COUNTRY";

	public static final String DELETE_BY_CLIENT = "DELETE_BY_CLIENT";

	public static final String DELETE_BY_CLIENT_COUNTRY = "DELETE_BY_CLIENT_COUNTRY";

	public static final String GET_BY_CLIENT = "GET_BY_CLIENT";

	public static final String GET_BY_COUNTRY = "GET_BY_COUNTRY";
	
	public static final String GET_CLIENTS = "GET_CLIENTS";

	private ClientEntity client;

	private CountryEntity country;

	private Set<BusinessUnitEntity> businessUnits;

	private Boolean deleted = Boolean.FALSE;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "CLIENT_ID", nullable = true, foreignKey = @ForeignKey(name = "FK_CLIENT_COUNTRY_TO_CLIENT"))
	public ClientEntity getClient() {
		return client;
	}

	public void setClient(ClientEntity client) {
		this.client = client;
	}

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "COUNTRY_ID", nullable = true, foreignKey = @ForeignKey(name = "FK_CLIENT_COUNTRY_TO_COUNTRY"))
	public CountryEntity getCountry() {
		return country;
	}

	public void setCountry(CountryEntity country) {
		this.country = country;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_DELETED", nullable = false, length = 1)
	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	@OneToMany(mappedBy = "clientCountry")
	@Where(clause = "IS_DELETED = 'N'")
	public Set<BusinessUnitEntity> getBusinessUnits() {
		return businessUnits;
	}

	public void setBusinessUnits(Set<BusinessUnitEntity> businessUnits) {
		this.businessUnits = businessUnits;
	}

}
