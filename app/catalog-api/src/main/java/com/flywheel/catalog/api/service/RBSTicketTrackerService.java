package com.flywheel.catalog.api.service;

import java.util.List;

import com.flywheel.catalog.api.model.rbstickettracker.RBSTicketTrackerModel;
import com.flywheel.commons.service.AbstractService;

public interface RBSTicketTrackerService extends AbstractService<RBSTicketTrackerModel> {

	/**
	 * updates RBSTicketTrackerModel
	 * 
	 * @param model
	 * @return
	 */
	RBSTicketTrackerModel updateModel(RBSTicketTrackerModel model);

	/**
	 * retrieves all RBS ticket numbers associated with asin id
	 * 
	 * @param asinId
	 * @return
	 */
	List<RBSTicketTrackerModel> getAllRBSTicketNumbersByAsinId(Long asinId, String startDate, String endDate,
			String token);
}
