/**
 * 
 */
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

import com.flywheel.catalog.api.model.changereport.ChangeReportMainDashboardModel;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.resource.mapper.ChangeReportMainDashboardResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportMainDashboardListResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportMainDashboardResourceModel;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(ChangeReportMainDashboardResource.RESOURCE_PATH)
public class ChangeReportMainDashboardResource {

	public static final String RESOURCE_PATH = ChangeReportResource.RESOURCE_PATH + "/main/dashboard";

	@Autowired
	private ChangeReportService changeReportService;

	@Autowired
	private ChangeReportMainDashboardResourceMapper crdMapper;

	/**
	 * Retrieves change report main dashboard data based on provided filter
	 * attributes
	 * 
	 * @param filter
	 * 
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> getMainDashboardByFilter(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ChangeReportMainDashboardModel> models = changeReportService.getMainDashboardData(filter);
		List<ChangeReportMainDashboardResourceModel> crdRM = crdMapper.toResourceModels(models);

		ChangeReportMainDashboardListResourceModel listResourceModel = ChangeReportMainDashboardListResourceModel
				.build(crdRM);
		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);

	}

}
