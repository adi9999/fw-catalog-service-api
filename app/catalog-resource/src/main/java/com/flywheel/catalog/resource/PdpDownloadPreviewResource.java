package com.flywheel.catalog.resource;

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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.api.model.pdp.PdpDownloadPreviewModel;
import com.flywheel.catalog.api.service.PdpColumnService;
import com.flywheel.catalog.api.service.PdpDownloadPreviewService;
import com.flywheel.catalog.resource.mapper.pdp.PdpColumnResourceMapper;
import com.flywheel.catalog.resource.mapper.pdp.PdpDownloadPreviewResourceMapper;
import com.flywheel.catalog.resource.model.pdp.PdpColumnResourceModel;
import com.flywheel.catalog.resource.model.pdp.PdpDownloadPreviewResourceModel;
import com.flywheel.commons.filter.PdpFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author z.shahid
 *
 */

@RestController
@RequestMapping(PdpDownloadPreviewResource.RESOURCE_PATH)
public class PdpDownloadPreviewResource {

	public static final String RESOURCE_PATH = "/pdp";

	@Autowired
	private PdpColumnService pdpColumnService;

	@Autowired
	private PdpDownloadPreviewService pdpDownloadPreviewService;

	@Autowired
	private PdpColumnResourceMapper pdpColumnResourceMapper;

	@Autowired
	private PdpDownloadPreviewResourceMapper pdpDownloadPreviewResourceMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.PdpDownloadPreviewResource.exportPdpDownloadPreviewDataByfilter.timeUnits: MINUTES}")
	private TimeUnit exportPdpDownloadPreviewDataByfilterWebAsynchTimeUnits;

	@Value("${webAsynchTask.PdpDownloadPreviewResource.exportPdpDownloadPreviewDataByfilter.timeout: 10}")
	private Long exportPdpDownloadPreviewDataByfilterWebAsynchTimeout;

	/**
	 * Retrieves all records for pdp view table based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/downlod/preview", method = RequestMethod.POST)
	public ResponseEntity<?> getPdpDownloadPreviewDataByFilter(@RequestBody PdpFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<PdpDownloadPreviewModel> models = pdpDownloadPreviewService.getPdpDownloadRecords(filter);

		List<PdpDownloadPreviewResourceModel> resourceModels = pdpDownloadPreviewResourceMapper
				.toResourcemodels(models);

		return new ResponseEntity<List<PdpDownloadPreviewResourceModel>>(resourceModels, HttpStatus.OK);
	}

	/**
	 * Exports all records for pdp view table based on provided filter attributes to
	 * csv file
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/downlod/preview/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportPdpDownloadPreviewDataByfilter(@RequestBody PdpFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = pdpDownloadPreviewService.ExportPdpDownloadPreviewRecords(filter);

			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));

		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportPdpDownloadPreviewDataByfilterWebAsynchTimeUnits.toMillis(exportPdpDownloadPreviewDataByfilterWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Retrieves all records in T_PDP_COLUMN table
	 * 
	 * @return
	 */
	@RequestMapping(value = "/columns", method = RequestMethod.GET)
	public ResponseEntity<?> getAll() {
		List<PdpColumnModel> models = pdpColumnService.findAll();

		List<PdpColumnResourceModel> resourceModels = pdpColumnResourceMapper.toResourcemodels(models);

		return new ResponseEntity<List<PdpColumnResourceModel>>(resourceModels, HttpStatus.OK);
	}
}
