package com.flywheel.catalog.resource.model.masterdata;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.flywheel.catalog.resource.model.segmentation.masterdata.MasterDataSegmentationResourceModel;

/**
 * @author fmushtaq
 *
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MasterDataRequestResourceModel {

	private List<Long> asinIds;

	private Long businessUnitId;

	public List<Long> getAsinIds() {
		return asinIds;
	}

	public void setAsinIds(List<Long> asinIds) {
		this.asinIds = asinIds;
	}

	public Long getBusinessUnitId() {
		return businessUnitId;
	}

	public void setBusinessUnitId(Long businessUnitId) {
		this.businessUnitId = businessUnitId;
	}

}
