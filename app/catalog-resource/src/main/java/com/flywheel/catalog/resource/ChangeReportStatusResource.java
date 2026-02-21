package com.flywheel.catalog.resource;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.model.changereport.ChangeReportStatusModel;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.resource.mapper.ChangeReportStatusResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportStatusListResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportStatusResourceModel;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(ChangeReportStatusResource.RESOURCE_PATH)
public class ChangeReportStatusResource {

	public static final String RESOURCE_PATH = ChangeReportResource.RESOURCE_PATH + "/status";

	@Autowired
	private ChangeReportService changeReportService;

	@Autowired
	private ChangeReportStatusResourceMapper crsMapper;

	/**
	 * Retrieves all change report status records based on provided filter
	 * attributes
	 * 
	 * @param filter
	 * 
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> getStatusByFilter(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ChangeReportStatusModel> models = changeReportService.getStatus(filter);
		List<ChangeReportStatusResourceModel> crsRM = crsMapper.toResourceModels(models);

		ChangeReportStatusListResourceModel listResourceModel = ChangeReportStatusListResourceModel.build(crsRM);
		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

	/**
	 * Retrieves all change dashboard status records based on provided filter
	 * attributes
	 * 
	 * @param filter
	 * 
	 * @return
	 */
	@RequestMapping(value = "/dashboard", method = RequestMethod.POST)
	public ResponseEntity<?> getChangeDashboardStatusByFilter(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ChangeReportStatusModel> models = changeReportService.getChangeDashboardStatus(filter);
		List<ChangeReportStatusResourceModel> crsRM = crsMapper.toResourceModels(models);

		ChangeReportStatusListResourceModel listResourceModel = ChangeReportStatusListResourceModel.build(crsRM);
		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

}
