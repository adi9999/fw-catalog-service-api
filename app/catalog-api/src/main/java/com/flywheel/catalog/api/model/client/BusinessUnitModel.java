package com.flywheel.catalog.api.model.client;

import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Size.List;

/**
 * @author mhameed
 *
 */
public class BusinessUnitModel extends AbstractModel {

	private String name;

	private ClientCountryModel clientCountry;

	private java.util.List<BusinessUnitConfigModel> config;

	private DistributorViewLookupModel defaultDistributorView;

	private Boolean deleted = Boolean.FALSE;

	private Boolean marketing = Boolean.FALSE;

	private Boolean catalog = Boolean.FALSE;

	@NotNull(message = "Business unit name is required")
	@List({ @Size(min = 1, message = "Business unit name is required"),
			@Size(max = 100, message = "Business unit name should not be more than 100 characters long") })
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@NotNull(message = "Client country is required")
	public ClientCountryModel getClientCountry() {
		return clientCountry;
	}

	public void setClientCountry(ClientCountryModel clientCountry) {
		this.clientCountry = clientCountry;
	}

	public java.util.List<BusinessUnitConfigModel> getConfig() {
		return config;
	}

	public void setConfig(java.util.List<BusinessUnitConfigModel> config2) {
		this.config = config2;
	}

	public DistributorViewLookupModel getDefaultDistributorView() {
		return defaultDistributorView;
	}

	public void setDefaultDistributorView(DistributorViewLookupModel defaultDistributorView) {
		this.defaultDistributorView = defaultDistributorView;
	}

	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	public Boolean getMarketing() {
		return marketing;
	}

	public void setMarketing(Boolean marketing) {
		this.marketing = marketing;
	}

	public Boolean getCatalog() {
		return catalog;
	}

	public void setCatalog(Boolean catalog) {
		this.catalog = catalog;
	}
}
