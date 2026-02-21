package com.flywheel.catalog.resource.model.reportdatahealth;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author akhawar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportDataHealthGroupingResourceModel {

    private String clientAccountName;
    private String dataSource;
    private String distributorView;
    private String metric;
    private String issueIdentified;
    private String businessUnitName;

    public String getClientAccountName() {
        return clientAccountName;
    }

    public void setClientAccountName(String clientAccountName) {
        this.clientAccountName = clientAccountName;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public String getDistributorView() {
        return distributorView;
    }

    public void setDistributorView(String distributorView) {
        this.distributorView = distributorView;
    }

    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }

    public String getIssueIdentified() {
        return issueIdentified;
    }

    public void setIssueIdentified(String issueIdentified) {
        this.issueIdentified = issueIdentified;
    }

	public String getBusinessUnitName() {
		return businessUnitName;
	}

	public void setBusinessUnitName(String businessUnitName) {
		this.businessUnitName = businessUnitName;
	}
}
