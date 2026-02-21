package com.flywheel.catalog.resource;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;

import com.flywheel.catalog.api.model.sov.ManufacturerSovModel;
import com.flywheel.catalog.api.service.ManufacturerSovDataService;
import com.flywheel.commons.filter.ManufacturerSovReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;

/**
 * @author aasghar
 */

@RestController
@RequestMapping(ManufacturerSovResource.RESOURCE_PATH)
public class ManufacturerSovResource {
	
	public static final String RESOURCE_PATH = ReportResource.RESOURCE_PATH + "/manufacturerSov";
	
	@Autowired
	private ManufacturerSovDataService manufacturerSovDataService;
	
	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;
	
	@Value("${webAsynchTask.SovResource.export.timeUnits: MINUTES}")
	private TimeUnit exportSovDataWebAsynchTimeUnits;

	@Value("${webAsynchTask.SovResource.export.timeout: 10}")
	private Long exportSovDataWebAsynchTimeout;
	
	@RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<?> getManufacturerSovData(@RequestBody ManufacturerSovReportFilter filter) {

    	if (filter.validateModel()) {
    		ManufacturerSovModel response = manufacturerSovDataService.getManufacturerSovDataByFilter(filter);			
			return new ResponseEntity<>(response, HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
    }
	
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> getManufacturerSovDataFileURL(@RequestBody ManufacturerSovReportFilter filter) {

		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = manufacturerSovDataService.getManufacturerSovDataFileUrl(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};
		// returning file wrapped URL
		return new WebAsyncTask<UploadedFileResourceModel>(exportSovDataWebAsynchTimeUnits.toMillis(exportSovDataWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}
	
}
