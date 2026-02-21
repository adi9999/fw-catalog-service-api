package com.flywheel.catalog.resource;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import com.flywheel.catalog.api.model.searchtrends.SearchTrendsReportDataModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.service.SearchTrendsReportService;
import com.flywheel.commons.filter.SearchTrendsReportFilter;
import org.springframework.web.context.request.async.WebAsyncTask;

/**
 * @author oharoon
 */

@RestController
@RequestMapping(SearchTrendsReportResource.RESOURCE_PATH)
public class SearchTrendsReportResource
{
	public static final String RESOURCE_PATH = ReportResource.RESOURCE_PATH + "/searchtrends";
	
	@Autowired
    private SearchTrendsReportService service;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.SearchTrendsResource.export.timeUnits: MINUTES}")
	private TimeUnit exportSearchTrendsDataWebAsynchTimeUnits;

	@Value("${webAsynchTask.SearchTrendsResource.export.timeout: 15}")
	private Long exportSearchTrendsDataWebAsynchTimeout;
	
	
	/**
     * Returns the Search Trends data against the filter attributes.
     * 
     * Request Body: SearchTrendsReportFilter
     * Response: List<SearchTrendReportModel>
     * */
	@RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<?> getSearchTrendsData(@RequestBody SearchTrendsReportFilter filter)
	{
		if(filter.validateModel()) 
		{
			PaginationList<SearchTrendsReportDataModel> results = service.getSearchTrendsData(filter, Boolean.TRUE);
			return new ResponseEntity<PaginationList<SearchTrendsReportDataModel>>(results, HttpStatus.OK);
		}
		else
		{
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}
	
	
	/**
     * Returns the filter values Search Trends dashboard.
     * 
     * Response: List<String>
     * */
	@RequestMapping(value = "/filter/countrydepartment/{businessUnitId}", method = RequestMethod.GET)
    public ResponseEntity<?> getCountryDepartmentFilterData(@PathVariable Long businessUnitId)
	{
		List<String> results = service.getCountryDepartmentFilterData(businessUnitId);
		return new ResponseEntity<>(results, HttpStatus.OK);
	}


	/**
	 * Generates export file and Returns the url
	 *
	 * Response: WebAsyncTask<UploadedFileResourceModel>
	 * */
	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<?> getSearchTrendsDataFileURL(@RequestBody SearchTrendsReportFilter filter)
	{
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = service.getSearchTrendsDataFileUrl(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(exportSearchTrendsDataWebAsynchTimeUnits
				.toMillis(exportSearchTrendsDataWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

}
