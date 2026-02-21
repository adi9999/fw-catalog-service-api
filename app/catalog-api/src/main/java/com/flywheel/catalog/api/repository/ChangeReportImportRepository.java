/**
 * 
 */
package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.changereport.ChangeReportSummaryModel;
import com.flywheel.commons.repository.AbstractRepository;

/**
 * @author fmushtaq
 *
 */
public interface ChangeReportImportRepository extends AbstractRepository<ChangeReportSummaryModel> {
	
	/**
	 * create bulk asin status jobs
	 * 
	 * @param batchNumber
	 * @param createdBy
	 */
	void createBulkStatusUpdateJobs(Long batchNumber, Long createdBy, Long batchSize);

}
