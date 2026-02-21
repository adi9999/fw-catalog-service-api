/**
 * 
 */
package com.flywheel.catalog.resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.retaildashboard.AvailabilityStatusTrendModel;
import com.flywheel.catalog.api.model.retaildashboard.ChangesLevelASINSummaryModel;
import com.flywheel.catalog.api.service.RetailDashboardService;
import com.flywheel.catalog.resource.mapper.RetailDashboard.AvailabilityStatusTrendResourceMapper;
import com.flywheel.catalog.resource.mapper.RetailDashboard.ChangesLevelASINSummaryResourceMapper;
import com.flywheel.catalog.resource.model.retaildashboard.AsinCommentRbsTicketNumberInputResourceModel;
import com.flywheel.catalog.resource.model.retaildashboard.AvailabilityStatusTrendResourceModel;
import com.flywheel.catalog.resource.model.retaildashboard.ChangesLevelASINSummaryResourceModel;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(RetailDashboardResource.RESOURCE_PATH)
public class RetailDashboardResource {

	public static final String RESOURCE_PATH = "/retail/dashboard";

	@Autowired
	private RetailDashboardService retailService;

	@Autowired
	private AvailabilityStatusTrendResourceMapper availabilityTrendMapper;

	@Autowired
	private ChangesLevelASINSummaryResourceMapper asinSummaryMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.RetailDashboardResource.exportChangeReport.timeUnits: MINUTES}")
	private TimeUnit exportChangeReportWebAsynchTimeUnits;

	@Value("${webAsynchTask.RetailDashboardResource.exportChangeReport.timeout: 5}")
	private Long exportChangeReportWebAsynchTimeout;

	@Value("${webAsynchTask.RetailDashboardResource.exportAsins.timeUnits: MINUTES}")
	private TimeUnit exportAsinsWebAsynchTimeUnits;

	@Value("${webAsynchTask.RetailDashboardResource.exportAsins.timeout: 15}")
	private Long exportAsinsWebAsynchTimeout;

	@Value("${webAsynchTask.RetailDashboardResource.importAsinsWithCommentAndRBSNumber.timeUnits: MINUTES}")
	private TimeUnit importAsinsWithCommentAndRBSNumberWebAsynchTimeUnits;

	@Value("${webAsynchTask.RetailDashboardResource.importAsinsWithCommentAndRBSNumber.timeout: 15}")
	private Long importAsinsWithCommentAndRBSNumberWebAsynchTimeout;

	/**
	 * Find all availability status trend data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/status/trend", method = RequestMethod.POST)
	public ResponseEntity<?> getAvailabilityStatusTrendPanel(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<AvailabilityStatusTrendModel> models = retailService.getAvailabilityStatusTrendData(filter);
		List<AvailabilityStatusTrendResourceModel> resourceModels = availabilityTrendMapper.toResourceModels(models);

		return new ResponseEntity<List<AvailabilityStatusTrendResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find all changes level asin summary data by filters
	 * 
	 * @param filter
	 * @return
	 */

	@RequestMapping(value = "/changes/summary", method = RequestMethod.POST)
	public ResponseEntity<?> getChangeLevelASINSummary(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ChangesLevelASINSummaryModel> models = retailService.getChangesLevelASINSummaryData(filter);
		List<ChangesLevelASINSummaryResourceModel> resourceModels = asinSummaryMapper.toResourceModels(models);

		return new ResponseEntity<List<ChangesLevelASINSummaryResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Exports all changes level asin summary data to CSV file based on provided
	 * filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportChangeReport(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = retailService.exportChangesLevelASINSummary(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportChangeReportWebAsynchTimeUnits.toMillis(exportChangeReportWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);

	}

	/**
	 * Exports all asins or competitive asins to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/asin/comment/rbs/number/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportAsins(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = retailService.exportAsins(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportAsinsWebAsynchTimeUnits.toMillis(exportAsinsWebAsynchTimeout), asynchWebConcurrentTaskExecutor,
				callable);
	}

	@RequestMapping(value = "/asin/comment/rbs/number/import", method = RequestMethod.POST)
	public WebAsyncTask<String> importAsinsWithCommentAndRBSNumber(@RequestParam("file") MultipartFile file,
																   @RequestParam("content") String content) throws IOException {

		ObjectMapper objectMapper = new ObjectMapper();
		AsinCommentRbsTicketNumberInputResourceModel inputResourceModel = objectMapper.readValue(content,
				AsinCommentRbsTicketNumberInputResourceModel.class);

		Callable<String> callable = () -> {

			try (InputStream in = file.getInputStream()) {
				String fileUrl = retailService.importAsinsWithCommentAndRBSNumber(in, inputResourceModel.getUserId(),
						inputResourceModel.getCompetitors());
				return fileUrl;
			}
		};

		return new WebAsyncTask<String>(importAsinsWithCommentAndRBSNumberWebAsynchTimeUnits.toMillis(
				importAsinsWithCommentAndRBSNumberWebAsynchTimeout), asynchWebConcurrentTaskExecutor, callable);
	}
}
