/**
 * 
 */
package com.flywheel.catalog.api.service;

import java.io.InputStream;
import java.util.List;

import com.flywheel.catalog.api.model.changereport.ChangeReportSummaryModel;
import com.flywheel.commons.exception.business.ChangeReportImportFailedException;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.service.AbstractService;

/**
 * @author fmushtaq
 *
 */
public interface ChangeReportImportService extends AbstractService<ChangeReportSummaryModel> {

	/**
	 * Imports bulk asin action status
	 * 
	 * @param asin
	 * @param filter
	 * @param inputStream
	 * @param minBid
	 * @param maxBid
	 * @param createdById
	 * @return
	 * @throws BulkKeywordAddImportFailedException
	 */
	String importStatus(List<String> asin, ChangeReportFilter filter, InputStream inputStream, Long createdById)
			throws ChangeReportImportFailedException;

}
