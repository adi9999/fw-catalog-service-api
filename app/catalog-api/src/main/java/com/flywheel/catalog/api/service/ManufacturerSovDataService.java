package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.sov.ManufacturerSovModel;
import com.flywheel.commons.filter.ManufacturerSovReportFilter;

/**
 * @author aasghar
 */

public interface ManufacturerSovDataService {
	
	/**
	 * Provides a Map consisting of ManufacturerSovModels for Manufacturer SOV
	 * based on provided filter attributes
	 * 
	 **/
	public abstract ManufacturerSovModel getManufacturerSovDataByFilter(ManufacturerSovReportFilter manufacturerSovReportFilter);
	
	/**
	 * Provides URL of CSV file containing Manufacturer SOV Report data based on provided
	 * filter attributes
	 * 
	 **/
	public abstract String getManufacturerSovDataFileUrl(ManufacturerSovReportFilter manufacturerSovReportFilter);

}
