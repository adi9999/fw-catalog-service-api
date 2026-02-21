package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.brandgrouping.BusinessUnitBrandColorModel;
import com.flywheel.catalog.api.model.brandgrouping.SearchQueryBrandGroupModel;
import com.flywheel.catalog.api.model.sov.*;
import com.flywheel.catalog.api.service.SovDataService;
import com.flywheel.catalog.api.service.SovDataServiceFactory;
import com.flywheel.catalog.resource.mapper.sov.*;
import com.flywheel.catalog.resource.model.sov.*;
import com.flywheel.commons.datatype.Retailer;
import com.flywheel.commons.filter.BusinessUnitBrandColorFilter;
import com.flywheel.commons.filter.SovBrandGroupingFilter;
import com.flywheel.commons.filter.SovReportFilter;
import com.flywheel.commons.filter.UngroupedBrandsFilter;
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

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * @author akhawar
 */
@RestController
@RequestMapping(SovResource.RESOURCE_PATH)
public class SovResource {

    public static final String RESOURCE_PATH = ReportResource.RESOURCE_PATH + "/sov";

	@Autowired
	private SovDataServiceFactory sovDataServiceFactory;

    @Autowired
    private SovResponseResourceMapper sovResponseResourceMapper;

    @Autowired
	private PlacementsResourceMapper placementsMapper;

	@Autowired
	private UngroupedBrandsResourceMapper ungroupedBrandsMapper;

	@Autowired
	private SearchQueryBrandGroupResourceMapper searchQueryBrandGroupResourceMapper;

	@Autowired
	private BusinessUnitBrandColorResourceMapper businessUnitBrandColorResourceMapper;

	@Autowired
	private SfrDateRangeResourceMapper sfrDateRangeResourceMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;
	
	@Value("${webAsynchTask.SovResource.export.timeUnits: MINUTES}")
	private TimeUnit exportSovDataWebAsynchTimeUnits;

	@Value("${webAsynchTask.SovResource.export.timeout: 15}")
	private Long exportSovDataWebAsynchTimeout;

    /**
     * Returns the brand SOV data against the filter attributes.
     *
     * Endpoint: catalog/report/sov/brand
     * Method: POST
     * Request Body: SovReportFilter
     * Response: Map<String, SovResourceModel>
     * */
    @RequestMapping(value = "/brand", method = RequestMethod.POST)
    public ResponseEntity<?> getBrandSovData(@RequestBody SovReportFilter filter) {

		SovDataService sovDataService = sovDataServiceFactory.getService(filter.getRetailerName());

    	if(filter.validateModel()) {
    		if(filter.getRetailerName()!=null & !filter.getRetailerName().isEmpty())
			{
				filter.setRetailer(filter.getRetailerName());
			}
    		switch (filter.getReportType()) {
				case NON_WEIGHTED:
					final SovResponseModel nonWeighted = sovDataService.getSovDataByFilter(filter);

					SovResponseResourceModel sovResponseResourceModel = sovResponseResourceMapper.toResourceModel(nonWeighted);
					if(filter.getZipCode()!= null) {
						sovResponseResourceModel.setZipCode(filter.getZipCode());
					}
					if(filter.getFulFillmentType() !=null) {
						sovResponseResourceModel.setFulFillmentType(filter.getFulFillmentType());
					}
					return new ResponseEntity<>(sovResponseResourceModel, HttpStatus.OK);

				case WEIGHTED:
					final SovResponseModel weighted = sovDataService.getWeightedSovDataByFilter(filter);
					return new ResponseEntity<>(sovResponseResourceMapper.toResourceModel(weighted), HttpStatus.OK);

				default:
					return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
			}
		} else {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
    }
    
    /**
     * Returns url of csv file containing brand SOV data against the filter attributes.
     *
     * Endpoint: catalog/report/sov/brand/export
     * Method: POST
     * Request Body: SovReportFilter
     * Response: String
     * */
	@RequestMapping(value = "/brand/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> getBrandSovDataFileURL(@RequestBody SovReportFilter filter) {

		Callable<UploadedFileResourceModel> callable = () -> {

			if(filter.getRetailerName()!=null & !filter.getRetailerName().isEmpty())
			{
				filter.setRetailer(filter.getRetailerName());
			}

			SovDataService sovDataService = sovDataServiceFactory.getService(filter.getRetailerName());

			String fileUrl = sovDataService.getBrandSovDataFileUrl(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};
		// returning file wrapped url
		return new WebAsyncTask<>(exportSovDataWebAsynchTimeUnits.toMillis(exportSovDataWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Returns url of csv file containing Weighted brand SOV tabular data for SFR and Weights against the
	 * filter attributes.
	 *
	 * Endpoint: catalog/report/sov/brand/export/table
	 * Method: POST
	 * Request Body: SovReportFilter
	 * Response: String
	 * */
	@RequestMapping(value = "/brand/export/table", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> getTabularBrandSovDataFileURL(@RequestBody SovReportFilter filter) {

		Callable<UploadedFileResourceModel> callable = () -> {

			if(filter.getRetailerName()!=null & !filter.getRetailerName().isEmpty())
			{
				filter.setRetailer(filter.getRetailerName());
			}

			SovDataService sovDataService = sovDataServiceFactory.getService(filter.getRetailerName());

			String fileUrl = sovDataService.getBrandSovTabularDataFileUrl(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};
		// returning file wrapped url
		return new WebAsyncTask<>(exportSovDataWebAsynchTimeUnits.toMillis(exportSovDataWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

    /**
     * Returns url of csv file containing asin SOV data against the filter attributes.
     *
     * Endpoint: catalog/report/sov/asin/export
     * Method: POST
     * Request Body: SovReportFilter
     * Response: String
     * */
	@RequestMapping(value = "/asin/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> getAsinSovDataFileURL(@RequestBody SovReportFilter filter) {

		Callable<UploadedFileResourceModel> callable = () -> {

			if(filter.getRetailerName()!=null & !filter.getRetailerName().isEmpty())
			{
				filter.setRetailer(filter.getRetailerName());
			}

			SovDataService sovDataService = sovDataServiceFactory.getService(filter.getRetailerName());

			String fileUrl = sovDataService.getAsinSovDataFileUrl(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<>(exportSovDataWebAsynchTimeUnits.toMillis(exportSovDataWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	@RequestMapping(value = "/sfr/{retailer}/{region}", method = RequestMethod.GET)
	public ResponseEntity<?> getSfrDateRanges(@PathVariable Retailer retailer, @PathVariable String region) {
		SovDataService service =
				sovDataServiceFactory.getService(retailer);

		List<SfrDateRangeModel> sfrDateRangeModels =
				service.getSfrDateRanges(region);

		List<SfrDateRangeResourceModel> resourceModels =
				sfrDateRangeResourceMapper.toResourceModels(sfrDateRangeModels);

		return new ResponseEntity<>(resourceModels, HttpStatus.OK);
	}

	@RequestMapping(value = "/placements", method = RequestMethod.GET)
	public ResponseEntity<?> getPlacements() {

		SovDataService sovDataService = sovDataServiceFactory.getService(Retailer.AMAZON);

		List<SovPlacementModel> models = sovDataService.getPlacements();
		List<PlacementResourceModel> resourceModels = placementsMapper.toResourceModels(models);
		if(resourceModels!=null)
			return new ResponseEntity<>(resourceModels, HttpStatus.OK);
		else
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}

	@RequestMapping(value = "/ungrouped/brands", method = RequestMethod.POST)
	public ResponseEntity<?> getUngroupedBrands(@RequestBody UngroupedBrandsFilter filter) {

		SovDataService sovDataService = sovDataServiceFactory.getService(Retailer.AMAZON);

		List<UngroupedBrandsModel> models = sovDataService.getUnGroupedBrands(filter);
		List<UngroupedBrandsResourceModel> resourceModels = ungroupedBrandsMapper.toResourceModels(models);
		if(resourceModels!=null)
			return new ResponseEntity<>(resourceModels, HttpStatus.OK);
		else
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}

	@RequestMapping(value = "/create/group", method = RequestMethod.POST)
	public ResponseEntity<?> createBrandGroup(@RequestBody SovBrandGroupingFilter filter, @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) throws Exception {

		SovDataService sovDataService = sovDataServiceFactory.getService(Retailer.AMAZON);

		SearchQueryBrandGroupModel model = sovDataService.createBrandGroup(filter, userDetails.getUserId());
		SearchQueryBrandGroupResourceModel resourceModel = searchQueryBrandGroupResourceMapper.toResourceModel(model);
		if(resourceModel!=null)
			return new ResponseEntity<>(resourceModel, HttpStatus.OK);
		else
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}

	@RequestMapping(value = "/update/group", method = RequestMethod.PUT)
	public ResponseEntity<?> updateBrandGroup(@RequestBody SovBrandGroupingFilter filter, @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails)
			throws Exception {

		SovDataService sovDataService = sovDataServiceFactory.getService(Retailer.AMAZON);

		SearchQueryBrandGroupModel model = sovDataService.updateBrandGroup(filter, userDetails.getUserId());
		SearchQueryBrandGroupResourceModel resourceModel = searchQueryBrandGroupResourceMapper.toResourceModel(model);
		if(resourceModel!=null)
			return new ResponseEntity<>(resourceModel, HttpStatus.OK);
		else
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}

	/**
	 * Deletes Brand Group by its id
	 *
	 * @param id
	 * @return
	 */
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public ResponseEntity<?> deleteBrandGroup(@PathVariable Long id) throws Exception {

		SovDataService sovDataService = sovDataServiceFactory.getService(Retailer.AMAZON);

		boolean isDeleted = sovDataService.deleteBrandGroup(id);
		if(!isDeleted)
			throw new Exception("Failed to delete");
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@RequestMapping(value = "/create/bu/brandColor", method = RequestMethod.POST)
	public ResponseEntity<?> createBusinessUnitBrandColor(@RequestBody BusinessUnitBrandColorFilter filter, @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) throws Exception {

		SovDataService sovDataService = sovDataServiceFactory.getService(Retailer.AMAZON);

		BusinessUnitBrandColorModel model = sovDataService.createBUBrandColor(filter, userDetails.getUserId());
		BusinessUnitBrandColorResourceModel resourceModel = businessUnitBrandColorResourceMapper.toResourceModel(model);
		if(resourceModel!=null)
			return new ResponseEntity<>(resourceModel, HttpStatus.OK);
		else
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}


	/**
	 * Returns the brand SOV data against the filter attributes.
	 *
	 * Endpoint: catalog/report/sov/brand
	 * Method: POST
	 * Request Body: SovReportFilter
	 * Response: Map<String, SovResourceModel>
	 * */
	@RequestMapping(value = "/asin", method = RequestMethod.POST)
	public ResponseEntity<?> getASINSovData(@RequestBody SovReportFilter filter) {
		if(filter.validateModel()) {
			if(filter.getRetailerName()!=null & !filter.getRetailerName().isEmpty())
			{
				filter.setRetailer(filter.getRetailerName());
			}

			SovDataService sovDataService = sovDataServiceFactory.getService(filter.getRetailerName());

			switch (filter.getReportType()) {
				case NON_WEIGHTED:
					final SovAsinShareResponseModel nonWeighted = sovDataService.getAsinSovDataByFilterWithAsinShare(filter);

					SovResponseResourceModel sovResponseResourceModel = sovResponseResourceMapper.toResourceModelAsinShare(nonWeighted);
					if(filter.getZipCode()!= null) {
						sovResponseResourceModel.setZipCode(filter.getZipCode());
					}
					if(filter.getFulFillmentType() !=null) {
						sovResponseResourceModel.setFulFillmentType(filter.getFulFillmentType());
					}
					return new ResponseEntity<>(sovResponseResourceModel, HttpStatus.OK);

				default:
					return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
			}
		} else {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}
}
