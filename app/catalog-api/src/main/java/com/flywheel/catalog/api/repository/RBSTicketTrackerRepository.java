package com.flywheel.catalog.api.repository;

import java.util.Date;
import java.util.List;

import com.flywheel.catalog.api.model.rbstickettracker.RBSTicketTrackerModel;
import com.flywheel.commons.repository.AbstractRepository;

public interface RBSTicketTrackerRepository extends AbstractRepository<RBSTicketTrackerModel> {

	/**
	 * retrieves all RBS ticket numbers associated with asin id
	 * 
	 * @param asinId
	 * @return
	 */
	List<RBSTicketTrackerModel> getAllRBSTicketNumbersByAsinId(Long asinId, Date startDate, Date endDate);
}
