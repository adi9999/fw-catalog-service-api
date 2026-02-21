package com.flywheel.catalog.resource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import com.flywheel.catalog.resource.model.roundup.CurrentVsPreviousListResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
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
import com.flywheel.catalog.api.service.RoundupReportService;
import com.flywheel.catalog.resource.mapper.roundup.CurrentVsPreviousResourceMapper;
import com.flywheel.catalog.resource.mapper.roundup.DistributorViewMaxDatesResourceMapper;
import com.flywheel.catalog.resource.model.roundup.CurrentVsPreviousResourceModel;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.filter.RoundupReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;

/**
 * 
 * @author mhameed
 *
 */
@RestController
@RequestMapping(RoundupAggBUsReportResource.RESOURCE_PATH)
public class RoundupAggBUsReportResource {

	public static final String RESOURCE_PATH = RoundupReportResource.RESOURCE_PATH + "/aggbus";

	@Autowired
	private RoundupReportService roundupReportService;

	@Autowired
	private DistributorViewMaxDatesResourceMapper distributorViewMaxDatesResourceMapper;

	@Autowired
	private CurrentVsPreviousResourceMapper currentVsPreviousResourceMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.RoundupReportResource.export.timeUnits: MINUTES}")
	private TimeUnit exportWebAsynchTimeUnits;

	@Value("${webAsynchTask.RoundupReportResource.export.timeout: 15}")
	private Long exportWebAsynchTimeout;

	/**
	 * Retrieves the common latest available dates across provided business units
	 * per distributor view per interval and based on other filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/distributorview", method = RequestMethod.POST)
	public ResponseEntity<?> getDistributorViewMaxDates(@RequestBody RoundupReportFilter filter) {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		List<DistributorViewMaxDatesModel> models = roundupReportService.getDistributorViewMaxDates(filter, aggBUIds);

		return new ResponseEntity<>(distributorViewMaxDatesResourceMapper.toResourceModels(models), HttpStatus.OK);
	}

	/**
	 * Calculates the YOY and POP % comparison data for round up report across
	 * provided business units and based on other filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/all", method = RequestMethod.POST)
	public ResponseEntity<?> getYoyAndPopGraphData(@RequestBody RoundupReportFilter filter, @RequestHeader("Authorization") String authToken) {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		filter.setCurrencyCode(TransactionContextFilter.getUserContext().getCurrencyContext());

		Pair<List<CurrentVsPreviousModel>, List<CurrentVsPreviousModel>> yoyAndPopGraphData = roundupReportService
				.retrieveYoyAndPopGraphData(filter, aggBUIds, authToken);

		Map<String, List<CurrentVsPreviousResourceModel>> yoyAndPopDataMap = new HashMap<>();

		List<CurrentVsPreviousResourceModel> resourceModelsYoY = currentVsPreviousResourceMapper
				.toResourceModels(yoyAndPopGraphData.getLeft());
		yoyAndPopDataMap.put("yoyWidget", resourceModelsYoY);

		List<CurrentVsPreviousResourceModel> resourceModelsPoP = currentVsPreviousResourceMapper
				.toResourceModels(yoyAndPopGraphData.getRight());
		yoyAndPopDataMap.put("popWidget", resourceModelsPoP);

		return new ResponseEntity<>(yoyAndPopDataMap, HttpStatus.OK);
	}

	/**
	 * Calculates the round up report data aggregated/based on Category,
	 * SubCategory, and Segment level across provided business units and based on
	 * other filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/segmentation", method = RequestMethod.POST)
	public ResponseEntity<?> getDataByCategorySubCategorySegment(@RequestBody RoundupReportFilter filter, @RequestHeader("Authorization") String authToken) {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		filter.setCurrencyCode(TransactionContextFilter.getUserContext().getCurrencyContext());

		Map<String, List<CurrentVsPreviousModel>> mapCategorySubCategorySegment = roundupReportService
				.getDataByCategorySubCategorySegment(filter, aggBUIds, authToken);

		Map<String, List<CurrentVsPreviousResourceModel>> mapResourceModels = new HashMap<>();
		mapCategorySubCategorySegment.forEach(
				(key, values) -> mapResourceModels.put(key, currentVsPreviousResourceMapper.toResourceModels(values)));

		return new ResponseEntity<>(mapResourceModels, HttpStatus.OK);
	}

	/**
	 * Calculates the round up report data aggregated/based on Asin level across
	 * provided business units and based on other filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/product", method = RequestMethod.POST)
	public ResponseEntity<?> getDataByAsin(@RequestBody RoundupReportFilter filter, @RequestHeader("Authorization") String authToken) {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		filter.setCurrencyCode(TransactionContextFilter.getUserContext().getCurrencyContext());

		PaginationList<CurrentVsPreviousModel> dataByAsin = roundupReportService.getDataByAsin(filter, aggBUIds, authToken);
		List<CurrentVsPreviousResourceModel> currentVsPreviousResourceModels = currentVsPreviousResourceMapper
				.toResourceModels(dataByAsin.getItems());

		PaginationList<CurrentVsPreviousResourceModel> resourceModels = new PaginationList<>();
		resourceModels.setItems(CurrentVsPreviousListResourceModel.build(currentVsPreviousResourceModels).getResourceModels());
		resourceModels.setMeta(dataByAsin.getMeta());

		return new ResponseEntity<>(resourceModels, HttpStatus.OK);
	}

	/**
	 * Calculates/Exports the round up report data aggregated/based on Asin level
	 * across provided business units and based on other filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportDataByAsin(@RequestBody RoundupReportFilter filter) {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		filter.setCurrencyCode(TransactionContextFilter.getUserContext().getCurrencyContext());

		Callable<UploadedFileResourceModel> callable = () -> {
			String fileUrl = roundupReportService.exportDataByAsin(filter, aggBUIds);
			if (fileUrl.contains(".csv"))
				return new UploadedFileResourceModel(fileUrl);
			else
				return new UploadedFileResourceModel(StringUtils.EMPTY, fileUrl);
		};

		return new WebAsyncTask<>(exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}
	@GetMapping(value = "/platform")
	ResponseEntity<?> getPlatforms()
	{
		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();

		List<String> platforms = roundupReportService.getAggPlatform(aggBUIds);
		return new ResponseEntity<>(platforms, HttpStatus.OK);
	}
}