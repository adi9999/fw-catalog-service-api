package com.flywheel.catalog.persistence.entity.segmentation.competitiveasin;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.NamedStoredProcedureQuery;
import javax.persistence.ParameterMode;
import javax.persistence.StoredProcedureParameter;
import javax.persistence.Table;

import org.hibernate.annotations.Type;

import com.flywheel.catalog.persistence.entity.competitiveasin.CompetitiveAsinEntity;
import com.flywheel.catalog.persistence.entity.segmentation.asin.AsinSegmentationValueEntity;
import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author z.shahid
 *
 */

@Entity
@Table(name = "T_COMPETITIVE_ASIN_SEGMENTATION_DETAIL")
@NamedQueries({ @NamedQuery(query = "SELECT casde FROM CompetitiveAsinSegmentationDetailEntity casde "
		+ "INNER JOIN casde.competitiveAsin ae " + "INNER JOIN casde.asinSegmentationValue asv "
		+ "INNER JOIN asv.asinSegmentationType ast " + "INNER JOIN ast.businessUnit bu " + "WHERE casde.active = true "
		+ "AND casde.deleted = false " + "AND ae.active = true " + "AND ae.deleted = false " + "AND asv.active = true "
		+ "AND asv.deleted = false " + "AND ast.active = true " + "AND ast.deleted = false "
		+ "AND bu.id = :businessUnitId "
		+ "AND casde.competitiveAsin.id IN :asinIds", name = CompetitiveAsinSegmentationDetailEntity.GET_COMPETITIVE_ASIN_SEGMENTATION),

		@NamedQuery(query = "SELECT casde FROM CompetitiveAsinSegmentationDetailEntity casde "
				+ "INNER JOIN casde.competitiveAsin ae " + "INNER JOIN casde.asinSegmentationValue asv "
				+ "INNER JOIN asv.asinSegmentationType ast " + "INNER JOIN ast.businessUnit bu "
				+ "WHERE casde.deleted = false " + "AND ae.active = true " + "AND ae.deleted = false "
				+ "AND asv.active = true " + "AND asv.deleted = false " + "AND ast.active = true "
				+ "AND ast.deleted = false " + "AND bu.id = :businessUnitId "
				+ "AND casde.competitiveAsin.id IN :asinIds", name = CompetitiveAsinSegmentationDetailEntity.GET_ALL_COMPETITIVE_ASIN_ACTIVE_AND_INACTIVE_SEGMENTATION),

		@NamedQuery(query = "SELECT casde.competitiveAsin FROM CompetitiveAsinSegmentationDetailEntity casde "
				+ "INNER JOIN casde.competitiveAsin ae " + "INNER JOIN casde.asinSegmentationValue asv "
				+ "INNER JOIN asv.asinSegmentationType ast " + "INNER JOIN ast.businessUnit bu "
				+ "WHERE casde.active = true AND casde.deleted = false AND ae.active = true AND ae.deleted = false "
				+ "AND asv.active = true AND asv.deleted = false AND ast.active = true AND ast.deleted = false "
				+ "AND bu.id = :businessUnitId", name = CompetitiveAsinSegmentationDetailEntity.GET_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_BY_BU),

		@NamedQuery(query = "SELECT casde FROM CompetitiveAsinSegmentationDetailEntity casde "
				+ "INNER JOIN casde.competitiveAsin cae " + "INNER JOIN casde.asinSegmentationValue asv "
				+ "WHERE casde.active = false AND casde.deleted = false AND cae.id = :asinId "
				+ "AND asv.id = :segmentationValueId", name = CompetitiveAsinSegmentationDetailEntity.GET_INACTIVE_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE),

		@NamedQuery(query =
				"SELECT casde FROM CompetitiveAsinSegmentationDetailEntity casde "
						+ "INNER JOIN casde.asinSegmentationValue asv "
						+ "WHERE casde.active = true AND casde.deleted = false "
						+ "AND asv.id IN :segmentationValueIds", name = CompetitiveAsinSegmentationDetailEntity.GET_ACTIVE_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_BY_VALUE)})

@NamedStoredProcedureQuery(name = CompetitiveAsinSegmentationDetailEntity.SP_GET_COMPETITIVE_ASIN_SEGMENTATION, procedureName = "SP_GET_COMPETITIVE_ASIN_SEGMENTATION", parameters = {
		@StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "BUSINESS_UNIT_ID"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEG_TYPE_IDS"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEG_VALUE_IDS"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ASIN"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEGMENT_STATUS"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "PLATFORM"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ORDERING_ATTRIBUTE"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "ORDER_ASC"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "LIMIT_FACTOR"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "OFFSET_FACTOR"),
		@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "SHOULD_PAGINATE"),
		@StoredProcedureParameter(mode = ParameterMode.OUT, type = Long.class, name = "TOTAL_COUNT") })
public class CompetitiveAsinSegmentationDetailEntity extends AbstractEntity {

	public static final String SP_GET_COMPETITIVE_ASIN_SEGMENTATION = "SP_GET_COMPETITIVE_ASIN_SEGMENTATION";

	public static final String GET_INACTIVE_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE = "GET_INACTIVE_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE";

	public static final String GET_COMPETITIVE_ASIN_SEGMENTATION = "GET_COMPETITIVE_ASIN_SEGMENTATION";

	public static final String GET_ALL_COMPETITIVE_ASIN_ACTIVE_AND_INACTIVE_SEGMENTATION = "GET_ALL_COMPETITIVE_ASIN_ACTIVE_AND_INACTIVE_SEGMENTATION";

	public static final String GET_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_BY_BU = "GET_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_BY_BU";

	public static final String GET_ACTIVE_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_BY_VALUE = "GET_ACTIVE_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_BY_VALUE";

	private CompetitiveAsinEntity competitiveAsin;

	private AsinSegmentationValueEntity asinSegmentationValue;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ASIN_SEGMENTATION_VALUE_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_TO_ASIN_SEGMENTATION_VALUE"))
	public AsinSegmentationValueEntity getAsinSegmentationValue() {
		return asinSegmentationValue;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_DELETED", nullable = false, length = 1)
	public Boolean getDeleted() {
		return deleted;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_ACTIVE", nullable = false, length = 1)
	public Boolean getActive() {
		return active;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "COMPETITIVE_ASIN_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_TO_COMPETITIVE_ASIN"))
	public CompetitiveAsinEntity getCompetitiveAsin() {
		return competitiveAsin;
	}

	public void setCompetitiveAsin(CompetitiveAsinEntity competitiveAsin) {
		this.competitiveAsin = competitiveAsin;
	}

	public void setAsinSegmentationValue(AsinSegmentationValueEntity asinSegmentationValue) {
		this.asinSegmentationValue = asinSegmentationValue;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

}
