package com.flywheel.catalog.persistence.entity.brandgrouping;

import com.flywheel.commons.entity.AbstractEntity;
import org.hibernate.annotations.Type;

import javax.persistence.*;

/**
 * @author mabdullahaziz
 */

@Entity
@Table(name = "T_BRAND_GROUP_DETAIL")
@NamedQueries({@NamedQuery(query = "DELETE FROM BrandGroupDetailEntity bgde WHERE bgde.searchQueryBrandGroup.id = (:id)", name = BrandGroupDetailEntity.DELETE_ALL_BRAND_GROUP_DETAIL_ROWS_BY_GROUP_ID),
        @NamedQuery(query = "Select b FROM BrandGroupDetailEntity b where b.searchQueryBrandGroup.businessUnit.id =: buId and b.sovBrandCountry.id =: brandId", name = BrandGroupDetailEntity.BRAND_ALREADY_GROUPED),
        @NamedQuery(query = "DELETE FROM BrandGroupDetailEntity bgde WHERE bgde.id IN (:ids)", name = BrandGroupDetailEntity.DELETE_BRANDS_BY_IDS),
        @NamedQuery(query = "Select bgde FROM BrandGroupDetailEntity bgde where bgde.searchQueryBrandGroup.id = (:id)", name = BrandGroupDetailEntity.BRANDS_BY_GROUP_ID)})
public class BrandGroupDetailEntity extends AbstractEntity {
    private Boolean active = Boolean.TRUE;
    private SovBrandCountryEntity sovBrandCountry;
    private SearchQueryBrandGroupEntity searchQueryBrandGroup;

    public static final String DELETE_ALL_BRAND_GROUP_DETAIL_ROWS_BY_GROUP_ID = "DELETE_ALL_BRAND_GROUP_DETAIL_ROWS_BY_GROUP_ID";
    public static final String BRAND_ALREADY_GROUPED ="BRAND_ALREADY_GROUPED";
    public static final String BRANDS_BY_GROUP_ID ="BRANDS_BY_GROUP_ID";
    public static final String DELETE_BRANDS_BY_IDS ="DELETE_BRANDS_BY_IDS";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "DIM_SOV_BRAND_COUNTRY_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_T_BRAND_GROUP_SEGMENTATION_DETAIL_DIM_WALMART_BRAND"))
    public SovBrandCountryEntity getSovBrandCountry() {
        return sovBrandCountry;
    }

    public void setSovBrandCountry(SovBrandCountryEntity sovBrandCountry) {
        this.sovBrandCountry = sovBrandCountry;
    }

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "SEARCH_QUERY_BRAND_GROUP_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_T_BRAND_GROUP_SEGMENTATION_DETAIL_SEARCH_QUERY_BRAND_GROUP"))
    public SearchQueryBrandGroupEntity getSearchQueryBrandGroup() {
        return searchQueryBrandGroup;
    }

    public void setSearchQueryBrandGroup(SearchQueryBrandGroupEntity searchQueryBrandGroup) {
        this.searchQueryBrandGroup = searchQueryBrandGroup;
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
