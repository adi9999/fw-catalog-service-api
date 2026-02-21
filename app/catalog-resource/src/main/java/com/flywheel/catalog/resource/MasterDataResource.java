package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.masterdata.*;
import com.flywheel.catalog.api.model.sync.OwnedItemDiscoveryMessage;
import com.flywheel.catalog.api.model.sync.Topic;
import com.flywheel.catalog.api.model.sync.WrappedMessage;
import com.flywheel.catalog.api.service.MasterDataService;
import com.flywheel.catalog.resource.mapper.masterdata.MasterDataAsinLogResourceMapper;
import com.flywheel.catalog.resource.mapper.masterdata.MasterDataFileLogsResourceMapper;
import com.flywheel.catalog.resource.mapper.masterdata.MasterDataResourceMapper;
import com.flywheel.catalog.resource.mapper.masterdata.MasterDataSegmentationResourceMapper;
import com.flywheel.catalog.resource.model.masterdata.MasterDataAsinLogResourceModel;
import com.flywheel.catalog.resource.model.masterdata.MasterDataRequestResourceModel;
import com.flywheel.catalog.resource.model.masterdata.MasterDataResourceModel;
import com.flywheel.catalog.resource.model.segmentation.masterdata.MasterDataFileLogsResourceModel;
import com.flywheel.catalog.resource.model.segmentation.masterdata.MasterDataSegmentationListResourceModel;
import com.flywheel.catalog.resource.model.segmentation.masterdata.MasterDataSegmentationResourceModel;
import com.flywheel.catalog.api.service.CatalogSyncConsumerService;
import com.flywheel.catalog.api.model.sync.OwnedItemChangeMessage;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelBusinessException;
import com.flywheel.commons.filter.MasterDataFilter;
import com.flywheel.commons.filter.MasterDataVcInformationFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * @author z.shahid
 */

@RestController
@RequestMapping(MasterDataResource.RESOURCE_PATH)
public class MasterDataResource {

	public static final String RESOURCE_PATH = "/master/data";

	@Autowired
	private MasterDataService masterDataService;

	@Autowired
	private MasterDataResourceMapper masterDataResourceMapper;

	@Autowired
	private MasterDataSegmentationResourceMapper masterDataSegmentationResourceMapper;

	@Autowired
	private MasterDataFileLogsResourceMapper masterDataFileLogsResourceMapper;
	
	@Autowired
	private MasterDataAsinLogResourceMapper masterDataAsinLogResourceMapper;

	@Autowired
	private CatalogSyncConsumerService ownedItemConsumerService;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.MasterDataResource.export.timeUnits: MINUTES}")
	private TimeUnit exportWebAsynchTimeUnits;

	@Value("${webAsynchTask.MasterDataResource.export.timeout: 15}")
	private Long exportWebAsynchTimeout;

	@Value("${webAsynchTask.MasterDataResource.import.timeUnits: MINUTES}")
	private TimeUnit importWebAsynchTimeUnits;

	@Value("${webAsynchTask.MasterDataResource.import.timeout: 15}")
	private Long importWebAsynchTimeout;


	@RequestMapping(value = "/test", method =  RequestMethod.POST)
	public ResponseEntity<?> testSync(@RequestBody List<WrappedMessage<OwnedItemChangeMessage>> ownedItemChangeMessages) {

		ownedItemConsumerService.processCatalogChanges(ownedItemChangeMessages);

		return new ResponseEntity<>(HttpStatus.OK);
	}

	@RequestMapping(value = "/all", method = RequestMethod.POST)
	public ResponseEntity<?> getMasterData(@RequestBody MasterDataFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		PaginationList<MasterDataSegmentationModel> models = masterDataService.findAll(filter);
		List<MasterDataSegmentationResourceModel> asinSegmentationResourceModels = masterDataSegmentationResourceMapper
				.toResourceModels(models.getItems());

		PaginationList<MasterDataSegmentationResourceModel> resourceModels = new PaginationList<>();
		resourceModels.setItems(MasterDataSegmentationListResourceModel.build(asinSegmentationResourceModels)
				.getAsinSegmentationResourceList());
		resourceModels.setMeta(models.getMeta());

		return new ResponseEntity<>(resourceModels, HttpStatus.OK);
	}

	@RequestMapping(value = "/asin/{asinId}", method = RequestMethod.GET)
	public ResponseEntity<?> getMasterDataByAsinId(@PathVariable Long asinId) {


		MasterDataModel model = masterDataService.getMasterDataByAsinId(asinId);
		MasterDataResourceModel resourceModel = masterDataResourceMapper
				.toResourceModel(model);

		return new ResponseEntity<>(resourceModel, HttpStatus.OK);
	}
	
	@RequestMapping(value = "/update", method = RequestMethod.PUT)
	public ResponseEntity<?> updateByFilter(@RequestBody MasterDataFilter filter,
											@ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		masterDataService.updateByFilter(filter, userDetails.getUserId());

		return new ResponseEntity<>(HttpStatus.OK);
	}

	@RequestMapping(value = "/updateTime/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> fetchLastUpdateTime(@PathVariable Long businessUnitId) {
		String lastUpdate = masterDataService.fetchLastUpdateTime(businessUnitId);
		Map<String, String> results = new HashMap<>();
		results.put("lastUpdatedDate",lastUpdate);
		return new ResponseEntity<>(results, HttpStatus.OK);
	}


	@RequestMapping(value = "/history/files/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> fetchMasterDataHistoryFiles(@PathVariable Long businessUnitId) {
		List<MasterDataFileLogsModel> masterDataHistoryFiles = masterDataService.fetchMasterDataHistoryFiles(businessUnitId);
		List<MasterDataFileLogsResourceModel> masterDataFileLogsResourceModelList = masterDataFileLogsResourceMapper.toResourceModels(masterDataHistoryFiles);
		return new ResponseEntity<>(masterDataFileLogsResourceModelList, HttpStatus.OK);
	}
	/**
	 * Generates an export file based on the provided filter and returns the URL.
	 *
	 * Endpoint: catalog/master/data/export
	 * Method: POST
	 * Request Body: MasterDataFilter
	 * Response: UploadedFileURL
	 * */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> export(@RequestBody MasterDataFilter filter,
														  @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		Callable<UploadedFileResourceModel> callable = () -> {
			String fileUrl = masterDataService.exportMasterData(filter);
			return new UploadedFileResourceModel(fileUrl);
		};

		return new WebAsyncTask<>(
				exportWebAsynchTimeUnits.toMillis(exportWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
}
	
	@RequestMapping(value = "/history/asin", method = RequestMethod.POST)
	public ResponseEntity<?> fetchMasterDataAsinHistory(@RequestBody MasterDataRequestResourceModel request) {
		List<MasterDataAsinLogModel> masterDataAsinHistory= masterDataService.fetchMasterDataAsinHistory(request.getBusinessUnitId(), request.getAsinIds());
		List<MasterDataAsinLogResourceModel> masterDataAsinLogResourceModelList = masterDataAsinLogResourceMapper.toResourceModels(masterDataAsinHistory);
		return new ResponseEntity<>(masterDataAsinLogResourceModelList, HttpStatus.OK);

	}

	/**
	 * Imports asin segmentation data provided in CSV file
	 *
	 * @param file
	 * @param generateCase
	 * @param businessUnitId
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value = "/uploadVariation/{businessUnitId}", method = RequestMethod.POST)
	public WebAsyncTask<String> uploadVariationSheet(@RequestParam("file") MultipartFile file,
													 @RequestParam("generateCase") Boolean generateCase,
													 @PathVariable Long businessUnitId,
													 @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails)
			throws IOException {

		userDetails.validateBusinessUnit(businessUnitId);
		Callable<String> callable = () -> {
			String fileUrl = masterDataService.importVariationData(file.getInputStream(), file.getOriginalFilename(), businessUnitId,
					userDetails.getUserId(), generateCase);
			return fileUrl;
		};

		return new WebAsyncTask<String>(
				importWebAsynchTimeUnits.toMillis(importWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Imports asin segmentation data provided in CSV file
	 *
	 * @param file
	 * @param businessUnitId
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value = "/import/{businessUnitId}", method = RequestMethod.POST)
	public WebAsyncTask<String> importPoGoldenData(@RequestParam("file") MultipartFile file,
												   @PathVariable Long businessUnitId,
												   @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails)
			throws IOException {

		userDetails.validateBusinessUnit(businessUnitId);
		Callable<String> callable = () -> {
			String fileUrl = masterDataService.importMasterData(file.getInputStream(), businessUnitId,
					userDetails.getUserId());
			return fileUrl;
		};

		return new WebAsyncTask<String>(
				importWebAsynchTimeUnits.toMillis(importWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	@RequestMapping(value = "/profitability/status/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getProfitabilityStatus(@PathVariable Long businessUnitId)
	{
		List<Long> allowedBusinessUnits = TransactionContextFilter.getUserContext().getValidatedBusinessUnitIds();
		if (allowedBusinessUnits == null || allowedBusinessUnits.isEmpty()) {
			final String msg = "User did not specify any business unit ID, filtering by business unit is required for this data type.";
			throw new FlywheelBusinessException(HttpStatus.UNAUTHORIZED, ErrorCode.DAAS_EXPORT_FAILED, msg);
		}

		Boolean status = false;
		if(allowedBusinessUnits.contains(businessUnitId)) {
			status = masterDataService.getProfitabilityStatusByBU(businessUnitId);
		}
		return new ResponseEntity<>(status,HttpStatus.OK);
	}

	@RequestMapping(value = "/profitability/status/aggbus", method = RequestMethod.GET)
	public ResponseEntity<?> getProfitabilityStatusAggBUs()
	{

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		if (aggBUIds == null || aggBUIds.isEmpty()) {
			final String msg = "User did not specify any business unit ID, filtering by business unit is required for this data type.";
			throw new FlywheelBusinessException(HttpStatus.UNAUTHORIZED, ErrorCode.DAAS_EXPORT_FAILED, msg);
		}

		Boolean status = false;
		status = masterDataService.getProfitabilityStatusByAggBUs(aggBUIds);
		return new ResponseEntity<>(status,HttpStatus.OK);
	}

	@RequestMapping(value = "businessUnitId/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getVcAccountData(@PathVariable Long businessUnitId,
											  @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		List<MasterDataVcClientAccountInformationModel> model = masterDataService.getVcAccountData(businessUnitId);

		return new ResponseEntity<>(model, HttpStatus.OK);
	}

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public ResponseEntity<?> updateVcClientAccountInformation(@RequestBody MasterDataVcInformationFilter filter,
															  @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		masterDataService.updateVcClientAccountInformation(filter,userDetails.getUserId());
		return new ResponseEntity<>(HttpStatus.OK);
	}

}