package com.flywheel.catalog.persistence.entity.segmentation.asin;

import javax.persistence.*;

import org.hibernate.annotations.Type;

import com.flywheel.catalog.persistence.entity.asin.AsinEntity;
import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author akhawar
 */

@Entity
@Table(name = "T_ASIN_SEGMENTATION_DETAIL")
@NamedQueries({
		@NamedQuery(query = "SELECT asde FROM AsinSegmentationDetailEntity asde " + "INNER JOIN asde.asin ae "
				+ "INNER JOIN asde.asinSegmentationValue asv " + "INNER JOIN asv.asinSegmentationType ast "
				+ "INNER JOIN ast.businessUnit bu " + "WHERE asde.active = true " + "AND asde.deleted = false "
				+ "AND ae.active = true " + "AND ae.deleted = false " + "AND asv.active = true " + "AND asv.deleted = false "
				+ "AND ast.active = true " + "AND ast.deleted = false " + "AND bu.id = :businessUnitId "
				+ "AND asde.asin.id IN :asinIds", name = AsinSegmentationDetailEntity.GET_ASIN_SEGMENTATION),

		@NamedQuery(query = "SELECT asde FROM AsinSegmentationDetailEntity asde " + "INNER JOIN asde.asin ae "
				+ "INNER JOIN asde.asinSegmentationValue asv " + "INNER JOIN asv.asinSegmentationType ast "
				+ "INNER JOIN ast.businessUnit bu " + "WHERE asde.deleted = false " + "AND ae.active = true "
				+ "AND ae.deleted = false " + "AND asv.active = true " + "AND asv.deleted = false "
				+ "AND ast.active = true " + "AND ast.deleted = false " + "AND bu.id = :businessUnitId "
				+ "AND asde.asin.id IN :asinIds", name = AsinSegmentationDetailEntity.GET_ALL_ASIN_ACTIVE_AND_INACTIVE_SEGMENTATION),

		@NamedQuery(query = "SELECT asde.asin FROM AsinSegmentationDetailEntity asde " + "INNER JOIN asde.asin ae "
				+ "INNER JOIN asde.asinSegmentationValue asv " + "INNER JOIN asv.asinSegmentationType ast "
				+ "INNER JOIN ast.businessUnit bu "
				+ "WHERE asde.active = true AND asde.deleted = false AND ae.active = true AND ae.deleted = false "
				+ "AND asv.active = true AND asv.deleted = false AND ast.active = true AND ast.deleted = false "
				+ "AND bu.id = :businessUnitId", name = AsinSegmentationDetailEntity.GET_ASIN_SEGMENTATION_DETAIL_BY_BU),

		@NamedQuery(query = "SELECT asde FROM AsinSegmentationDetailEntity asde " + "INNER JOIN asde.asin ae "
				+ "INNER JOIN asde.asinSegmentationValue asv "
				+ "WHERE asde.active = false AND asde.deleted = false AND ae.id = :asinId "
				+ "AND asv.id = :segmentationValueId", name = AsinSegmentationDetailEntity.GET_INACTIVE_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE),


		@NamedQuery(query = "SELECT asde FROM AsinSegmentationDetailEntity asde " + "INNER JOIN asde.asin ae "
				+ "INNER JOIN asde.asinSegmentationValue asv " + "WHERE ae.id = :asinId "
				+ "AND asv.id = :segmentationValueId", name = AsinSegmentationDetailEntity.GET_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE),

		@NamedQuery(query = "SELECT asde FROM AsinSegmentationDetailEntity asde "
				+ "INNER JOIN asde.asinSegmentationValue asv " + "WHERE asde.active = true AND asde.deleted = false "
				+ "AND asv.id IN :segmentationValueIds", name = AsinSegmentationDetailEntity.GET_ACTIVE_ASIN_SEGMENTATION_DETAIL_BY_VALUE),

		@NamedQuery(query = "SELECT asde FROM AsinSegmentationDetailEntity asde "
				+ "INNER JOIN FETCH asde.asin ae "
				+ "INNER JOIN FETCH asde.asinSegmentationValue asv "
				+ "INNER JOIN FETCH asv.asinSegmentationType ast "
				+ "INNER JOIN FETCH ast.businessUnit bu "
				+ "WHERE asde.active = true " + "AND asde.deleted = false "
				+ "AND ae.active = true " + "AND ae.deleted = false "
				+ "AND ae.id IN (:asinIds) AND ast.id IN (:typeIds) "
				+ "AND CONCAT(ast.id, ', ', ae.id) IN (:typeAsinCompositeKey)", name = AsinSegmentationDetailEntity.GET_ASIN_SEGMENTATION_BY_ASIN_TYPE)})
@NamedStoredProcedureQueries({
		@NamedStoredProcedureQuery(name = AsinSegmentationDetailEntity.SP_GET_ASIN_SEGMENTATION, procedureName = "SP_GET_ASIN_SEGMENTATION", parameters = {
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "BUSINESS_UNIT_ID"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEG_TYPE_IDS"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEG_VALUE_IDS"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "OBSOLETE_ASIN_TYPE_ID"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ASIN"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "CLIENT_ACCOUNT_IDS"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEGMENT_STATUS"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "PLATFORM"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ORDERING_ATTRIBUTE"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "ORDER_ASC"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "LIMIT_FACTOR"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "OFFSET_FACTOR"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "SHOULD_PAGINATE"),
				@StoredProcedureParameter(mode = ParameterMode.OUT, type = Long.class, name = "TOTAL_COUNT") }),

		@NamedStoredProcedureQuery(name = AsinSegmentationDetailEntity.SP_GET_ASIN_UNSEGMENTED_TYPES, procedureName = "SP_GET_ASIN_UNSEGMENTED_TYPES", parameters = {
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "BUSINESS_UNIT_ID")}),

		@NamedStoredProcedureQuery(name = AsinSegmentationDetailEntity.SP_GET_PO_GOLDEN_DATA, procedureName = "SP_GET_PO_GOLDEN_DATA", parameters = {
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "BUSINESS_UNIT_ID"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEG_TYPE_IDS"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEG_VALUE_IDS"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "OBSOLETE_ASIN_TYPE_ID"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ASIN"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "CLIENT_ACCOUNT_IDS"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEGMENT_STATUS"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "PLATFORM"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ORDERING_ATTRIBUTE"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "ORDER_ASC"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "LIMIT_FACTOR"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "OFFSET_FACTOR"),
				@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "SHOULD_PAGINATE"),
				@StoredProcedureParameter(mode = ParameterMode.OUT, type = Long.class, name = "TOTAL_COUNT")}),

				@NamedStoredProcedureQuery(name = AsinSegmentationDetailEntity.SP_GET_MASTER_DATA, procedureName = "SP_GET_PRODUCT_DETAILS", parameters = {
						@StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "BUSINESS_UNIT_ID"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEG_TYPE_IDS"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEG_VALUE_IDS"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "OBSOLETE_ASIN_TYPE_ID"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ASIN"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "CLIENT_ACCOUNT_IDS"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "SEGMENT_STATUS"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "PLATFORM"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "PROFITABILITY"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ORDERING_ATTRIBUTE"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "ORDER_ASC"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "LIMIT_FACTOR"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "OFFSET_FACTOR"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "SHOULD_PAGINATE"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "IS_UNASSIGNED"),
						@StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "IS_ENROLLED"),
						@StoredProcedureParameter(mode = ParameterMode.OUT, type = Long.class, name = "TOTAL_COUNT")}),

		@NamedStoredProcedureQuery(name = AsinSegmentationDetailEntity.SP_GET_UNSEGMENTED_ASIN_STATUS_PER_TYPE, procedureName = "SP_GET_UNSEGMENTED_ASIN_STATUS_PER_TYPE", parameters = {
				@StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "AGG_BU_IDS") })
})

public class AsinSegmentationDetailEntity extends AbstractEntity {

	public static final String SP_GET_ASIN_SEGMENTATION = "SP_GET_ASIN_SEGMENTATION";

	public static final String SP_GET_ASIN_UNSEGMENTED_TYPES = "SP_GET_ASIN_UNSEGMENTED_TYPES";

	public static final String SP_GET_UNSEGMENTED_ASIN_STATUS_PER_TYPE = "SP_GET_UNSEGMENTED_ASIN_STATUS_PER_TYPE";

	public static final String GET_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE = "GET_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE";

	public static final String SP_GET_PO_GOLDEN_DATA = "SP_GET_PO_GOLDEN_DATA";

		public static final String SP_GET_MASTER_DATA = "SP_GET_MASTER_DATA";

	public static final String GET_ASIN_SEGMENTATION = "GET_ASIN_SEGMENTATION";

	public static final String GET_ALL_ASIN_ACTIVE_AND_INACTIVE_SEGMENTATION = "GET_ALL_ASIN_ACTIVE_AND_INACTIVE_SEGMENTATION";

	public static final String GET_ASIN_SEGMENTATION_DETAIL_BY_BU = "GET_ASIN_SEGMENTATION_DETAIL_BY_BU";

	public static final String GET_INACTIVE_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE = "GET_INACTIVE_ASIN_SEGMENTATION_DETAIL_ID_BY_ASIN_AND_VALUE";

	public static final String GET_ACTIVE_ASIN_SEGMENTATION_DETAIL_BY_VALUE = "GET_ACTIVE_ASIN_SEGMENTATION_DETAIL_BY_VALUE";

	public static final String GET_ASIN_SEGMENTATION_BY_ASIN_TYPE = "GET_ASIN_SEGMENTATION_BY_ASIN_TYPE";

	private AsinEntity asin;

	private AsinSegmentationValueEntity asinSegmentationValue;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ASIN_SEGMENTATION_VALUE_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ASIN_SEGMENTATION_DETAIL_TO_ASIN_SEGMENTATION_VALUE"))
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
	@JoinColumn(name = "ASIN_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_ASIN_SEGMENTATION_DETAIL_TO_ASIN"))
	public AsinEntity getAsin() {
		return asin;
	}

	public void setAsin(AsinEntity asin) {
		this.asin = asin;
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
