package com.flywheel.catalog.resource;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthResultModel;
import com.flywheel.catalog.resource.model.reportdatahealth.ReportDataHealthResultResourceModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;

import com.flywheel.catalog.api.service.ReportPODataHealthService;
import com.flywheel.catalog.resource.mapper.reportdatahealth.ReportDataHealthResourceMapper;
import com.flywheel.commons.filter.ReportDataHealthFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author z.shahid
 */

@RestController
@RequestMapping(ReportPODataHealthResource.RESOURCE_PATH)
public class ReportPODataHealthResource {

	public static final String RESOURCE_PATH = ReportResource.RESOURCE_PATH + "/po/data";

	@Autowired
	private ReportPODataHealthService reportPODataHealthService;

	@Autowired
	private ReportDataHealthResourceMapper reportDataHealthMapper;
	
	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.ReportPODataHealthResource.export.timeUnits: MINUTES}")
	private TimeUnit exportReportPODataHealthWebAsynchTimeUnits;

	@Value("${webAsynchTask.ReportPODataHealthResource.export.timeout: 15}")
	private Long exportReportPODataHealthWebAsynchTimeout;

	/**
	 * Retrieves health status of po data based on filter values
	 * 
	 * @param filter
	 * 
	 * @return
	 */

	@RequestMapping(value = "/health", method = RequestMethod.POST)
	public ResponseEntity<?> getReportDataHealth(@RequestBody ReportDataHealthFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ReportDataHealthResultModel> models = reportPODataHealthService.getReportDataHealth(filter);
		List<ReportDataHealthResultResourceModel> resourceModels = reportDataHealthMapper.toResourceModels(models);

		return new ResponseEntity<>(resourceModels, HttpStatus.OK);
	}

	/**
	 * Retrieves url of file containing ASIN level status of po data based on filter values
	 * 
	 * @param filter
	 * 
	 * @return
	 */
	@RequestMapping(value = "/health/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> getReportDataHealthExport(@RequestBody ReportDataHealthFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {
			String url = reportPODataHealthService.getReportDataHealthExport(filter);
			return new UploadedFileResourceModel(url.replace("\"", ""));
		};
		
		return new WebAsyncTask<UploadedFileResourceModel>(
				exportReportPODataHealthWebAsynchTimeUnits.toMillis(exportReportPODataHealthWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}
}