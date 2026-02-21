package com.flywheel.catalog.api.model.profitability;

import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.commons.model.AbstractModel;


/**
 *
 * @author z.tariq
 *
 */

public class ProfitabilityBusinessUnitValueModel extends AbstractModel {

    private BusinessUnitModel businessUnit;

    private Double netPpmBasePercentage;

    private Double netPpmFreightPercentage;

    private Double netPpmDAPercentage;

    private Double netPpmEstimateShipping;

    private Double contributionProfitBasePercentage;

    private Double contributionProfitFreightPercentage;

    private Double contributionProfitDAPercentage;

    private Double contributionProfitEstimateShipping;

    public ProfitabilityBusinessUnitValueModel() {
    }

    public ProfitabilityBusinessUnitValueModel(BusinessUnitModel businessUnit, Double netPpmBasePercentage, Double netPpmFreightPercentage,
                                               Double netPpmDAPercentage, Double netPpmEstimateShipping,
                                               Double contributionProfitBasePercentage, Double contributionProfitFreightPercentage,
                                               Double contributionProfitDAPercentage, Double contributionProfitEstimateShipping) {
        this.businessUnit = businessUnit;
        this.netPpmBasePercentage = netPpmBasePercentage;
        this.netPpmFreightPercentage = netPpmFreightPercentage;
        this.netPpmDAPercentage = netPpmDAPercentage;
        this.netPpmEstimateShipping = netPpmEstimateShipping;
        this.contributionProfitBasePercentage = contributionProfitBasePercentage;
        this.contributionProfitFreightPercentage = contributionProfitFreightPercentage;
        this.contributionProfitDAPercentage = contributionProfitDAPercentage;
        this.contributionProfitEstimateShipping = contributionProfitEstimateShipping;
    }

    public BusinessUnitModel getBusinessUnit() { return businessUnit; }

    public void setBusinessUnit(BusinessUnitModel businessUnit) { this.businessUnit = businessUnit; }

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
