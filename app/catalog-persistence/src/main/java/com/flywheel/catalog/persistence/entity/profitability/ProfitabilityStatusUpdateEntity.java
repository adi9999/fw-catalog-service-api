package com.flywheel.catalog.persistence.entity.profitability;

import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.*;

/**
 * @author nauzeb.akhtar
 */

@Entity
@Table(name = "T_PROFITABILITY_EMAIL_RECIPIENTS")
@NamedQueries({@NamedQuery(query = "Select psue from ProfitabilityStatusUpdateEntity psue " +
                "Where psue.businessUnit.id =:businessUnitId",name=ProfitabilityStatusUpdateEntity.GET_PROFITABILITY_EMAIL_BY_BU )})
public class ProfitabilityStatusUpdateEntity extends AbstractEntity {

    public static final String  GET_PROFITABILITY_EMAIL_BY_BU = "GET_PROFITABILITY_EMAIL_BY_BU";

    private BusinessUnitEntity businessUnit;

    private String netPpmWeekly;

    private String contributionProfitWeekly;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "T_PROFITABILITY_EMAIL_RECIPIENTS_T_BUSINESS_UNIT_ID_fk"))
    public BusinessUnitEntity getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnitEntity businessUnit) {
        this.businessUnit = businessUnit;
    }

    @Column(name = "NET_PPM_WEEKLY")
    public String getNetPpmWeekly() {
        return netPpmWeekly;
    }

    public void setNetPpmWeekly(String netPpmWeekly) {
        this.netPpmWeekly = netPpmWeekly;
    }

    @Column(name = "CONTRIBUTION_PROFIT_WEEKLY")
    public String getContributionProfitWeekly() {
        return contributionProfitWeekly;
    }

    public void setContributionProfitWeekly(String contributionProfitWeekly) {
        this.contributionProfitWeekly = contributionProfitWeekly;
    }
}
