package com.flywheel.catalog.api.model.client;

import com.flywheel.catalog.api.model.region.CountryModel;
import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import java.util.Set;

/**
 * @author mhameed
 *
 */
public class ClientCountryModel extends AbstractModel {

	private ClientModel client;

	private CountryModel country;

	private Boolean deleted = Boolean.FALSE;

	private Set<BusinessUnitModel> businessUnits;

	@NotNull(message = "Client is required")
	public ClientModel getClient() {
		return client;
	}

	public void setClient(ClientModel client) {
		this.client = client;
	}

	@NotNull(message = "Country is required")
	public CountryModel getCountry() {
		return country;
	}

	public void setCountry(CountryModel country) {
		this.country = country;
	}

	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public Set<BusinessUnitModel> getBusinessUnits() {
		return businessUnits;
	}

	public void setBusinessUnits(Set<BusinessUnitModel> businessUnits) {
		this.businessUnits = businessUnits;
	}

}
