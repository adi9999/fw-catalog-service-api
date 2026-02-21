package com.flywheel.catalog.resource;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.model.rbstickettracker.RBSTicketTrackerModel;
import com.flywheel.catalog.api.service.RBSTicketTrackerService;
import com.flywheel.catalog.resource.mapper.RBSTicketTrackerResourceMapper;
import com.flywheel.catalog.resource.model.rbstickettracker.RBSTicketTrackerListResourceModel;
import com.flywheel.catalog.resource.model.rbstickettracker.RBSTicketTrackerRequestModel;
import com.flywheel.catalog.resource.model.rbstickettracker.RBSTicketTrackerResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

@RestController
@RequestMapping(RBSTicketTrackerResource.RESOURCE_PATH)
public class RBSTicketTrackerResource {

	public static final String RESOURCE_PATH = "/ticket/tracker";

	@Autowired
	private RBSTicketTrackerService service;

	@Autowired
	private RBSTicketTrackerResourceMapper mapper;

	/**
	 * Creates an entry in T_RBS_TICKET_TRACKER table
	 * 
	 * @param rbsTicketTrackerRM
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> create(@RequestBody RBSTicketTrackerResourceModel rbsTicketTrackerRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		RBSTicketTrackerModel model = mapper.toModel(rbsTicketTrackerRM);
		model = service.create(model);

		RBSTicketTrackerResourceModel resourceModel = mapper.toResourceModel(model);

		return new ResponseEntity<RBSTicketTrackerResourceModel>(resourceModel, HttpStatus.CREATED);

	}

	/**
	 * Updates record in T_RBS_TICKET_TRACKER table
	 * 
	 * @param rbsTicketTrackerRM
	 * @return
	 */
	@RequestMapping(method = RequestMethod.PUT)
	public ResponseEntity<?> update(@RequestBody RBSTicketTrackerResourceModel rbsTicketTrackerRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		RBSTicketTrackerModel model = mapper.toModel(rbsTicketTrackerRM);
		model = service.updateModel(model);

		RBSTicketTrackerResourceModel resourceModel = mapper.toResourceModel(model);

		return new ResponseEntity<RBSTicketTrackerResourceModel>(resourceModel, HttpStatus.OK);

	}

	/**
	 * Retrieves all records in T_RBS_TICKET_TRACKER table associated with provided
	 * asin id
	 */
	@RequestMapping(value = "/get", method = RequestMethod.POST)
	public ResponseEntity<?> getAllByAsinId(@RequestBody RBSTicketTrackerRequestModel rbsTicketTrackerRequestModel,
											@RequestHeader("Authorization") String token) {

		List<RBSTicketTrackerModel> models = service.getAllRBSTicketNumbersByAsinId(
				rbsTicketTrackerRequestModel.getAsinId(), rbsTicketTrackerRequestModel.getStartDate(),
				rbsTicketTrackerRequestModel.getEndDate(), token);

		List<RBSTicketTrackerResourceModel> resourceModels = mapper.toResourceModels(models);

		RBSTicketTrackerListResourceModel listResourceModels = RBSTicketTrackerListResourceModel.build(resourceModels);
		return new ResponseEntity<RBSTicketTrackerListResourceModel>(listResourceModels, HttpStatus.OK);

	}
}
