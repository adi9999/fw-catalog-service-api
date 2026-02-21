package com.flywheel.catalog.resource.model.profitability;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 *
 * @author z.tariq
 *
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfitabilityBusinessUnitValueResourceModel {

    private Long businessUnitId;

    private Double netPpmBasePercentage;

    private Double netPpmFreightPercentage;

    private Double netPpmDAPercentage;

    private Double netPpmEstimateShipping;

    private Double contributionProfitBasePercentage;

    private Double contributionProfitFreightPercentage;

    private Double contributionProfitDAPercentage;

    private Double contributionProfitEstimateShipping;

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public Double getNetPpmBasePercentage() {
        return netPpmBasePercentage;
    }

    public void setNetPpmBasePercentage(Double netPpmBasePercentage) {
        this.netPpmBasePercentage = netPpmBasePercentage;
    }

    public Double getNetPpmFreightPercentage() {
        return netPpmFreightPercentage;
    }

    public void setNetPpmFreightPercentage(Double netPpmFreightPercentage) {
        this.netPpmFreightPercentage = netPpmFreightPercentage;
    }

    public Double getNetPpmDAPercentage() {
        return netPpmDAPercentage;
    }

    public void setNetPpmDAPercentage(Double netPpmDAPercentage) {
        this.netPpmDAPercentage = netPpmDAPercentage;
    }

    public Double getNetPpmEstimateShipping() {
        return netPpmEstimateShipping;
    }

    public void setNetPpmEstimateShipping(Double netPpmEstimateShipping) {
        this.netPpmEstimateShipping = netPpmEstimateShipping;
    }

    public Double getContributionProfitBasePercentage() {
        return contributionProfitBasePercentage;
    }

    public void setContributionProfitBasePercentage(Double contributionProfitBasePercentage) {
        this.contributionProfitBasePercentage = contributionProfitBasePercentage;
    }

    public Double getContributionProfitFreightPercentage() {
        return contributionProfitFreightPercentage;
    }

    public void setContributionProfitFreightPercentage(Double contributionProfitFreightPercentage) {
        this.contributionProfitFreightPercentage = contributionProfitFreightPercentage;
    }

    public Double getContributionProfitDAPercentage() {
        return contributionProfitDAPercentage;
    }

    public void setContributionProfitDAPercentage(Double contributionProfitDAPercentage) {
        this.contributionProfitDAPercentage = contributionProfitDAPercentage;
    }

    public Double getContributionProfitEstimateShipping() {
        return contributionProfitEstimateShipping;
    }

    public void setContributionProfitEstimateShipping(Double contributionProfitEstimateShipping) {
        this.contributionProfitEstimateShipping = contributionProfitEstimateShipping;
    }
}
