package com.flywheel.catalog.resource;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import com.flywheel.commons.filter.SovReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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

import com.flywheel.catalog.api.model.sov.ReverseSovModel;
import com.flywheel.catalog.api.service.ReverseSovService;
import com.flywheel.commons.filter.ReverseSovReportFilter;
import org.springframework.web.context.request.async.WebAsyncTask;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author oharoon
 * 
 */


@RestController
@RequestMapping(ReverseSovResource.RESOURCE_PATH)
public class ReverseSovResource
{

	public static final String RESOURCE_PATH = ReportResource.RESOURCE_PATH + "/reversesov";
	
	@Autowired
    private ReverseSovService reverseSovDataService;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.SovResource.export.timeUnits: MINUTES}")
	private TimeUnit exportSovDataWebAsynchTimeUnits;

	@Value("${webAsynchTask.SovResource.export.timeout: 15}")
	private Long exportSovDataWebAsynchTimeout;
	
	/**
     * Returns the ReverseSOV data against the filter attributes.
     * 
     * Request Body: ReverseSovReportFilter
     * Response: List<ReverseSovModel>
     * 
     * */
	
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> getReverseSovData(@RequestBody ReverseSovReportFilter filter)
	{
		if(filter.validateModel())
		{
			ReverseSovModel model = reverseSovDataService.getReverseSovDataByFilter(filter);
			return new ResponseEntity<>(model, HttpStatus.OK);
		}
		else
		{
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}
	
	
	/**
     * Returns Brand Filter data against the given BU ID.
     * 
     * Request Body: N/A
     * Response: List<String>
     * 
     * */
	
	@RequestMapping(value = "filter/brands/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getBrandFilterData(@PathVariable Long businessUnitId)
	{

		if(businessUnitId != null)
		{
			List<String> brands = reverseSovDataService.getBrandFilterData(businessUnitId);
			return new ResponseEntity<>(brands, HttpStatus.OK);
		}
		else 
		{
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	/**
	 * get brands in asin segmentation
	 *
	 */
	@RequestMapping(value = "filter/segmented/brands/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getSegmentedBrands(@PathVariable Long businessUnitId, @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails)
	{
		userDetails.validateBusinessUnit(businessUnitId);
		if(businessUnitId != null)
		{
			List<String> brands = reverseSovDataService.getSegmentedBrandFilterData(businessUnitId);
			return new ResponseEntity<>(brands, HttpStatus.OK);
		}
		else
		{
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	/**
	 * Returns url of csv file containing Reverse SOV data against the filter attributes.
	 *
	 * Request Body: ReverseSovReportFilter
	 * Response: String
	 *
	 * */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> getReverseSovDataFileURL(@RequestBody ReverseSovReportFilter filter) {

		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = reverseSovDataService.getReverseSovDataFileUrl(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(exportSovDataWebAsynchTimeUnits.toMillis(exportSovDataWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}
}
