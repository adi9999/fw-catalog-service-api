package com.flywheel.catalog.resource.model.casecreator;

public class UpdateWflCaseRequest {
    private Long caseLanguageDetailId;

    private String wflTicketId;


    public Long getCaseLanguageDetailId() {
        return caseLanguageDetailId;
    }

    public void setCaseLanguageDetailId(Long caseLanguageDetailId) {
        this.caseLanguageDetailId = caseLanguageDetailId;
    }

    public String getWflTicketId() {
        return wflTicketId;
    }

    public void setWflTicketId(String wflTicketId) {
        this.wflTicketId = wflTicketId;
    }
}
