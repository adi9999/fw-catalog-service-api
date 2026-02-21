package com.flywheel.catalog.resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.model.changereport.ChangeReportUpdateStatusModel;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.resource.mapper.ChangeReportUpdateStatusResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportUpdateStatusResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(ChangeReportUpdateStatusResource.RESOURCE_PATH)
public class ChangeReportUpdateStatusResource {

	public static final String RESOURCE_PATH = ChangeReportStatusResource.RESOURCE_PATH + "/update";

	@Autowired
	private ChangeReportService changeReportService;

	@Autowired
	private ChangeReportUpdateStatusResourceMapper crMapper;

	@RequestMapping(method = RequestMethod.PUT)
	public ResponseEntity<?> updateStatus(@RequestBody ChangeReportUpdateStatusResourceModel crUpdateStatusRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		Integer updatedCount = 0;
		ChangeReportUpdateStatusModel model = crMapper.toModel(crUpdateStatusRM);

		updatedCount = changeReportService.updateStatus(model);

		return new ResponseEntity<>(updatedCount, HttpStatus.OK);

	}

}
