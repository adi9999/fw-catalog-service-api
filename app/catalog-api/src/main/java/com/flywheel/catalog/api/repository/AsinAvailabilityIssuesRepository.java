package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author z.shahid
 *
 */
public interface AsinAvailabilityIssuesRepository {

	PaginationList<AsinAvailabilityPriceModel> getAsinAvaiabilityIssues(ChangeReportFilter filter);

}
