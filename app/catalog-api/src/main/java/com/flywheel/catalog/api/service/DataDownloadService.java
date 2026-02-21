/**
 * 
 */
package com.flywheel.catalog.api.service;

import java.util.List;

import com.flywheel.catalog.api.model.datadownload.DataDownloadColumnModel;
import com.flywheel.catalog.api.model.datadownload.DataDownloadPreviewModel;
import com.flywheel.commons.datatype.DataDownloadType;
import com.flywheel.commons.filter.DataDownloadFilter;

/**
 * @author mhameed
 *
 */
public interface DataDownloadService {

	/**
	 * Retrieves available columns based on provided data type
	 * 
	 * @param type
	 * @return
	 */
	List<DataDownloadColumnModel> getAllColumns(DataDownloadType type);

	/**
	 * Retrieves PDP/SOV/Q&A/R&R data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<DataDownloadPreviewModel> retrieveData(DataDownloadFilter filter);

	/**
	 * Exports PDP/SOV/Q&A/R&R data to a CSV file based on provided filter
	 * attributes
	 * 
	 * @param filter
	 * @return
	 */
	String exportData(DataDownloadFilter filter);
}
