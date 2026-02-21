/**
 * 
 */
package com.flywheel.catalog.resource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import com.flywheel.commons.datatype.HomePaginationList;
import org.apache.commons.lang3.StringUtils;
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

import com.flywheel.catalog.api.model.retailhomepage.RetailHomePageModel;
import com.flywheel.catalog.api.service.RetailHomePageService;
import com.flywheel.catalog.resource.mapper.retailhomepage.RetailHomePageResourceMapper;
import com.flywheel.catalog.resource.model.retailhomepage.RetailHomePageResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.RetailHomePageFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(RetailHomePageResource.RESOURCE_PATH)
public class RetailHomePageResource {

	public static final String RESOURCE_PATH = "/retail";

	@Autowired
	private RetailHomePageService homePageService;

	@Autowired
	private RetailHomePageResourceMapper homePageMapper;
	
	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;
	
	@Value("${webAsynchTask.RetailHomePageResource.exportRetailHomePage.timeUnits: MINUTES}")
	private TimeUnit exportRetailHomePageWebAsynchTimeUnits;
	
	@Value("${webAsynchTask.RetailHomePageResource.exportRetailHomePage.timeout: 15}")
	private Long exportRetailHomePageWebAsynchTimeout;

	/**
	 * Retrieves all retail home page records based on provided filter and paging
	 * attributes
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/home/page", method = RequestMethod.POST)
	public ResponseEntity<?> getAllByFilter(@RequestBody RetailHomePageFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		PaginationList<RetailHomePageModel> models = homePageService.getHomePageData(filter);
		List<RetailHomePageResourceModel> homePageRM = homePageMapper.toResourceModels(models.getItems());

		HomePaginationList<RetailHomePageResourceModel> resourceModels = new HomePaginationList<>();
		resourceModels.setItems(homePageRM);
		resourceModels.setMeta(models.getMeta());

		double avgWOH = 0.0;
		double totalWOH = 0.0;
		for(RetailHomePageResourceModel retailHomePageResourceModel : resourceModels.getItems())
		{
			totalWOH += Double.parseDouble(StringUtils.isEmpty(retailHomePageResourceModel.getWos()) ? "0.00": retailHomePageResourceModel.getWos());
		}

		if(resourceModels.getItems().size()>0) {

			avgWOH = (new BigDecimal(totalWOH)).divide(new BigDecimal(resourceModels.getItems().size()), 2, RoundingMode.UP).doubleValue();
			resourceModels.setAvgWOH(avgWOH);
		}
		return new ResponseEntity<PaginationList<RetailHomePageResourceModel>>(resourceModels, HttpStatus.OK);
	}
	
	/**
	 * Exports all retail home page data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/home/page/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportRetailHomePage(@RequestBody RetailHomePageFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = homePageService.exportRetailHomePage(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportRetailHomePageWebAsynchTimeUnits.toMillis(exportRetailHomePageWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}
	
	/**
	 * get home page max date based on business unit, client account and distributor view
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/home/page/date", method = RequestMethod.POST)
	public ResponseEntity<?> fetchLastUpdateTime(@RequestBody RetailHomePageFilter filter,
									@AuthenticationPrincipal FlywheelUserDetails userDetails) {
		String maxDate = homePageService.fetchMaxDate(filter);
		Map<String, String> results = new HashMap<>();
		results.put("maxDate",maxDate);
		return new ResponseEntity<>(results, HttpStatus.OK);
	}

}
