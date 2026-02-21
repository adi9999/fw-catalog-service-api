package com.flywheel.catalog.api.model.brandgrouping;

import com.flywheel.commons.model.AbstractModel;

import javax.validation.constraints.NotNull;

public class BrandGroupDetailModel extends AbstractModel {
    private Boolean active = Boolean.TRUE;
    private SovBrandCountryModel sovBrandCountry;
    private SearchQueryBrandGroupModel searchQueryBrandGroup;

    public BrandGroupDetailModel() {
        super();
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    @NotNull(message = "SovBrandCountry id is required")
    public SovBrandCountryModel getSovBrandCountry() {
        return sovBrandCountry;
    }

    public void setSovBrandCountry(SovBrandCountryModel sovBrandCountry) {
        this.sovBrandCountry = sovBrandCountry;
    }

    @NotNull(message = "Brand Group id is required")
    public SearchQueryBrandGroupModel getSearchQueryBrandGroup() {
        return searchQueryBrandGroup;
    }

    public void setSearchQueryBrandGroup(SearchQueryBrandGroupModel searchQueryBrandGroup) {
        this.searchQueryBrandGroup = searchQueryBrandGroup;
    }
}
