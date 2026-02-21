package com.flywheel.catalog.resource;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.resource.mapper.pogoldendata.PoGoldenDataResourceMapper;
import com.flywheel.catalog.resource.model.pogoldendata.PoGoldenDataResourceModel;
import com.flywheel.catalog.resource.model.segmentation.pogoldendata.PoGoldenDataSegmentationListResourceModel;
import com.flywheel.catalog.resource.model.segmentation.pogoldendata.PoGoldenDataSegmentationResourceModel;

import org.springframework.beans.factory.annotation.Qualifier;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;
import org.springframework.web.multipart.MultipartFile;

import com.flywheel.catalog.api.service.PoGoldenDataService;
import com.flywheel.catalog.resource.mapper.pogoldendata.POGoldenDataSegmentationResourceMapper;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.PoGoldenDataFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author z.shahid
 */

@RestController
@RequestMapping(PoGoldenDataResource.RESOURCE_PATH)
public class PoGoldenDataResource {

	public static final String RESOURCE_PATH = "/po/golden/data";

	@Autowired
	private PoGoldenDataService poGoldenDataService;

	@Autowired
	private POGoldenDataSegmentationResourceMapper poGoldenDataSegmentationResourceMapper;

	@Autowired
	private PoGoldenDataResourceMapper mapper;
	
	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.ReportPOGoldenDataResource.export.timeUnits: MINUTES}")
	private TimeUnit exportReportPOGoldenDataWebAsynchTimeUnits;

	@Value("${webAsynchTask.ReportPOGoldenDataResource.export.timeout: 10}")
	private Long exportReportPOGoldenDataWebAsynchTimeout;
	
	@Value("${webAsynchTask.ReportPOGoldenDataResource.importPoGoldenData.timeUnits: MINUTES}")
    private TimeUnit importPoGoldenDataWebAsynchTimeUnits;

    @Value("${webAsynchTask.ReportPOGoldenDataResource.importPoGoldenData.timeout: 10}")
    private Long importPoGoldenDataWebAsynchTimeout;

	/**
	 * Retrieves all records of po golden data based on filter values
	 * 
	 * @param filter
	 * 
	 * @return
	 */

	@RequestMapping(value = "/all", method = RequestMethod.POST)
	public ResponseEntity<?> getReportDataHealth(@RequestBody PoGoldenDataFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		PaginationList<PoGoldenDataSegmentationModel> models = poGoldenDataService.findAll(filter);
		List<PoGoldenDataSegmentationResourceModel> asinSegmentationResourceModels = poGoldenDataSegmentationResourceMapper
				.toResourceModels(models.getItems());

		PaginationList<PoGoldenDataSegmentationResourceModel> resourceModels = new PaginationList<>();
		resourceModels.setItems(PoGoldenDataSegmentationListResourceModel.build(asinSegmentationResourceModels)
				.getAsinSegmentationResourceList());
		resourceModels.setMeta(models.getMeta());

		return new ResponseEntity<>(resourceModels, HttpStatus.OK);
	}
	
	@RequestMapping(value = "/update", method = RequestMethod.PUT)
	public ResponseEntity<?> updateByFilter(@RequestBody PoGoldenDataFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		poGoldenDataService.updateByFilter(filter, userDetails.getUserId());

		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	 * Exports all po golden data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportAsinSegmentation(@RequestBody PoGoldenDataFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = poGoldenDataService.exportPoGoldenData(filter);
			if (StringUtils.contains(fileUrl, "/po-golden-data/export")) {
				return new UploadedFileResourceModel(fileUrl);
			}
			return new UploadedFileResourceModel(StringUtils.EMPTY, fileUrl);
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportReportPOGoldenDataWebAsynchTimeUnits.toMillis(exportReportPOGoldenDataWebAsynchTimeout),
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
			@PathVariable Long businessUnitId, @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails)
			throws IOException {

		userDetails.validateBusinessUnit(businessUnitId);
		Callable<String> callable = () -> {
			String fileUrl = poGoldenDataService.importPoGoldenData(file.getInputStream(), businessUnitId,
					userDetails.getUserId());
			return fileUrl;
		};

		return new WebAsyncTask<String>(
				importPoGoldenDataWebAsynchTimeUnits.toMillis(importPoGoldenDataWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	@RequestMapping(value = "/asin/{asinId}", method = RequestMethod.GET)
	public ResponseEntity<?> updateByFilter(@PathVariable Long asinId) {

		PoGoldenDataModel model =poGoldenDataService.getPoGoldenDataByAsinId(asinId);
		PoGoldenDataResourceModel resourceModel = mapper.toResourceModel(model);

		return new ResponseEntity<>(resourceModel,HttpStatus.OK);
	}

}