package com.flywheel.catalog.resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateDetailsModel;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.resource.mapper.ChangeReportUpdateDetailsResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportUpdateDetailsResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */

@RestController
@RequestMapping(ChangeReportUpdateDetailsResource.RESOURCE_PATH)
public class ChangeReportUpdateDetailsResource {

	public static final String RESOURCE_PATH = ChangeReportResource.RESOURCE_PATH + "/update" + "/details";

	@Autowired
	private ChangeReportService changeReportService;

	@Autowired
	private ChangeReportUpdateDetailsResourceMapper crMapper;

	@RequestMapping(method = RequestMethod.PUT)
	public ResponseEntity<?> updateStatus(@RequestBody ChangeReportUpdateDetailsResourceModel crUpdateRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		Boolean isRecordUpdated = Boolean.TRUE;
		ChangeReportUpdateDetailsModel model = crMapper.toModel(crUpdateRM);

		isRecordUpdated = changeReportService.updateDetails(model);

		return new ResponseEntity<>(isRecordUpdated, HttpStatus.OK);

	}

}
