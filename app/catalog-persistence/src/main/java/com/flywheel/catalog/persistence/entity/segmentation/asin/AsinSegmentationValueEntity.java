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

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author akhawar
 */

@Entity
@Table(name = "T_ASIN_SEGMENTATION_VALUE")
@NamedQueries({

		@NamedQuery(query = "SELECT asve FROM AsinSegmentationValueEntity asve "
				+ "INNER JOIN asve.asinSegmentationType aste "
				+ "INNER JOIN aste.businessUnit bu WHERE bu.id = :businessUnitId "
				+ "AND asve.active = true AND asve.deleted = false "
				+ "AND aste.active = true AND aste.deleted = false", name = AsinSegmentationValueEntity.GET_ASV_BY_BU),

		@NamedQuery(query = "SELECT asve FROM AsinSegmentationValueEntity asve "
				+ "INNER JOIN asve.asinSegmentationType aste " + "WHERE asve.segmentationValue = :segmentationValue "
				+ "AND aste.id = :segmentationTypeId AND asve.deleted = false AND asve.active = true "
				+ "AND aste.deleted = false AND aste.active = true", name = AsinSegmentationValueEntity.GET_ASV_BY_TYPE_ID_AND_SEGMENTATION_VALUE),

		@NamedQuery(query =
				"SELECT asve FROM AsinSegmentationValueEntity asve " +
						"WHERE asve.id IN (:valueIds) AND asve.active = true AND asve.deleted = false",
				name = AsinSegmentationValueEntity.GET_ALL_VALUES_BY_ASIN_IDS),

		@NamedQuery(query =
				"SELECT asve FROM AsinSegmentationValueEntity asve INNER JOIN asve.asinSegmentationType ast " +
						"WHERE ast.id = :asinSegmentationTypeId AND asve.active = true AND asve.deleted = false",
				name = AsinSegmentationValueEntity.GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_ID),

		@NamedQuery(query =
				"SELECT asve FROM AsinSegmentationValueEntity asve INNER JOIN FETCH asve.asinSegmentationType ast " +
						"WHERE ast.id in (:asinSegmentationTypeIds) AND asve.active = true AND asve.deleted = false",
				name = AsinSegmentationValueEntity.GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_IDS),
		@NamedQuery(query =
				"SELECT asve FROM AsinSegmentationValueEntity asve " +
						"INNER JOIN asve.asinSegmentationType aste " +
						"INNER JOIN aste.businessUnit bu " +
						"WHERE bu.id IN (:businessUnitIds) and aste.segmentationName IN (:segmentationNames) AND asve.active = true AND asve.deleted = false",
				name = AsinSegmentationValueEntity.GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_BUSINESS_UNIT),
		@NamedQuery(query = "SELECT asve FROM AsinSegmentationValueEntity asve " +
						"INNER JOIN asve.asinSegmentationType aste " +
						"INNER JOIN aste.businessUnit bu " +
						"WHERE bu.id IN (:businessUnitIds) AND asve.active = true AND asve.deleted = false", name = AsinSegmentationValueEntity.GET_ALL_ASIN_SEGMENTATION_VALUES_BY_BUSINESS_UNIT)})

public class AsinSegmentationValueEntity extends AbstractEntity {

	public static final String GET_ALL_VALUES_BY_ASIN_IDS = "GET_ALL_VALUES_BY_ASIN_IDS";

	public static final String GET_ASV_BY_BU = "GET_ASV_BY_BU";

	public static final String GET_ASV_BY_TYPE_ID_AND_SEGMENTATION_VALUE = "GET_ASV_BY_TYPE_ID_AND_SEGMENTATION_VALUE";

	public static final String GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_ID = "GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_ID";

	public static final String GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_IDS = "GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_IDS";

	public static final String GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_BUSINESS_UNIT = "GET_ALL_ASIN_SEGMENTATION_VALUES_BY_TYPE_BUSINESS_UNIT";
    public static final String GET_ALL_ASIN_SEGMENTATION_VALUES_BY_BUSINESS_UNIT = "GET_ALL_ASIN_SEGMENTATION_VALUES_BY_BUSINESS_UNIT";


    private AsinSegmentationTypeEntity asinSegmentationType;

	private String segmentationValue;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	@Column(name = "SEGMENTATION_VALUE", nullable = false, length = 150)
	public String getSegmentationValue() {
		return segmentationValue;
	}

	public void setSegmentationValue(String segmentationValue) {
		this.segmentationValue = segmentationValue;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ASIN_SEGMENTATION_TYPE_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ASIN_SEGMENTATION_VALUE_TO_ASIN_SEGMENTATION_TYPE"))
	public AsinSegmentationTypeEntity getAsinSegmentationType() {
		return asinSegmentationType;
	}

	public void setAsinSegmentationType(AsinSegmentationTypeEntity asinSegmentationType) {
		this.asinSegmentationType = asinSegmentationType;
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

}
