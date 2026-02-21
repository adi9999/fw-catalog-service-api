package com.flywheel.catalog.api.model.filter;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.commons.datatype.ExternalFilterSection;
import com.flywheel.commons.datatype.ExternalFilterType;
import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 
 * @author nauzeb.akhtar
 *
 */
public class ExternalUserFilterModel extends AbstractModel {

	private String filterLabel;

	private String filterName;

	private ExternalFilterSection filterSection;

	private ExternalFilterType filterType;

	private Boolean showToExternalUser = Boolean.TRUE;

	private BusinessUnitModel businessUnit;

	public ExternalUserFilterModel() {
	}

	public static ExternalUserFilterModel build(String filterLabel, String filterName,
			ExternalFilterSection filterSection, ExternalFilterType filterType) {

		ExternalUserFilterModel model = new ExternalUserFilterModel();
		model.setFilterLabel(filterLabel);
		model.setFilterName(filterName);
		model.setFilterSection(filterSection);
		model.setFilterType(filterType);
		return model;
	}

	@NotNull(message = "Filter label is required")
	@Size.List({ @Size(min = 1, message = "Filter label is required"),
			@Size(max = 200, message = "Filter label should not be more than 200 characters long") })
	public String getFilterLabel() {
		return filterLabel;
	}

	public void setFilterLabel(String filterLabel) {
		this.filterLabel = filterLabel;
	}

	@NotNull(message = "Filter name is required")
	@Size.List({ @Size(min = 1, message = "Filter name is required"),
			@Size(max = 100, message = "Filter name should not be more than 200 characters long") })
	public String getFilterName() {
		return filterName;
	}

	public void setFilterName(String filterName) {
		this.filterName = filterName;
	}

	@NotNull(message = "Filter section is required")
	public ExternalFilterSection getFilterSection() {
		return filterSection;
	}

	public void setFilterSection(ExternalFilterSection filterSection) {
		this.filterSection = filterSection;
	}

	@NotNull(message = "Filter type is required")
	public ExternalFilterType getFilterType() {
		return filterType;
	}

	public void setFilterType(ExternalFilterType filterType) {
		this.filterType = filterType;
	}

	@NotNull(message = "Show to external user is required")
	public Boolean getShowToExternalUser() {
		return showToExternalUser;
	}

	public Boolean isShowToExternalUser() {
		return showToExternalUser;
	}

	public void setShowToExternalUser(Boolean showToExternalUser) {
		this.showToExternalUser = showToExternalUser;
	}

	@NotNull(message = "Business unit is required")
	public BusinessUnitModel getBusinessUnit() {
		return businessUnit;
	}

	public void setBusinessUnit(BusinessUnitModel businessUnit) {
		this.businessUnit = businessUnit;
	}

	@Override
	public int hashCode() {

		final int prime = 31;
		int result = 1;
		result = prime * result + ((filterLabel == null) ? 0 : filterLabel.hashCode());
		result = prime * result + ((filterSection == null) ? 0 : filterSection.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {

		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		ExternalUserFilterModel other = (ExternalUserFilterModel) obj;
		if (filterLabel == null) {
			if (other.filterLabel != null)
				return false;
		} else if (!filterLabel.equals(other.filterLabel)) {
			return false;
		}
		if (filterSection != other.filterSection) {
			return false;
		}
		return true;
	}

}
