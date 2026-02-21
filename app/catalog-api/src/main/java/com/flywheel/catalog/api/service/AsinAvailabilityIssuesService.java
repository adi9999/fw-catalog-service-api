package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author z.shahid
 *
 */
public interface AsinAvailabilityIssuesService {

	PaginationList<AsinAvailabilityPriceModel> getAsinAvailabilityIssues(ChangeReportFilter changeReportFilter);
	
	String exportAsinAvailabilityIssues(ChangeReportFilter changeReportFilter);
}
