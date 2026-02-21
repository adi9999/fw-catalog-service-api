package com.flywheel.catalog.api.model.profitability;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.commons.model.AbstractModel;

/**
 * @author nauzeb.akhtar
 */

public class ProfitabilityStatusUpdateModel extends AbstractModel {

    private BusinessUnitModel businessUnit;

    private String netPpmWeekly;

    private String contributionProfitWeekly;

    public BusinessUnitModel getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnitModel businessUnit) {
        this.businessUnit = businessUnit;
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
