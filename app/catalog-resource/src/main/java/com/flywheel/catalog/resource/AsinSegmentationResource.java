package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeFragmentModel;
import com.flywheel.catalog.api.service.AsinSegmentationDetailService;
import com.flywheel.catalog.resource.mapper.segmentation.AsinSegmentationDetailResourceMapper;
import com.flywheel.catalog.resource.mapper.segmentation.AsinSegmentationResourceMapper;
import com.flywheel.catalog.resource.mapper.segmentation.AsinSegmentationTypeFragmentResourceMapper;
import com.flywheel.catalog.resource.model.segmentation.AllOperationSegmentationResourceModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationDetailResourceModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationListResourceModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationResourceModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationTypeFragmentResourceModel;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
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
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author akhawar
 */

@RestController
@RequestMapping(AsinSegmentationResource.RESOURCE_PATH)
public class AsinSegmentationResource {

	public static final String RESOURCE_PATH = SegmentationResource.RESOURCE_PATH + "/asin";

	@Autowired
	private AsinSegmentationDetailService asinSegmentationDetailService;

	@Autowired
	private AsinSegmentationResourceMapper asinSegmentationMapper;

	@Autowired
	private AsinSegmentationDetailResourceMapper asinSegmentationDetailMapper;

	@Autowired
	private AsinSegmentationTypeFragmentResourceMapper fragmentResourceMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.AsinSegmentationResource.exportAsinSegmentation.timeUnits: MINUTES}")
	private TimeUnit exportAsinSegmentationWebAsynchTimeUnits;

	@Value("${webAsynchTask.AsinSegmentationResource.exportAsinSegmentation.timeout: 15}")
	private Long exportAsinSegmentationWebAsynchTimeout;

	@Value("${webAsynchTask.AsinSegmentationResource.importAsinSegmentation.timeUnits: MINUTES}")
	private TimeUnit importAsinSegmentationWebAsynchTimeUnits;

	@Value("${webAsynchTask.AsinSegmentationResource.importAsinSegmentation.timeout: 15}")
	private Long importAsinSegmentationWebAsynchTimeout;

	/**
	 * Updates Asin Segmentation by filter
	 *
	 * @param allOperationSegmentationResourceModel
	 * @return ResponseEntity<>
	 */
	@RequestMapping(value = "/update/all", method = RequestMethod.POST)
	public ResponseEntity<?> updateAllByFilter(
			@RequestBody AllOperationSegmentationResourceModel<AsinSegmentationFilter> allOperationSegmentationResourceModel,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(
				allOperationSegmentationResourceModel.getSegmentationFilter().getBusinessUnitId());
		asinSegmentationDetailService.updateAllByFilter(allOperationSegmentationResourceModel.getSegmentationFilter(),
				allOperationSegmentationResourceModel.getSegmentationTypeValues() == null ? null
						: allOperationSegmentationResourceModel.getSegmentationTypeValues().stream()
								.map(x -> Pair.of(x.getSegmentationTypeId(), x.getSegmentationValueId()))
								.collect(Collectors.toList()),
				allOperationSegmentationResourceModel.getActive(), allOperationSegmentationResourceModel.getCost(),
				userDetails.getUserId());

		return new ResponseEntity<>(HttpStatus.OK);
	}

	/**
	 * Retrieves all asin segmentation records based on provided filter and paging
	 * attributes
	 *
	 * @param filter
	 * @return ResponseEntity<PaginationList<AsinSegmentationResourceModel>>
	 */
	@RequestMapping(value = "/all", method = RequestMethod.POST)
	public ResponseEntity<?> getAllByFilter(@RequestBody AsinSegmentationFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		PaginationList<AsinSegmentationModel> models = asinSegmentationDetailService.findAll(filter);
		List<AsinSegmentationResourceModel> asinSegmentationResourceModels = asinSegmentationMapper
				.toResourceModels(models.getItems());

		PaginationList<AsinSegmentationResourceModel> resourceModels = new PaginationList<>();
		resourceModels.setItems(AsinSegmentationListResourceModel.build(asinSegmentationResourceModels)
				.getAsinSegmentationResourceList());
		resourceModels.setMeta(models.getMeta());

		return new ResponseEntity<>(resourceModels, HttpStatus.OK);
	}

	/**
	 * Exports all asin segmentation data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportAsinSegmentation(@RequestBody AsinSegmentationFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = asinSegmentationDetailService.exportAsinSegmentation(filter);
			if (StringUtils.contains(fileUrl, "/asin-segmentation/export")) {
				return new UploadedFileResourceModel(fileUrl);
			}
			return new UploadedFileResourceModel(StringUtils.EMPTY, fileUrl);
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportAsinSegmentationWebAsynchTimeUnits.toMillis(exportAsinSegmentationWebAsynchTimeout),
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
	public WebAsyncTask<String> importAsinSegmentation(@RequestParam("file") MultipartFile file,
			@PathVariable Long businessUnitId, @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		Callable<String> callable = () -> {
			try (InputStream in = file.getInputStream()) {
				String fileUrl = asinSegmentationDetailService.importAsinSegmentation(in, businessUnitId,
						userDetails.getUserId());
				return fileUrl;
			}
		};

		return new WebAsyncTask<String>(
				importAsinSegmentationWebAsynchTimeUnits.toMillis(importAsinSegmentationWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Imports asin segmentation meta data provided in CSV file
	 *
	 * @param file
	 * @param businessUnitId
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value = "/import/meta/data/{businessUnitId}", method = RequestMethod.POST)
	public WebAsyncTask<String> importAsinSegmentationMetaData(@RequestParam("file") MultipartFile file,
			@PathVariable Long businessUnitId, @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		Callable<String> callable = () -> {

			String output = asinSegmentationDetailService.importAsinSegmentationMetaData(file, businessUnitId,
					userDetails.getUserId());
			return output;

		};

		return new WebAsyncTask<String>(
				importAsinSegmentationWebAsynchTimeUnits.toMillis(importAsinSegmentationWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Exports all asin segmentation metadata to CSV file based on provided business
	 * unit id
	 *
	 * @param businessUnitId
	 * @return
	 */
	@RequestMapping(value = "/export/meta/data/{businessUnitId}", method = RequestMethod.GET)
	public WebAsyncTask<UploadedFileResourceModel> exportAsinSegmentation(@PathVariable Long businessUnitId,
																		  @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = asinSegmentationDetailService.exportAsinSegmentationMetaData(businessUnitId);
			if (StringUtils.contains(fileUrl, "/asin-segmentation-meta-data/export")) {
				return new UploadedFileResourceModel(fileUrl);
			}
			return new UploadedFileResourceModel(StringUtils.EMPTY, fileUrl);
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportAsinSegmentationWebAsynchTimeUnits.toMillis(exportAsinSegmentationWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Creates or updates segmentation detail for Grid check boxes for Priority ASIN
	 * and Obsolete ASIN
	 *
	 * @param asinSegmentationDetailResourceModel
	 * @return
	 */
	@RequestMapping(value = "/update/mark", method = RequestMethod.POST)
	public ResponseEntity<?> markToggle(
			@RequestBody AsinSegmentationDetailResourceModel asinSegmentationDetailResourceModel,
			@ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		AsinSegmentationDetailModel model = asinSegmentationDetailService.markToggle(
				asinSegmentationDetailResourceModel.getId(),
				asinSegmentationDetailResourceModel.getAsinSegmentationValueId(),
				asinSegmentationDetailResourceModel.getAsinId(), asinSegmentationDetailResourceModel.getActive(),
				userDetails.getUserId());

		return new ResponseEntity<>(asinSegmentationDetailMapper.toResourceModel(model), HttpStatus.OK);
	}

	@RequestMapping(value = "/filter/unsegmented/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getTypeToUnsegmentedFlagMap(@PathVariable Long businessUnitId,
														 @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		List<AsinSegmentationTypeFragmentModel> models = asinSegmentationDetailService
				.getTypeToUnsegmentedFlagMap(businessUnitId);

		List<AsinSegmentationTypeFragmentResourceModel> resourceModels = fragmentResourceMapper
				.toResourceModels(models);

		return new ResponseEntity<>(resourceModels, HttpStatus.OK);
	}


	/**
	 * Get list of all default asin segmentation types with a boolean intimating
	 * whether there are unsegmented asins against it across provided business units
	 * 
	 * @return
	 */
	@RequestMapping(value = "/filter/unsegmented/aggbus", method = RequestMethod.GET)
	public ResponseEntity<?> getUnsegmentedAsinStatusPerType() {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		List<AsinSegmentationTypeFragmentModel> statusPerType = asinSegmentationDetailService
				.getUnsegmentedAsinStatusPerType(aggBUIds);

		List<AsinSegmentationTypeFragmentResourceModel> resourceModels = fragmentResourceMapper
				.toResourceModels(statusPerType);
		return new ResponseEntity<>(resourceModels, HttpStatus.OK);
	}
}