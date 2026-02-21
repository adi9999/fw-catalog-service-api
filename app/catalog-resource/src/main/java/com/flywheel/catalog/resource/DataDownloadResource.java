package com.flywheel.catalog.resource;

import java.util.List;
import java.util.concurrent.Callable;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;

import com.flywheel.catalog.api.model.datadownload.DataDownloadColumnModel;
import com.flywheel.catalog.api.model.datadownload.DataDownloadPreviewModel;
import com.flywheel.catalog.api.service.DataDownloadService;
import com.flywheel.catalog.resource.mapper.datadownload.DataDownloadColumnResourceMapper;
import com.flywheel.catalog.resource.mapper.datadownload.DataDownloadPreviewResourceMapper;
import com.flywheel.catalog.resource.model.datadownload.DataDownloadColumnListResourceModel;
import com.flywheel.catalog.resource.model.datadownload.DataDownloadColumnResourceModel;
import com.flywheel.catalog.resource.model.datadownload.DataDownloadPreviewListResourceModel;
import com.flywheel.catalog.resource.model.datadownload.DataDownloadPreviewResourceModel;
import com.flywheel.commons.datatype.DataDownloadType;
import com.flywheel.commons.filter.DataDownloadFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 
 * @author mhameed
 *
 */
@RestController
@RequestMapping(DataDownloadResource.RESOURCE_PATH)
public class DataDownloadResource {

	public static final String RESOURCE_PATH = "/data/download";

	@Autowired
	private DataDownloadService service;

	@Autowired
	private DataDownloadColumnResourceMapper columnMapper;

	@Autowired
	private DataDownloadPreviewResourceMapper dataMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	/**
	 * Retrieves PDP/SOV/Q&A/R&R data based on provided filter attributes
	 * 
	 * @param filter
	 * @param userDetails
	 * @return
	 */
	@RequestMapping(value = "/view", method = RequestMethod.POST)
	public ResponseEntity<DataDownloadPreviewListResourceModel> retrieveDataToView(
			@RequestBody DataDownloadFilter filter, @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<DataDownloadPreviewModel> models = service.retrieveData(filter);

		List<DataDownloadPreviewResourceModel> resourceModels = dataMapper.toResourceModels(models);
		DataDownloadPreviewListResourceModel listResourceModel = DataDownloadPreviewListResourceModel
				.build(resourceModels);

		return new ResponseEntity<DataDownloadPreviewListResourceModel>(listResourceModel, HttpStatus.OK);
	}

	/**
	 * Exports PDP/SOV/Q&A/R&R data to a CSV file based on provided filter
	 * attributes
	 * 
	 * @param filter
	 * @param userDetails
	 * @return
	 */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> retrieveDataToExport(@RequestBody DataDownloadFilter filter,
																		@ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			filter.setExportToCsv(Boolean.TRUE);
			String fileUrl = service.exportData(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};
		return new WebAsyncTask<>(Long.valueOf(1000 * 60 * 10), asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Retrieves available columns based on provided data type
	 * 
	 * @param dataType
	 * @param userDetails
	 * @return
	 */
	@RequestMapping(value = "/columns/{dataType}", method = RequestMethod.GET)
	public ResponseEntity<DataDownloadColumnListResourceModel> getAll(@PathVariable String dataType) {

		List<DataDownloadColumnModel> models = service.getAllColumns(DataDownloadType.valueOf(dataType.toUpperCase()));

		List<DataDownloadColumnResourceModel> resourceModels = columnMapper.toResourceModels(models);
		DataDownloadColumnListResourceModel listResourceModel = DataDownloadColumnListResourceModel
				.build(resourceModels);

		return new ResponseEntity<DataDownloadColumnListResourceModel>(listResourceModel, HttpStatus.OK);
	}
}
