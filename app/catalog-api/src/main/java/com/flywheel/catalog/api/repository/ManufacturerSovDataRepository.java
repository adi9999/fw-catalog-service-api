package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.sov.ManufacturerSovDataModel;
import com.flywheel.commons.filter.ManufacturerSovReportFilter;

public interface ManufacturerSovDataRepository {
	
    public abstract List<ManufacturerSovDataModel> getManufacturerSovDataModels(ManufacturerSovReportFilter filter);

}
