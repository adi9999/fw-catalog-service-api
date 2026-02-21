package com.flywheel.catalog.persistence.entity.segmentation.asin;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import org.hibernate.annotations.Type;

import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author akhawar
 */

@Entity
@Table(name = "T_ASIN_SEGMENTATION_TYPE")
@NamedQueries({
		@NamedQuery(query = "SELECT ase FROM AsinSegmentationTypeEntity ase " + "INNER JOIN ase.businessUnit bu "
				+ "WHERE bu.id = :businessUnitId "
				+ "AND ase.deleted = false", name = AsinSegmentationTypeEntity.GET_ASIN_SEGMENTATION_BY_BUSINESS_UNIT),

		@NamedQuery(query = "SELECT aste FROM AsinSegmentationTypeEntity aste " + "INNER JOIN aste.businessUnit bu "
				+ "WHERE bu.id = :businessUnitId AND " + "aste.segmentationLabel = :segmentationLabel "
				+ "AND aste.deleted = false", name = AsinSegmentationTypeEntity.GET_ASIN_SEGMENTATION_TYPE_BY_BUSINESS_UNIT_AND_LABEL),

		@NamedQuery(query = "SELECT aste FROM AsinSegmentationTypeEntity aste " + "INNER JOIN aste.businessUnit bu "
				+ "WHERE bu.id in (:businessUnitIds) AND " + "aste.segmentationName in (:segmentationNames) "
				+ "AND aste.deleted = false", name = AsinSegmentationTypeEntity.GET_ASIN_SEGMENTATION_TYPE_BY_BUSINESS_UNITS_AND_SEGMENTATION_LABELS)
})

public class AsinSegmentationTypeEntity extends AbstractEntity {

	public static final String GET_ASIN_SEGMENTATION_BY_BUSINESS_UNIT = "GET_ASIN_SEGMENTATION_BY_BUSINESS_UNIT";
	public static final String GET_ASIN_SEGMENTATION_TYPE_BY_BUSINESS_UNIT_AND_LABEL = "GET_ASIN_SEGMENTATION_TYPE_BY_BUSINESS_UNIT_AND_LABEL";

	public static final String GET_ASIN_SEGMENTATION_TYPE_BY_BUSINESS_UNITS_AND_SEGMENTATION_LABELS = "GET_ASIN_SEGMENTATION_TYPE_BY_BUSINESS_UNITS_AND_SEGMENTATION_LABELS";

	private BusinessUnitEntity businessUnit;

	private String segmentationLabel;

	private String segmentationName;

	private Boolean showFilter = Boolean.TRUE;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	private Boolean deleteable = Boolean.TRUE;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ASIN_SEGMENTATION_TYPE_TO_BUSINESS_UNIT"))
	public BusinessUnitEntity getBusinessUnit() {
		return businessUnit;
	}

	public void setBusinessUnit(BusinessUnitEntity businessUnit) {
		this.businessUnit = businessUnit;
	}

	@Column(name = "SEGMENTATION_LABEL", nullable = false, length = 150)
	public String getSegmentationLabel() {
		return segmentationLabel;
	}

	public void setSegmentationLabel(String segmentationLabel) {
		this.segmentationLabel = segmentationLabel;
	}

	@Column(name = "SEGMENTATION_NAME", nullable = false, length = 150)
	public String getSegmentationName() {
		return segmentationName;
	}

	public void setSegmentationName(String segmentationName) {
		this.segmentationName = segmentationName;
	}

	@Type(type = "yes_no")
	@Column(name = "SHOW_FILTER", nullable = false, length = 1)
	public Boolean getShowFilter() {
		return showFilter;
	}

	public void setShowFilter(Boolean showFilter) {
		this.showFilter = showFilter;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_ACTIVE", nullable = false, length = 1)
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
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
	@Column(name = "IS_DELETEABLE", nullable = false, length = 1)
	public Boolean getDeleteable() {
		return deleteable;
	}

	public void setDeleteable(Boolean deleteable) {
		this.deleteable = deleteable;
	}

}
