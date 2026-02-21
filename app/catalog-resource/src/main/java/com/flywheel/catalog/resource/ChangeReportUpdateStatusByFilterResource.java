package com.flywheel.catalog.resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusByFilterModel;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.resource.mapper.ChangeReportUpdateStatusByFilterResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportUpdateStatusByFilterResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(ChangeReportUpdateStatusByFilterResource.RESOURCE_PATH)
public class ChangeReportUpdateStatusByFilterResource {

	public static final String RESOURCE_PATH = ChangeReportUpdateStatusResource.RESOURCE_PATH + "/all";

	@Autowired
	private ChangeReportService changeReportService;

	@Autowired
	private ChangeReportUpdateStatusByFilterResourceMapper crMapper;

	@RequestMapping(method = RequestMethod.PUT)
	public ResponseEntity<?> updateStatusByFilter(
			@RequestBody ChangeReportUpdateStatusByFilterResourceModel crUpdateStatusRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		Boolean isUpdated = Boolean.TRUE;
		userDetails.validateBusinessUnit(crUpdateStatusRM.getFilter().getBusinessUnitId());
		ChangeReportUpdateStatusByFilterModel model = crMapper.toModel(crUpdateStatusRM);

		isUpdated = changeReportService.updateStatusByFilter(model);

		return new ResponseEntity<>(isUpdated, HttpStatus.OK);

	}

}
