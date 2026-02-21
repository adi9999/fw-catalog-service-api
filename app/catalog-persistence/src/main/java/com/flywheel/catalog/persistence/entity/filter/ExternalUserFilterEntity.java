package com.flywheel.catalog.persistence.entity.filter;

import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.commons.datatype.ExternalFilterSection;
import com.flywheel.commons.datatype.ExternalFilterType;
import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.*;

/**
 * 
 * @author nauzeb.akhtar
 *
 */

@Entity
@Table(name = "T_EXTERNAL_USER_FILTER")
@NamedQueries({
		@NamedQuery(query = "SELECT euf FROM ExternalUserFilterEntity euf INNER JOIN euf.businessUnit bu WHERE bu.id = :businessUnitId", name = ExternalUserFilterEntity.GET_FILTERS_BY_BUSINESS_UNIT),
		@NamedQuery(query = "SELECT euf FROM ExternalUserFilterEntity euf INNER JOIN euf.businessUnit bu WHERE bu.id = :businessUnitId AND euf.filterLabel = :filterLabel AND euf.filterSection = :filterSection AND euf.filterType = :filterType", name = ExternalUserFilterEntity.GET_FILTER_BY_BU_LABEL_NAME_SECTION) })
public class ExternalUserFilterEntity extends AbstractEntity {

	public static final String GET_FILTERS_BY_BUSINESS_UNIT = "GET_FILTERS_BY_BUSINESS_UNIT";

	public static final String GET_FILTER_BY_BU_LABEL_NAME_SECTION = "GET_FILTER_BY_BU_LABEL_NAME_SECTION";

	private String filterLabel;

	private String filterName;

	private ExternalFilterSection filterSection;

	private ExternalFilterType filterType;

	private BusinessUnitEntity businessUnit;

	@Column(name = "LABEL", nullable = false, length = 200)
	public String getFilterLabel() {
		return filterLabel;
	}

	public void setFilterLabel(String filterLabel) {
		this.filterLabel = filterLabel;
	}

	@Column(name = "NAME", nullable = false, length = 100)
	public String getFilterName() {
		return filterName;
	}

	public void setFilterName(String filterName) {
		this.filterName = filterName;
	}

	@Enumerated(EnumType.STRING)
	@Column(name = "SECTION", nullable = false, length = 50)
	public ExternalFilterSection getFilterSection() {
		return filterSection;
	}

	public void setFilterSection(ExternalFilterSection filterSection) {
		this.filterSection = filterSection;
	}

	@Enumerated(EnumType.STRING)
	@Column(name = "TYPE", nullable = false, length = 50)
	public ExternalFilterType getFilterType() {
		return filterType;
	}

	public void setFilterType(ExternalFilterType filterType) {
		this.filterType = filterType;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_EXTERNAL_USER_FILTER_TO_BUSINESS_UNIT"))
	public BusinessUnitEntity getBusinessUnit() {
		return businessUnit;
	}

	public void setBusinessUnit(BusinessUnitEntity businessUnit) {
		this.businessUnit = businessUnit;
	}
}
