package com.flywheel.catalog.api.model.reportdatahealth;

/**
 * @author akhawar
 */
public class ReportDataHealthGroupingModel {

    private String clientAccountName;
    private String dataSource;
    private String distributorView;
    private String metric;
    private String issueIdentified;
    private String businessUnitName;

    public ReportDataHealthGroupingModel() { }

    public ReportDataHealthGroupingModel(ReportDataHealthModel model) {
        this.clientAccountName = model.getClientAccountName();
        this.businessUnitName = model.getBusinessUnitName();
        this.dataSource = model.getDataSource();
        this.distributorView = model.getDistributorView();
        this.metric = model.getMetric();
        this.issueIdentified = model.getIssueIdentified();
    }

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

	@Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((clientAccountName == null) ? 0 : clientAccountName.hashCode());
        result = prime * result + ((businessUnitName == null) ? 0 : businessUnitName.hashCode());
        result = prime * result + ((dataSource == null) ? 0 : dataSource.hashCode());
        result = prime * result + ((distributorView == null) ? 0 : distributorView.hashCode());
        result = prime * result + ((metric == null) ? 0 : metric.hashCode());
        result = prime * result + ((issueIdentified == null) ? 0 : issueIdentified.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (!ReportDataHealthGroupingModel.class.isAssignableFrom(obj.getClass())) {
            return false;
        }

        final ReportDataHealthGroupingModel other = (ReportDataHealthGroupingModel) obj;

        return clientAccountName != null && clientAccountName.equals(other.clientAccountName) && 
        		businessUnitName != null && businessUnitName.equals(other.businessUnitName) &&
        		dataSource != null && dataSource.equals(other.dataSource) &&
                distributorView != null && distributorView.equals(other.distributorView) && metric != null && metric.equals(other.metric) &&
                issueIdentified != null && issueIdentified.equals(other.issueIdentified);
    }

}
