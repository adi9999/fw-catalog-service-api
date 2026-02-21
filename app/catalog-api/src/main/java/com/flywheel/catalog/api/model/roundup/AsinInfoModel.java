package com.flywheel.catalog.api.model.roundup;

/**
 * @author akhawar
 */
public class AsinInfoModel {

	private Long asinId;
	private String asin;
	private String asinTitle;
	private String clientAccountName;

	public Long getBusinessUnitId() {
		return businessUnitId;
	}

	public void setBusinessUnitId(Long businessUnitId) {
		this.businessUnitId = businessUnitId;
	}

	public String getBusinessUNit() {
		return businessUNit;
	}

	public void setBusinessUNit(String businessUNit) {
		this.businessUNit = businessUNit;
	}

	private Long businessUnitId;
	private String businessUNit;
	private Boolean isPriorityAsin;

	public AsinInfoModel() {

	}

	public AsinInfoModel(Long asinId, String asin, String asinTitle, String clientAccountName, Boolean isPriorityAsin) {
		this.asinId = asinId;
		this.asin = asin;
		this.asinTitle = asinTitle;
		this.clientAccountName = clientAccountName;
		this.isPriorityAsin = isPriorityAsin;
	}

	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getAsinTitle() {
		return asinTitle;
	}

	public void setAsinTitle(String asinTitle) {
		this.asinTitle = asinTitle;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public Boolean getIsPriorityAsin() {
		return isPriorityAsin;
	}

	public void setIsPriorityAsin(Boolean isPriorityAsin) {
		this.isPriorityAsin = isPriorityAsin;
	}

	@Override
	public boolean equals(Object o) {

		// If the object is compared with itself then return true
		if (o == this) {
			return true;
		}

		if (!(o instanceof AsinInfoModel)) {
			return false;
		}

		AsinInfoModel c = (AsinInfoModel) o;

		return this.asinId.equals(c.asinId);
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((asinId == null) ? 0 : asinId.hashCode());
		return result;
	}

	public static final class AsinInfoModelBuilder {
		private Long asinId;
		private String asin;
		private String asinTitle;
		private String clientAccountName;
		private Long businessUnitId;
		private String businessUNit;
		private Boolean isPriorityAsin;

		public AsinInfoModelBuilder(Long asinId, String asin, String asinTitle, String clientAccountName) {
			this.asinId = asinId;
			this.asin = asin;
			this.asinTitle =asinTitle;
			this.clientAccountName = clientAccountName;
		}

		public AsinInfoModelBuilder setBusinessUnitId(Long businessUnitId) {
			this.businessUnitId = businessUnitId;
			return this;
		}

		public AsinInfoModelBuilder setBusinessUNit(String businessUNit) {
			this.businessUNit = businessUNit;
			return this;
		}


		public AsinInfoModelBuilder setIsPriorityAsin(Boolean isPriorityAsin) {
			this.isPriorityAsin = isPriorityAsin;
			return this;
		}


		public AsinInfoModel build() {
			AsinInfoModel asinInfoModel = new AsinInfoModel();
			asinInfoModel.setAsinId(asinId);
			asinInfoModel.setAsin(asin);
			asinInfoModel.setAsinTitle(asinTitle);
			asinInfoModel.setClientAccountName(clientAccountName);
			asinInfoModel.setIsPriorityAsin(isPriorityAsin);
			asinInfoModel.setBusinessUNit(businessUNit);
			asinInfoModel.setBusinessUnitId(businessUnitId);
			return asinInfoModel;
		}
	}
}
