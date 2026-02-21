package com.flywheel.catalog.resource;

import java.util.List;

import com.flywheel.commons.datatype.Interval;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.model.changereport.ChangeReportDetailChartModel;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.resource.mapper.ChangeReportDetailChartResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportDetailChartListResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportDetailChartResourceModel;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(ChangeReportDetailChartResource.RESOURCE_PATH)
public class ChangeReportDetailChartResource {

	public static final String RESOURCE_PATH = ChangeReportResource.RESOURCE_PATH + "/asin/chart";

	@Autowired
	private ChangeReportService changeReportService;

	@Autowired
	private ChangeReportDetailChartResourceMapper crsMapper;

	/**
	 * Retrieves asin chart data records based on provided filter attributes
	 * 
	 * @param filter
	 * 
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> getASINChart(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ChangeReportDetailChartModel> models = changeReportService.getASINChartData(filter);
		List<ChangeReportDetailChartResourceModel> crsRM = crsMapper.toResourceModels(models);

		ChangeReportDetailChartListResourceModel listResourceModel = ChangeReportDetailChartListResourceModel
				.build(crsRM);
		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);

	}

}
