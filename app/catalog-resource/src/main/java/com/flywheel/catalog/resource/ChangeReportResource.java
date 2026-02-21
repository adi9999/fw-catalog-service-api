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
import com.flywheel.catalog.api.ChangeReportAvailabilityModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportActionModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportCommentsReplyModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportEmailModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportSummaryModel;
import com.flywheel.catalog.api.model.changereport.ChangeTypePriorityLevelModel;
import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.api.service.ChangeReportColumnService;
import com.flywheel.catalog.api.service.ChangeReportEmailService;
import com.flywheel.catalog.api.service.ChangeReportService;
import com.flywheel.catalog.resource.mapper.ChangeReportCommentReplyResourceMapper;
import com.flywheel.catalog.resource.mapper.ChangeReportCommentResourceMapper;
import com.flywheel.catalog.resource.mapper.ChangeReportEmailResourceMapper;
import com.flywheel.catalog.resource.mapper.ChangeReportResourceMapper;
import com.flywheel.catalog.resource.mapper.ChangeReportSummaryResourceMapper;
import com.flywheel.catalog.resource.mapper.pdp.PdpColumnResourceMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportCommentReplyResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportCommentResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportEmailResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportSummaryResourceModel;
import com.flywheel.catalog.resource.model.pdp.PdpColumnResourceModel;
import com.flywheel.catalog.resource.model.retaildashboard.AsinCommentRbsTicketNumberInputResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.model.resource.asin.AsinResourceModel;
import com.flywheel.commons.model.resource.changetype.ChangeTypeListResourceModel;
import com.flywheel.commons.model.resource.changetype.ChangeTypeResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author mhameed
 *
 */
@RestController
@RequestMapping(ChangeReportResource.RESOURCE_PATH)
public class ChangeReportResource {

	public static final String RESOURCE_PATH = "/changeReport";

	@Autowired
	private ChangeReportService changeReportService;

	@Autowired
	private ChangeReportColumnService changeReportColumnService;

	@Autowired
	private ChangeReportEmailService changeReportEmailService;

	@Autowired
	private ChangeReportResourceMapper changeReportMapper;

	@Autowired
	private ChangeReportSummaryResourceMapper changeReportSummaryMapper;

	@Autowired
	private ChangeReportCommentResourceMapper commentMapper;

	@Autowired
	private PdpColumnResourceMapper pdpColumnResourceMapper;

	@Autowired
	private ChangeReportEmailResourceMapper changeRportEmailConfigMapper;

	@Autowired
	private ChangeReportCommentReplyResourceMapper replyMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.ChangeReportResource.exportChangeReport.timeUnits: MINUTES}")
	private TimeUnit exportChangeReportWebAsynchTimeUnits;

	@Value("${webAsynchTask.ChangeReportResource.exportChangeReport.timeout: 15}")
	private Long exportChangeReportWebAsynchTimeout;

	@Value("${webAsynchTask.ChangeReportResource.exportChangeReportAllColumns.timeUnits: MINUTES}")
	private TimeUnit exportChangeReportAllColumnsWebAsynchTimeUnits;

	@Value("${webAsynchTask.ChangeReportResource.exportChangeReportAllColumns.timeout: 15}")
	private Long exportChangeReportAllColumnsWebAsynchTimeout;

	@Value("${webAsynchTask.ChangeReportResource.exportChangeReportSummary.timeUnits: MINUTES}")
	private TimeUnit exportChangeReportSummaryWebAsynchTimeUnits;

	@Value("${webAsynchTask.ChangeReportResource.exportChangeReportSummary.timeout: 15}")
	private Long exportChangeReportSummaryWebAsynchTimeout;

	@Value("${webAsynchTask.ChangeReportResource.importChangeReportSummary.timeUnits: MINUTES}")
	private TimeUnit importChangeReportSummaryWebAsynchTimeUnits;

	@Value("${webAsynchTask.ChangeReportResource.importChangeReportSummary.timeout: 15}")
	private Long importChangeReportSummaryWebAsynchTimeout;

	@Value("${webAsynchTask.ChangeReportResource.importChangeReportAvailabilityPrice.timeUnits: MINUTES}")
	private TimeUnit importChangeReportAvailabilityPriceWebAsynchTimeUnits;

	@Value("${webAsynchTask.ChangeReportResource.importChangeReportAvailabilityPrice.timeout: 15}")
	private Long importChangeReportAvailabilityPriceWebAsynchTimeout;

	/**
	 * Retrieves all change report records based on provided filter and paging
	 * attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> getAllByFilter(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		PaginationList<ChangeReportModel> models = changeReportService.findAll(filter);
		List<ChangeReportResourceModel> changeReportRM = changeReportMapper.toResourceModels(models.getItems());

		PaginationList<ChangeReportResourceModel> resourceModels = new PaginationList<>();
		resourceModels.setItems(changeReportRM);
		resourceModels.setMeta(models.getMeta());

		return new ResponseEntity<PaginationList<ChangeReportResourceModel>>(resourceModels, HttpStatus.OK);
	}

	/**
	 * Retrieves all change report summary records based on provided filter and
	 * paging attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/summary", method = RequestMethod.POST)
	public ResponseEntity<?> getSummaryDataByFilter(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		PaginationList<ChangeReportSummaryModel> models = changeReportService.findAllSummaryData(filter);
		List<ChangeReportSummaryResourceModel> changeReportRM = changeReportSummaryMapper
				.toResourceModels(models.getItems());

		PaginationList<ChangeReportSummaryResourceModel> resourceModels = new PaginationList<>();
		resourceModels.setItems(changeReportRM);
		resourceModels.setMeta(models.getMeta());

		return new ResponseEntity<PaginationList<ChangeReportSummaryResourceModel>>(resourceModels, HttpStatus.OK);
	}

	/**
	 * Find all asins by ChangeReportFilter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/asin/all", method = RequestMethod.POST)
	public ResponseEntity<?> getAllAsins(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<AsinResourceModel> asins = changeReportService.findAllAsins(filter);
		return new ResponseEntity<>(asins, HttpStatus.OK);
	}

	/**
	 * Find all platforms by ChangeReportFilter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/platform/all", method = RequestMethod.POST)
	public ResponseEntity<?> getAllPlatforms(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<String> platforms = changeReportService.findAllPlatforms(filter);
		return new ResponseEntity<>(platforms, HttpStatus.OK);
	}

	/**
	 * Find all asins by ChangeReportFilter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/types/all", method = RequestMethod.POST)
	public ResponseEntity<?> getAllChangeTypes(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ChangeTypeResourceModel> changeTypes = changeReportService.findAllChangeTypes(filter);
		ChangeTypeListResourceModel listResourceModel = ChangeTypeListResourceModel.build(changeTypes);
		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

	/**
	 * Find all asins by ChangeReportFilter for po
	 *
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/types/all/po", method = RequestMethod.POST)
	public ResponseEntity<?> getAllChangeTypesForPO(@RequestBody ChangeReportFilter filter,
													@ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ChangeTypeResourceModel> changeTypes = changeReportService.findAllChangeTypesForPO(filter);
		ChangeTypeListResourceModel listResourceModel = ChangeTypeListResourceModel.build(changeTypes);
		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

	/**
	 * Exports all change report data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportChangeReport(@RequestBody ChangeReportFilter filter,
																	  @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = changeReportService.exportChangeReport(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportChangeReportWebAsynchTimeUnits.toMillis(exportChangeReportWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Exports all change report data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/export/all", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportChangeReportAllColumns(@RequestBody ChangeReportFilter filter,
																				@ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = changeReportService.exportChangeReportAllColumns(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportChangeReportAllColumnsWebAsynchTimeUnits.toMillis(exportChangeReportWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Imports change report CSV file
	 * 
	 * @param file
	 * @return
	 */
	@RequestMapping(value = "/import/status", method = RequestMethod.POST)
	public WebAsyncTask<String> importChangeReportStatus(@RequestParam("file") MultipartFile file) {

		Callable<String> callable = () -> {

			try (InputStream in = file.getInputStream()) {
				String fileUrl = changeReportService.importChangeReportStatus(in);
				return fileUrl;
			}
		};

		return new WebAsyncTask<String>(
				importChangeReportSummaryWebAsynchTimeUnits.toMillis(importChangeReportSummaryWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Find all priority levels
	 * 
	 * @return
	 */
	@RequestMapping(value = "/prioritylevels", method = RequestMethod.POST)
	public ResponseEntity<?> getAllPriorityLevels() {

		List<ChangeTypePriorityLevelModel> platforms = changeReportService.findAllPriorityLevels();
		return new ResponseEntity<>(platforms, HttpStatus.OK);
	}

	/**
	 * Find all actions
	 * 
	 * @return
	 */
	@RequestMapping(value = "/actions", method = RequestMethod.POST)
	public ResponseEntity<?> getAllActions() {

		List<ChangeReportActionModel> actions = changeReportService.findAllActions();
		return new ResponseEntity<>(actions, HttpStatus.OK);
	}

	/**
	 * Find all comments for asin
	 * 
	 * @return
	 */
	@RequestMapping(value = "/comments", method = RequestMethod.POST)
	public ResponseEntity<?> getAllComments(@RequestBody ChangeReportCommentResourceModel resourceModel) {

		List<ChangeReportCommentsModel> comments = changeReportService.findAllComments(resourceModel.getAsin(),
				resourceModel.getCountry());

		List<ChangeReportCommentResourceModel> commentsRM = commentMapper.toResourceModels(comments);

		return new ResponseEntity<>(commentsRM, HttpStatus.OK);
	}

	/**
	 * update of comments for asin
	 * 
	 * @return
	 */
	@RequestMapping(value = "/comment/update", method = RequestMethod.PUT)
	public ResponseEntity<?> updateComment(@RequestBody ChangeReportCommentResourceModel resourceModel) {

		Integer updatedCount = 0;
		ChangeReportCommentsModel model = commentMapper.toModel(resourceModel);

		updatedCount = changeReportService.updateComment(model);

		return new ResponseEntity<>(updatedCount, HttpStatus.OK);

	}

	/**
	 * insertion of comments for asin
	 * 
	 * @return
	 */
	@RequestMapping(value = "/comment/insert", method = RequestMethod.PUT)
	public ResponseEntity<?> insertComment(@RequestBody ChangeReportCommentResourceModel resourceModel) {

		Integer updatedCount = 0;
		ChangeReportCommentsModel model = commentMapper.toModel(resourceModel);

		updatedCount = changeReportService.insertComment(model);

		return new ResponseEntity<>(updatedCount, HttpStatus.OK);

	}

	/**
	 * Find all availability
	 * 
	 * @return
	 */
	@RequestMapping(value = "/availability/all", method = RequestMethod.POST)
	public ResponseEntity<?> getAllAvailability(@RequestBody ChangeReportCommentResourceModel resourceModel) {

		List<ChangeReportAvailabilityModel> actions = changeReportService.findAllAvailability(resourceModel.getAsin(),
				resourceModel.getCountry());
		return new ResponseEntity<>(actions, HttpStatus.OK);
	}

	/**
	 * update of asin summary action
	 * 
	 * @return
	 */
	@RequestMapping(value = "/summary/action/update", method = RequestMethod.PUT)
	public ResponseEntity<?> updateAsinSummaryAction(@RequestBody ChangeReportSummaryResourceModel resourceModel) {

		Integer updatedCount = 0;
		ChangeReportSummaryModel model = changeReportSummaryMapper.toModel(resourceModel);

		updatedCount = changeReportService.updateAsinSummaryAction(model.getId(), model.getActionId(),
				model.getCompetitor());

		return new ResponseEntity<>(updatedCount, HttpStatus.OK);

	}

	/**
	 * update of asin summary action by filter
	 * 
	 * @return
	 */
	@RequestMapping(value = "/summary/action/update/all", method = RequestMethod.PUT)
	public ResponseEntity<?> updateAsinSummaryActionByFilter(@RequestBody ChangeReportFilter filter,
															 @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		Integer updatedCount = 0;
		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		updatedCount = changeReportService.updateAsinSummaryActionByFilter(filter);

		return new ResponseEntity<>(updatedCount, HttpStatus.OK);

	}

	/**
	 * Exports all change report summary data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/export/summary", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportChangeReportSummary(@RequestBody ChangeReportFilter filter,
																			 @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = changeReportService.exportChangeReportSummary(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportChangeReportSummaryWebAsynchTimeUnits.toMillis(exportChangeReportSummaryWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Imports change report summary data CSV file
	 * 
	 * @param file
	 * @param content
	 * @return
	 */
	@RequestMapping(value = "/import/summary", method = RequestMethod.POST)
	public WebAsyncTask<String> importChangeReportSummary(@RequestParam("file") MultipartFile file,
														  @RequestParam("content") String content) throws IOException {

		ObjectMapper objectMapper = new ObjectMapper();
		AsinCommentRbsTicketNumberInputResourceModel inputResourceModel = objectMapper.readValue(content,
				AsinCommentRbsTicketNumberInputResourceModel.class);

		Callable<String> callable = () -> {

			try (InputStream in = file.getInputStream()) {
				String fileUrl = changeReportService.importAsinSegmentationSummary(in, inputResourceModel.getUserId(),
						inputResourceModel.getCompetitors());
				// return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
				return fileUrl;
			}
		};

		return new WebAsyncTask<String>(
				importChangeReportSummaryWebAsynchTimeUnits.toMillis(importChangeReportSummaryWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Imports change report summary data CSV file
	 * 
	 * @param file
	 * @param content
	 * @return
	 */
	@RequestMapping(value = "/import/availability/price", method = RequestMethod.POST)
	public WebAsyncTask<String> importChangeReportAvailabilityPrice(@RequestParam("file") MultipartFile file,
																	@RequestParam("content") String content) throws IOException {

		ObjectMapper objectMapper = new ObjectMapper();
		AsinCommentRbsTicketNumberInputResourceModel inputResourceModel = objectMapper.readValue(content,
				AsinCommentRbsTicketNumberInputResourceModel.class);

		Callable<String> callable = () -> {

			try (InputStream in = file.getInputStream()) {
				String fileUrl = changeReportService.importAsinAvailabilityPriceComment(in,
						inputResourceModel.getUserId(), inputResourceModel.getCompetitors());
				// return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
				return fileUrl;
			}
		};

		return new WebAsyncTask<String>(
				importChangeReportAvailabilityPriceWebAsynchTimeUnits
						.toMillis(importChangeReportAvailabilityPriceWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	@RequestMapping(value = "/comment/email", method = RequestMethod.POST)
	public ResponseEntity<?> sendEmail(@RequestBody ChangeReportEmailResourceModel resourceModel) {

		ChangeReportEmailModel model = changeRportEmailConfigMapper.toModel(resourceModel);
		changeReportEmailService.sendEmail(model);
		return new ResponseEntity<>(HttpStatus.OK);
	}

	/**
	 * insertion of comment reply for asin
	 * 
	 * @return
	 */
	@RequestMapping(value = "/comment/reply", method = RequestMethod.PUT)
	public ResponseEntity<?> insertComment(@RequestBody ChangeReportCommentReplyResourceModel resourceModel) {

		Integer updatedCount = 0;
		ChangeReportCommentsReplyModel model = replyMapper.toModel(resourceModel);

		updatedCount = changeReportService.insertCommentReply(model);

		return new ResponseEntity<>(updatedCount, HttpStatus.OK);

	}

	/**
	 * Retrieves all records in T_ASIN_DASHBOARD_COLUMN table
	 * 
	 * @return
	 */
	@RequestMapping(value = "/columns", method = RequestMethod.GET)
	public ResponseEntity<?> getAll() {
		List<PdpColumnModel> models = changeReportColumnService.findAll();

		List<PdpColumnResourceModel> resourceModels = pdpColumnResourceMapper.toResourcemodels(models);

		return new ResponseEntity<List<PdpColumnResourceModel>>(resourceModels, HttpStatus.OK);
	}

	/**
	 * Find all change dashboard actions
	 * 
	 * @return
	 */
	@RequestMapping(value = "/dashboard/actions", method = RequestMethod.POST)
	public ResponseEntity<?> getAllChangeDashboardActions() {

		List<ChangeReportActionModel> actions = changeReportService.findAllChangeDashboardActions();
		return new ResponseEntity<>(actions, HttpStatus.OK);
	}

}
