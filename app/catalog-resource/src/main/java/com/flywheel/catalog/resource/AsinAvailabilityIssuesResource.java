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

import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceModel;
import com.flywheel.catalog.api.service.AsinAvailabilityIssuesService;
import com.flywheel.catalog.resource.mapper.asinavailability.AsinAvailabilityPriceResourceMapper;
import com.flywheel.catalog.resource.model.asinavailibilty.AsinAvailabilityPriceResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author z.shahid
 *
 */

@RestController
@RequestMapping(AsinAvailabilityIssuesResource.RESOURCE_PATH)
public class AsinAvailabilityIssuesResource {

	public static final String RESOURCE_PATH = "/asin/availability/issues";

	@Autowired
	private AsinAvailabilityIssuesService service;

	@Autowired
	private AsinAvailabilityPriceResourceMapper mapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.AsinAvailabilityIssuesResource.exportAsinAvailabilityPrice.timeUnits: MINUTES}")
	private TimeUnit exportAsinAvailabilityPriceWebAsynchTimeUnits;

	@Value("${webAsynchTask.AsinAvailabilityIssuesResource.exportAsinAvailabilityPrice.timeout: 5}")
	private Long exportAsinAvailabilityPriceWebAsynchTimeout;


	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> getAsinAvailabilityPrice(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		PaginationList<AsinAvailabilityPriceModel> models = service.getAsinAvailabilityIssues(filter);

		List<AsinAvailabilityPriceResourceModel> resourceModels = mapper.toResourceModels(models.getItems());

		PaginationList<AsinAvailabilityPriceResourceModel> paginationResourceModels = new PaginationList<>();
		paginationResourceModels.setItems(resourceModels);
		paginationResourceModels.setMeta(models.getMeta());

		return new ResponseEntity<>(paginationResourceModels, HttpStatus.OK);
	}

	@RequestMapping(value = "/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportAsinAvailabilityPrice(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = service.exportAsinAvailabilityIssues(filter);

			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));

		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportAsinAvailabilityPriceWebAsynchTimeUnits.toMillis(exportAsinAvailabilityPriceWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}
}
