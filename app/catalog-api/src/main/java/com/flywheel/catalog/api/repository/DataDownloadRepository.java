/**
 * 
 */
package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.datadownload.DataDownloadPreviewModel;
import com.flywheel.commons.filter.DataDownloadFilter;

/**
 * @author mhameed
 *
 */
public interface DataDownloadRepository {

	/**
	 * Retrieves PDP/SOV/Q&A/R&R data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<DataDownloadPreviewModel> retrieveData(DataDownloadFilter filter);
}
