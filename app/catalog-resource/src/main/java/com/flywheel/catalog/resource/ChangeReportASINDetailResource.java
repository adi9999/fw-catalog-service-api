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

import com.flywheel.catalog.api.model.changereport.ChangeReportASINDetailModel;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.resource.mapper.ChangeReportASINDetailResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportASINDetailListResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportASINDetailResourceModel;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 */
@RestController
@RequestMapping(ChangeReportASINDetailResource.RESOURCE_PATH)
public class ChangeReportASINDetailResource {

	public static final String RESOURCE_PATH = ChangeReportResource.RESOURCE_PATH + "/asin/detail";

	@Autowired
	private ChangeReportService changeReportService;

	@Autowired
	private ChangeReportASINDetailResourceMapper crsMapper;

	/**
	 * Retrieves asin data based on provided filter attributes
	 * 
	 * @param filter
	 * 
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> getASINDetail(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		List<ChangeReportASINDetailModel> models = changeReportService.getASINDetailData(filter);
		List<ChangeReportASINDetailResourceModel> crsRM = crsMapper.toResourceModels(models);

		ChangeReportASINDetailListResourceModel listResourceModel = ChangeReportASINDetailListResourceModel.build(crsRM);

		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

}