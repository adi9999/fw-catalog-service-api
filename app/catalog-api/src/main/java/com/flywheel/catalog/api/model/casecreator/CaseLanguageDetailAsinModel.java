package com.flywheel.catalog.api.model.casecreator;

import com.flywheel.commons.model.AbstractModel;

/**
 * @author z.shahid
 *
 */
public class CaseLanguageDetailAsinModel extends AbstractModel {

    private Long asinId;

    private CaseLanguageDetailModel caseLanguageDetail;

    private String status;

    private String trackingNumber;

    public Long getAsinId() {
        return asinId;
    }

    public void setAsinId(Long asinId) {
        this.asinId = asinId;
    }

    public CaseLanguageDetailModel getCaseLanguageDetail() {
        return caseLanguageDetail;
    }

    public void setCaseLanguageDetail(CaseLanguageDetailModel caseLanguageDetail) {
        this.caseLanguageDetail = caseLanguageDetail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

}
