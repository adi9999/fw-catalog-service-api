package com.flywheel.catalog.resource.model.profitability;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author nauzeb.akhtar
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfitabilityStatusUpdateResourceModel {

    private Long businessUnitId;

    private String netPpmWeekly;

    private String contributionProfitWeekly;

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public String getNetPpmWeekly() {
        return netPpmWeekly;
    }

    public void setNetPpmWeekly(String netPpmWeekly) {
        this.netPpmWeekly = netPpmWeekly;
    }

    public String getContributionProfitWeekly() {
        return contributionProfitWeekly;
    }

    public void setContributionProfitWeekly(String contributionProfitWeekly) {
        this.contributionProfitWeekly = contributionProfitWeekly;
    }
}
