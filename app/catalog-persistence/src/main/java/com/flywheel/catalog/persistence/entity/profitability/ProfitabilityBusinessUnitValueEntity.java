package com.flywheel.catalog.persistence.entity.profitability;

import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.commons.entity.AbstractEntity;

import javax.persistence.*;

/**
 * @author z.tariq
 */

@Entity
@Table(name = "T_PROFITABILITY_BUSINESS_UNIT_VALUE")
@NamedQueries({@NamedQuery(query = "Select pbuve from ProfitabilityBusinessUnitValueEntity pbuve " +
        "Where pbuve.businessUnit.id =:businessUnitId",name=ProfitabilityBusinessUnitValueEntity.GET_PROFITABILITY_BUSINESS_UNIT_VALUES_BY_BU )})
public class ProfitabilityBusinessUnitValueEntity extends AbstractEntity {

    public static final String  GET_PROFITABILITY_BUSINESS_UNIT_VALUES_BY_BU = "GET_PROFITABILITY_BUSINESS_UNIT_VALUES_BY_BU";

    private BusinessUnitEntity businessUnit;

    private Double netPpmBasePercentage;

    private Double netPpmFreightPercentage;

    private Double netPpmDAPercentage;

    private Double netPpmEstimateShipping;

    private Double contributionProfitBasePercentage;

    private Double contributionProfitFreightPercentage;

    private Double contributionProfitDAPercentage;

    private Double contributionProfitEstimateShipping;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "T_PROFITABILITY_BUSINESS_UNIT_VALUE_T_BUSINESS_UNIT_ID_FK"))
    public BusinessUnitEntity getBusinessUnit() { return businessUnit; }

    public void setBusinessUnit(BusinessUnitEntity businessUnit) { this.businessUnit = businessUnit; }

    @Column(name = "NET_PPM_BASE_PERCENTAGE")
    public Double getNetPpmBasePercentage() { return netPpmBasePercentage; }

    public void setNetPpmBasePercentage(Double netPpmBasePercentage) { this.netPpmBasePercentage = netPpmBasePercentage; }

    @Column(name = "NET_PPM_FREIGHT_PERCENTAGE")
    public Double getNetPpmFreightPercentage() { return netPpmFreightPercentage; }

    public void setNetPpmFreightPercentage(Double netPpmFreightPercentage) { this.netPpmFreightPercentage = netPpmFreightPercentage; }

    @Column(name = "NET_PPM_DA_PERCENTAGE")
    public Double getNetPpmDAPercentage() { return netPpmDAPercentage; }

    public void setNetPpmDAPercentage(Double netPpmDAPercentage) { this.netPpmDAPercentage = netPpmDAPercentage; }

    @Column(name = "NET_PPM_EST_SHIPPING")
    public Double getNetPpmEstimateShipping() { return netPpmEstimateShipping; }

    public void setNetPpmEstimateShipping(Double netPpmEstimateShipping) { this.netPpmEstimateShipping = netPpmEstimateShipping; }

    @Column(name = "CONTRIBUTION_PROFIT_BASE_PERCENTAGE")
    public Double getContributionProfitBasePercentage() { return contributionProfitBasePercentage; }

    public void setContributionProfitBasePercentage(Double contributionProfitBasePercentage) { this.contributionProfitBasePercentage = contributionProfitBasePercentage; }

    @Column(name = "CONTRIBUTION_PROFIT_FREIGHT_PERCENTAGE")
    public Double getContributionProfitFreightPercentage() { return contributionProfitFreightPercentage; }

    public void setContributionProfitFreightPercentage(Double contributionProfitFreightPercentage) { this.contributionProfitFreightPercentage = contributionProfitFreightPercentage; }

    @Column(name = "CONTRIBUTION_PROFIT_DA_PERCENTAGE")
    public Double getContributionProfitDAPercentage() { return contributionProfitDAPercentage; }

    public void setContributionProfitDAPercentage(Double contributionProfitDAPercentage) { this.contributionProfitDAPercentage = contributionProfitDAPercentage; }

    @Column(name = "CONTRIBUTION_PROFIT_EST_SHIPPING")
    public Double getContributionProfitEstimateShipping() { return contributionProfitEstimateShipping; }

    public void setContributionProfitEstimateShipping(Double contributionProfitEstimateShipping) { this.contributionProfitEstimateShipping = contributionProfitEstimateShipping; }

}
