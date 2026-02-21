package com.flywheel.catalog.persistence.entity;

import com.flywheel.catalog.persistence.entity.asin.AsinEntity;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeEntity;
import com.flywheel.catalog.persistence.entity.segmentation.asin.AsinSegmentationDetailEntity;
import com.flywheel.commons.entity.AbstractEntity;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.sql.Timestamp;

/**
 * @author nauzeb.akhtar
 */

@Entity
@Table(name = "T_AUTOMATED_CASES")
@NamedQueries({@NamedQuery(query = "SELECT ace FROM AutomatedCaseEntity ace " +
        " WHERE ace.asin.id= :asinId AND ace.caseType.id=:caseTypeId AND ace.deleted=false", name = AutomatedCaseEntity.GET_AUTOMATED_CASE),

        @NamedQuery(query = "SELECT ace FROM AutomatedCaseEntity ace " +
                " WHERE ace.asin.id= :asinId AND lower(ace.caseType.type) like :caseType AND ace.deleted=false", name = AutomatedCaseEntity.GET_AUTOMATED_CASES_BY_ASIN_CASE_TYPE),

        @NamedQuery(query = "SELECT new com.flywheel.catalog.api.model.casecreator.AutomatedCaseDataModel(ace.id, ace.caseType.id, ace.caseType.type, ace.asin.id, ace.asin.asin, clde.language) " +
                "FROM AutomatedCaseEntity AS ace " +
                "INNER JOIN CaseLanguageDetailEntity AS clde ON ace.caseType.id = clde.caseType.id " +
                "WHERE clde.businessUnitId = :businessUnitId", name = AutomatedCaseEntity.GET_AUTOMATED_CASE_INFO_BY_BU)}

)
@NamedStoredProcedureQueries({
        @NamedStoredProcedureQuery(name = AutomatedCaseEntity.SP_GET_AUTOMATED_CASES, procedureName = "SP_GET_AUTOMATED_CASES", parameters = {
                @StoredProcedureParameter(mode = ParameterMode.IN, type = Long.class, name = "BUSINESS_UNIT_ID"),
                @StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ASIN_ID"),
                @StoredProcedureParameter(mode = ParameterMode.IN, type = String.class, name = "ORDERING_ATTRIBUTE"),
                @StoredProcedureParameter(mode = ParameterMode.IN, type = Boolean.class, name = "ORDER_ASC"),
                @StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "LIMIT_FACTOR"),
                @StoredProcedureParameter(mode = ParameterMode.IN, type = Integer.class, name = "OFFSET_FACTOR"),
                @StoredProcedureParameter(mode = ParameterMode.OUT, type = Long.class, name = "TOTAL_COUNT") })
})
public class AutomatedCaseEntity extends AbstractEntity {

    public static final String GET_AUTOMATED_CASE ="GET_AUTOMATED_CASE";

    public static final String GET_AUTOMATED_CASE_INFO_BY_BU ="GET_AUTOMATED_CASE_INFO_BY_BU";

    public static final String SP_GET_AUTOMATED_CASES ="SP_GET_AUTOMATED_CASES";

    public static final String GET_AUTOMATED_CASES_BY_ASIN_CASE_TYPE ="GET_AUTOMATED_CASES_BY_ASIN_CASE_TYPE";

    private AsinEntity asin;

    private CaseTypeEntity caseType;

    private Integer cadence;

    private String attachment;

    private Boolean active = Boolean.TRUE;

    private Boolean deleted = Boolean.FALSE;

    private Boolean generateAttachment = Boolean.FALSE;

    private Integer submittedCaseCount;

    private Timestamp lastSubmittedTime;

    private Integer resolvedCaseCount;

    private Timestamp lastResolvedTime;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ASIN_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_AUTOMATED_CASES_TO_ASIN"))
    public AsinEntity getAsin() {
        return asin;
    }

    public void setAsin(AsinEntity asin) {
        this.asin = asin;
    }

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CASE_TYPE_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_AUTOMATED_CASES_TO_CASE_TYPE"))
    public CaseTypeEntity getCaseType() {
        return caseType;
    }

    public void setCaseType(CaseTypeEntity caseType) {
        this.caseType = caseType;
    }

    @Column(name = "CADENCE")
    public Integer getCadence() {
        return cadence;
    }

    public void setCadence(Integer cadence) {
        this.cadence = cadence;
    }

    @Column(name = "IS_ACTIVE")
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

    @Column(name = "SUBMITTED_CASE_COUNT")
    public Integer getSubmittedCaseCount() {
        return submittedCaseCount;
    }

    public void setSubmittedCaseCount(Integer submittedCaseCount) {
        this.submittedCaseCount = submittedCaseCount;
    }

    @Column(name = "LAST_SUBMITTED_TIME")
    public Timestamp getLastSubmittedTime() {
        return lastSubmittedTime;
    }

    public void setLastSubmittedTime(Timestamp lastSubmittedTime) {
        this.lastSubmittedTime = lastSubmittedTime;
    }

    @Column(name = "RESOLVE_CASE_COUNT")
    public Integer getResolvedCaseCount() {
        return resolvedCaseCount;
    }

    public void setResolvedCaseCount(Integer resolvedCaseCount) {
        this.resolvedCaseCount = resolvedCaseCount;
    }

    @Column(name = "LAST_RESOLVED_TIME")
    public Timestamp getLastResolvedTime() {
        return lastResolvedTime;
    }

    public void setLastResolvedTime(Timestamp lastResolvedTime) {
        this.lastResolvedTime = lastResolvedTime;
    }

    @Column(name = "ATTACHMENT")
    public String getAttachment() {
        return attachment;
    }

    public void setAttachment(String attachment) {
        this.attachment = attachment;
    }

    @Type(type = "yes_no")
    @Column(name = "GENERATE_ATTACHMENT", nullable = false, length = 1)
    public Boolean getGenerateAttachment() {
        return generateAttachment;
    }

    public void setGenerateAttachment(Boolean generateAttachment) {
        this.generateAttachment = generateAttachment;
    }
}
