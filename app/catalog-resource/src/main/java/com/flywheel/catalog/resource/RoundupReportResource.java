package com.flywheel.catalog.resource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import com.flywheel.catalog.resource.model.roundup.CurrentVsPreviousListResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.WebAsyncTask;

import com.flywheel.catalog.api.model.roundup.CurrentVsPreviousModel;
import com.flywheel.catalog.api.model.roundup.DistributorViewMaxDatesModel;
import com.flywheel.catalog.api.model.roundup.FiscalYearAndMonthToDatesModel;
import com.flywheel.catalog.api.service.RoundupReportService;
import com.flywheel.catalog.resource.mapper.roundup.CurrentVsPreviousResourceMapper;
import com.flywheel.catalog.resource.mapper.roundup.DistributorViewMaxDatesResourceMapper;
import com.flywheel.catalog.resource.mapper.roundup.FiscalYearAndMonthToDatesResourceMapper;
import com.flywheel.catalog.resource.model.roundup.CurrentVsPreviousResourceModel;
import com.flywheel.commons.filter.RoundupReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author akhawar
 */

@RestController
@RequestMapping(RoundupReportResource.RESOURCE_PATH)
public class RoundupReportResource {

	public static final String RESOURCE_PATH = ReportResource.RESOURCE_PATH + "/roundup";

	@Autowired
	private RoundupReportService roundupReportService;

	@Autowired
	private CurrentVsPreviousResourceMapper currentVsPreviousResourceMapper;

	@Autowired
	private FiscalYearAndMonthToDatesResourceMapper fiscalYearAndMonthToDatesResourceMapper;

	@Autowired
	private DistributorViewMaxDatesResourceMapper distributorViewMaxDatesResourceMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.RoundupReportResource.export.timeUnits: MINUTES}")
	private TimeUnit exportWebAsynchTimeUnits;

	@Value("${webAsynchTask.RoundupReportResource.export.timeout: 15}")
	private Long exportWebAsynchTimeout;

	/**
	 * Generates an export file based on the provided filter and returns the URL.
	 *
	 * Endpoint: catalog/report/roundup/export
	 * Method: POST
	 * Request Body: RoundupReportFilter
	 * Response: UploadedFileResourceModel
	 * */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> export(@RequestBody RoundupReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		Callable<UploadedFileResourceModel> callable = () -> {
			String fileUrl = roundupReportService.generateExportByFilter(filter);
			if(fileUrl.contains(".csv"))
				return new UploadedFileResourceModel(fileUrl);
			else
				return new UploadedFileResourceModel(StringUtils.EMPTY, fileUrl);
		};

		return new WebAsyncTask<>(
				exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Returns the interval specific maximum data date ranges against the filter attributes.
	 *
	 * This should be not be used any longer. To be removed after confirmation from UI.
	 *
	 * Endpoint: catalog/report/roundup/date
	 * Method: POST
	 * Request Body: RoundupReportFilter
	 * Response: Map<String, String>
	 * */
	@RequestMapping(value = "/date", method = RequestMethod.POST)
	@Deprecated
	public ResponseEntity<?> getMaxAvailableDates(@RequestBody RoundupReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		return new ResponseEntity<>(roundupReportService.getMaxDatesWithKey(filter), HttpStatus.OK);
	}

	/**
	 * Returns the interval and distributor view specific maximum data date ranges against the filter attributes.
	 *
	 * Endpoint: catalog/report/roundup/distributorview
	 * Method: POST
	 * Request Body: RoundupReportFilter
	 * Response: DistributorViewMaxDatesResourceModel
	 * */
	@RequestMapping(value = "/distributorview", method = RequestMethod.POST)
	public ResponseEntity<?> getDistributorViewMaxDates(@RequestBody RoundupReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<DistributorViewMaxDatesModel> models = roundupReportService.getDistributorViewMaxDates(filter);

		return new ResponseEntity<>(distributorViewMaxDatesResourceMapper.toResourceModels(models), HttpStatus.OK);
	}

	/**
	 * Returns the response against YOY change, the current vs previous period, the current vs last period, MTD, FYTD, LFYTD.
	 * The response is aggregated on business unit level, SubCategory level, Segment level, and ASIN level.
	 *
	 * Endpoint: catalog/report/roundup/all
	 * Method: POST
	 * Request Body: RoundupReportFilter
	 * Response: Map<String, Object>
	 * */
	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/all", method = RequestMethod.POST)
	public ResponseEntity<?> getAllWidgets(@RequestBody RoundupReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails, @RequestHeader("Authorization") String authToken) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Map<String, Object> dataMap = roundupReportService.getTilesAndGraph(filter,authToken);

		List<CurrentVsPreviousModel> modelsYoy = (List<CurrentVsPreviousModel>) dataMap.get("yoyWidget");
		List<CurrentVsPreviousResourceModel> resourceModelsYoy = currentVsPreviousResourceMapper.toResourceModels(modelsYoy);
		dataMap.replace("yoyWidget", resourceModelsYoy);

		List<CurrentVsPreviousModel> modelsPop = (List<CurrentVsPreviousModel>) dataMap.get("popWidget");
		List<CurrentVsPreviousResourceModel> resourceModelsPop = currentVsPreviousResourceMapper.toResourceModels(modelsPop);
		dataMap.replace("popWidget", resourceModelsPop);

		Map<String, CurrentVsPreviousModel> modelMapMetricAndAsp = (Map<String, CurrentVsPreviousModel>) dataMap
				.get("metricAndAspWidget");

		Map<String, CurrentVsPreviousResourceModel> resourceModelMapMetricAndAsp = new HashMap<>();
		modelMapMetricAndAsp.forEach((key, value) -> resourceModelMapMetricAndAsp.put(key, currentVsPreviousResourceMapper.toResourceModel(value)));
		dataMap.replace("metricAndAspWidget", resourceModelMapMetricAndAsp);

		FiscalYearAndMonthToDatesModel fiscalYearAndMonthToDatesModel = (FiscalYearAndMonthToDatesModel) dataMap.get("mtdAndFiscalWidget");
		dataMap.replace("mtdAndFiscalWidget", fiscalYearAndMonthToDatesResourceMapper.toResourceModel(fiscalYearAndMonthToDatesModel));

		return new ResponseEntity<>(dataMap, HttpStatus.OK);
	}

	/**
	 * Returns response aggregated on business unit level for Category, SubCategory, and Segment level, and ASIN level.
	 *
	 * Endpoint: catalog/report/roundup/segmentation
	 * Method: POST
	 * Request Body: RoundupReportFilter
	 * Response: Map<String, Object>
	 * */
	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/segmentation", method = RequestMethod.POST)
	public ResponseEntity<?> getSegmentationWidgets(@RequestBody RoundupReportFilter filter,
													@ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		Map<String, List<CurrentVsPreviousModel>> modelListMapSegmentAndSubcategory = roundupReportService.getReportMetricsBySegment(filter);
		Map<String, List<CurrentVsPreviousResourceModel>> resourceModelListMapSegmentAndSubcategory = new HashMap<>();

		modelListMapSegmentAndSubcategory.forEach((key, values) ->
				resourceModelListMapSegmentAndSubcategory.put(key, currentVsPreviousResourceMapper.toResourceModels(values)));

		return new ResponseEntity<>(resourceModelListMapSegmentAndSubcategory, HttpStatus.OK);
	}

	/**
	 * Returns response aggregated on business unit level for ASINs.
	 *
	 * Endpoint: catalog/report/roundup/product
	 * Method: POST
	 * Request Body: RoundupReportFilter
	 * Response: List<CurrentVsPreviousResourceModel>
	 * */
	@RequestMapping(value = "/product", method = RequestMethod.POST)
	public ResponseEntity<?> getProductsWidget(@RequestBody RoundupReportFilter filter,
											   @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		PaginationList<CurrentVsPreviousModel> models = roundupReportService.getReportMetricsByAsin(filter);
		List<CurrentVsPreviousResourceModel> currentVsPreviousResourceModels = currentVsPreviousResourceMapper
				.toResourceModels(models.getItems());

		PaginationList<CurrentVsPreviousResourceModel> resourceModel = new PaginationList<>();
		resourceModel.setItems(CurrentVsPreviousListResourceModel.build(currentVsPreviousResourceModels).getResourceModels());
		resourceModel.setMeta(models.getMeta());

		return new ResponseEntity<>(resourceModel, HttpStatus.OK);
	}

	/**
	 * Returns the response against the Current vs Previous Period, the Current vs Last Period, MTD, FYTD, LFYTD.
	 *
	 * Endpoint: catalog/report/roundup/summary
	 * Method: POST
	 * Request Body: RoundupReportFilter
	 * Response: Map<String, Object>
	 * */
	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/summary", method = RequestMethod.POST)
	public ResponseEntity<?> getSummaryWidgets(@RequestBody RoundupReportFilter filter,
											   @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		Map<String, Object> dataMap = roundupReportService.getSummaryWidgets(filter);

		Map<String, CurrentVsPreviousModel> modelMapMetricAndAsp = (Map<String, CurrentVsPreviousModel>) dataMap.get("metricAndAspWidget");

		Map<String, CurrentVsPreviousResourceModel> resourceModelMapMetricAndAsp = new HashMap<>();
		modelMapMetricAndAsp.forEach((key, value) -> resourceModelMapMetricAndAsp.put(key, currentVsPreviousResourceMapper.toResourceModel(value)));
		dataMap.replace("metricAndAspWidget", resourceModelMapMetricAndAsp);

		FiscalYearAndMonthToDatesModel fiscalYearAndMonthToDatesModel = (FiscalYearAndMonthToDatesModel) dataMap.get("mtdAndFiscalWidget");
		dataMap.replace("mtdAndFiscalWidget", fiscalYearAndMonthToDatesResourceMapper.toResourceModel(fiscalYearAndMonthToDatesModel));

		return new ResponseEntity<>(dataMap, HttpStatus.OK);
	}

	@GetMapping(value = "/platform/{businessUnitId}")
	ResponseEntity<?> getPlatforms(@PathVariable Long businessUnitId)
	{
		List<String> platforms = roundupReportService.getPlatform(businessUnitId);
		return new ResponseEntity<>(platforms, HttpStatus.OK);
	}

}