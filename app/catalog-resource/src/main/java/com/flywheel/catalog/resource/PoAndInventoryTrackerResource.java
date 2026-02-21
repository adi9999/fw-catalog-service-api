package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.poandinventorytracker.*;
import com.flywheel.catalog.api.service.POMetricService;
import com.flywheel.catalog.api.service.PoAndInventoryDashboardService;
import com.flywheel.catalog.resource.mapper.poandinventorytracker.ComparisonResourceMapper;
import com.flywheel.catalog.resource.mapper.poandinventorytracker.POMetricResourceMapper;
import com.flywheel.catalog.resource.mapper.poandinventorytracker.PoGridResourceMapper;
import com.flywheel.catalog.resource.mapper.poandinventorytracker.PoIssuesResourceMapper;
import com.flywheel.catalog.resource.model.poandinventorytracker.ComparisonResourceModel;
import com.flywheel.catalog.resource.model.poandinventorytracker.PoGridResourceModel;
import com.flywheel.catalog.resource.model.poandinventorytracker.PoIssuesResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.PoAndInventoryFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.WebAsyncTask;
import springfox.documentation.annotations.ApiIgnore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * @author akhawar
 */

@RestController
@RequestMapping(PoAndInventoryTrackerResource.RESOURCE_PATH)
public class PoAndInventoryTrackerResource {

	public static final String RESOURCE_PATH = ReportResource.RESOURCE_PATH + "/po";

	@Autowired
	private PoAndInventoryDashboardService service;

    @Autowired
    private POMetricService poMetricService;

    @Autowired
    private POMetricResourceMapper poMetricResourceMapper;

    @Autowired
    private ComparisonResourceMapper mapper;

	@Autowired
	private PoIssuesResourceMapper poIssuesResourceMapper;

	@Autowired
	private PoGridResourceMapper poGridResourceMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.PoAndInventoryTrackerResource.export.timeUnits: MINUTES}")
	private TimeUnit exportWebAsynchTimeUnits;

	@Value("${webAsynchTask.PoAndInventoryTrackerResource.export.timeout: 10}")
	private Long exportWebAsynchTimeout;

	@RequestMapping(value = "/codes", method = RequestMethod.POST)
	public ResponseEntity<?> getVendorCodes(@RequestBody PoAndInventoryFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		return new ResponseEntity<>(service.getDistinctVendorCodes(filter), HttpStatus.OK);
	}

	@RequestMapping(value = "/date/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getDataDates(@PathVariable Long businessUnitId,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		return new ResponseEntity<>(service.getDataDates(businessUnitId), HttpStatus.OK);
	}

	@SuppressWarnings("unchecked")
	@RequestMapping(value = "/all", method = RequestMethod.POST)
	public ResponseEntity<?> getAllWidgets(@RequestBody PoAndInventoryFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Map<String, Object> dataMap = service.getWidgetData(filter);

		ComparisonModel acceptedOrders = (ComparisonModel) dataMap.get("acceptedOrders");
		ComparisonResourceModel acceptedOrdersResourceModel = mapper.toResourceModel(acceptedOrders);
		dataMap.replace("acceptedOrders", acceptedOrdersResourceModel);

		ComparisonModel submittedOrders = (ComparisonModel) dataMap.get("submittedOrders");
		ComparisonResourceModel submittedOrdersResourceModel = mapper.toResourceModel(submittedOrders);
		dataMap.replace("submittedOrders", submittedOrdersResourceModel);

		ComparisonModel cutRate = (ComparisonModel) dataMap.get("cutRate");
		ComparisonResourceModel cutRateResourceModel = mapper.toResourceModel(cutRate);
		dataMap.replace("cutRate", cutRateResourceModel);

        List<ComparisonModel> wowYoy = (List<ComparisonModel>) dataMap.get("wowMom");
        List<ComparisonResourceModel> wowYoyListResourceModel = mapper.toResourceModels(wowYoy);
        dataMap.replace("wowMom", wowYoyListResourceModel);
        
        ComparisonModel poQuantities = (ComparisonModel) dataMap.get("poQuantities");
        ComparisonResourceModel poQuantitiesResourceModel = mapper.toResourceModel(poQuantities);
        dataMap.replace("poQuantities", poQuantitiesResourceModel);

		return new ResponseEntity<>(dataMap, HttpStatus.OK);
	}

	/**
	 * Return a PaginatedList of AsinPoTrackerResourceModel based on provided
	 * filter/paging attributes.
	 *
	 * Endpoint: catalog/report/po/grid Method: POST Request Body:
	 * PoAndInventoryFilter Response: PaginationList<AsinPoTrackerResourceModel>
	 */
	@RequestMapping(value = "/grid", method = RequestMethod.POST)
	public ResponseEntity<?> getGridData(@RequestBody PoAndInventoryFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		PaginationList<PoGridModel> paginatedModels = service.getGridDataByFilter(filter);

		PaginationList<PoGridResourceModel> paginationList = new PaginationList<>();

		paginationList.setItems(poGridResourceMapper.toResourceModels(paginatedModels.getItems()));
		paginationList.setMeta(paginatedModels.getMeta());

		return new ResponseEntity<>(paginationList, HttpStatus.OK);
	}

	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> export(@RequestBody PoAndInventoryFilter filter) {

		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = service.generateExport(filter);
			return new UploadedFileResourceModel(fileUrl);
		};

		return new WebAsyncTask<>(exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

    @RequestMapping(value = "/metrics", method = RequestMethod.GET)
    public ResponseEntity<?> getAll() {
        List<POMetricModel> models = poMetricService.findAll();
        List<String> POMetrics =new ArrayList<>();
        models.forEach(x ->
        {
            POMetrics.add(x.getMetric());
        });
        return new ResponseEntity<>(POMetrics,HttpStatus.OK);
    }

	/**
	 * Find all asins by PO Filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/issues", method = RequestMethod.POST)
	public ResponseEntity<?> getAllPoIssues(@RequestBody PoAndInventoryFilter filter,
											@ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		PoIssuesModel issues = service.findAllPoIssues(filter);
		PoIssuesResourceModel resourceModel = poIssuesResourceMapper.toResourceModel(issues);

		return new ResponseEntity<>(resourceModel, HttpStatus.OK);
	}
	
	/**
	 * Get all PO Numbers
	 *
	 * @return
	 */
	@RequestMapping(value = "/numbers", method = RequestMethod.POST)
	public ResponseEntity<?> getAllPoNumbers(@RequestBody PoAndInventoryFilter filter,
											 @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		return new ResponseEntity<>(service.getDistinctPoNumbers(filter), HttpStatus.OK);
	}

	/**
	 * Fetch info whether provided BU and client account have po api data or not
	 *
	 * @return
	 */
	@RequestMapping(value = "/data", method = RequestMethod.POST)
	public ResponseEntity<?> checkPoApiDataInfo(@RequestBody PoAndInventoryFilter filter,
												@ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		return new ResponseEntity<>(service.checkPoApiDataInfo(filter), HttpStatus.OK);
	}

}
