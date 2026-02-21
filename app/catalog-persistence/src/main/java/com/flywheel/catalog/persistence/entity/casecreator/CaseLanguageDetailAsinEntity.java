package com.flywheel.catalog.persistence.entity.casecreator;

import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.*;

/**
 * @author z.shahid
 *
 */
@Entity
@Table(name = "T_CASE_LANGUAGE_DETAIL_ASIN")
public class CaseLanguageDetailAsinEntity extends AbstractEntity {

	private Long asinId;

	private CaseLanguageDetailEntity caseLanguageDetail;

	private String status;

	private String trackingNumber;

	@Column(name = "ASIN_ID")
	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "T_CASE_LANGUAGE_DETAIL_ID", foreignKey = @ForeignKey(name = "FK_CASE_LANGUAGE_DETAIL_ASIN_TO_CASE_LANGUAGE_DETAIL"))
	public CaseLanguageDetailEntity getCaseLanguageDetail() {
		return caseLanguageDetail;
	}

	public void setCaseLanguageDetail(CaseLanguageDetailEntity caseLanguageDetail) {
		this.caseLanguageDetail = caseLanguageDetail;
	}

	@Column(name = "STATUS")
	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Column(name = "TRACKING_NUMBER")
	public String getTrackingNumber() {
		return trackingNumber;
	}

	public void setTrackingNumber(String trackingNumber) {
		this.trackingNumber = trackingNumber;
	}

}
