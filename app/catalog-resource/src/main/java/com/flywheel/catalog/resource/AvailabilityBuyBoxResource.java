/**
 * 
 */
package com.flywheel.catalog.resource;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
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

import com.flywheel.catalog.api.model.availabilitybuybox.ASINHealthWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.ASINLevelCommentModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityHealthModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityStatusPanelModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityTrendModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipTrendModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxWinnersModel;
import com.flywheel.catalog.api.service.AvailabilityBuyBoxService;
import com.flywheel.catalog.resource.mapper.AvailabilityWidgetResourceMapper;
import com.flywheel.catalog.resource.mapper.AvailabilityBuyBox.ASINHealthWidgetResourceMapper;
import com.flywheel.catalog.resource.mapper.AvailabilityBuyBox.ASINLevelCommentResourceMapper;
import com.flywheel.catalog.resource.mapper.AvailabilityBuyBox.AvailabilityStatusPanelResourceMapper;
import com.flywheel.catalog.resource.mapper.AvailabilityBuyBox.AvailabilityTrendResourceMapper;
import com.flywheel.catalog.resource.mapper.AvailabilityBuyBox.BuyBoxOwnershipTrendResourceMapper;
import com.flywheel.catalog.resource.mapper.AvailabilityBuyBox.BuyBoxOwnershipWidgetResourceMapper;
import com.flywheel.catalog.resource.mapper.AvailabilityBuyBox.BuyBoxWinnersResourceMapper;
import com.flywheel.catalog.resource.model.availabilitybuybox.ASINHealthWidgetResourceModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.ASINLevelCommentResourceModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.AvailabilityStatusPanelResourceModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.AvailabilityTrendResourceModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.AvailabilityWidgetResourceModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.BuyBoxOwnershipTrendResourceModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.BuyBoxOwnershipWidgetResourceModel;
import com.flywheel.catalog.resource.model.availabilitybuybox.BuyBoxWinnersResourceModel;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.model.resource.UploadedFileResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(AvailabilityBuyBoxResource.RESOURCE_PATH)
public class AvailabilityBuyBoxResource {

	public static final String RESOURCE_PATH = "/abb";

	@Autowired
	private AvailabilityBuyBoxService availabilityService;

	@Autowired
	private AvailabilityWidgetResourceMapper availabilityWidgetMapper;

	@Autowired
	private AvailabilityStatusPanelResourceMapper availabilityStatusPanelMapper;

	@Autowired
	private AvailabilityTrendResourceMapper availabilityTrendMapper;

	@Autowired
	private BuyBoxOwnershipWidgetResourceMapper ownershipMapper;

	@Autowired
	private BuyBoxOwnershipTrendResourceMapper ownershipTrendMapper;

	@Autowired
	private BuyBoxWinnersResourceMapper winnersMapper;

	@Autowired
	private ASINHealthWidgetResourceMapper healthMapper;

	@Autowired
	private ASINLevelCommentResourceMapper commentMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	@Value("${webAsynchTask.AvailabilityBuyBoxResource.exportBuyBoxWinners.timeUnits: MINUTES}")
	private TimeUnit exportBuyBoxWinnersWebAsynchTimeUnits;

	@Value("${webAsynchTask.AvailabilityBuyBoxResource.exportBuyBoxWinners.timeout: 5}")
	private Long exportBuyBoxWinnersWebAsynchTimeout;

	/**
	 * Find all availability widget data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/widget/availability", method = RequestMethod.POST)
	public ResponseEntity<?> getAvailabilityWidget(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<AvailabilityWidgetModel> models = availabilityService.getAvailabilityWidgetData(filter);
		List<AvailabilityWidgetResourceModel> resourceModels = availabilityWidgetMapper.toResourceModels(models);

		return new ResponseEntity<List<AvailabilityWidgetResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find all availability widget data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/panel/availability", method = RequestMethod.POST)
	public ResponseEntity<?> getAvailabilityStatusPanel(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<AvailabilityStatusPanelModel> models = availabilityService.getAvailabilityStatusPanelData(filter);
		List<AvailabilityStatusPanelResourceModel> resourceModels = availabilityStatusPanelMapper
				.toResourceModels(models);

		return new ResponseEntity<List<AvailabilityStatusPanelResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find all availability trend data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/availability/trend", method = RequestMethod.POST)
	public ResponseEntity<?> getAvailabilityTrendPanel(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<AvailabilityTrendModel> models = availabilityService.getAvailabilityTrendData(filter);
		List<AvailabilityTrendResourceModel> resourceModels = availabilityTrendMapper.toResourceModels(models);

		return new ResponseEntity<List<AvailabilityTrendResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find all buy box ownership widget data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/widget/ownership", method = RequestMethod.POST)
	public ResponseEntity<?> getBuyBoxOwnershipWidget(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<BuyBoxOwnershipWidgetModel> models = availabilityService.getBuyBoxOwnershipWidgetData(filter);
		List<BuyBoxOwnershipWidgetResourceModel> resourceModels = ownershipMapper.toResourceModels(models);

		return new ResponseEntity<List<BuyBoxOwnershipWidgetResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find all buy box ownership widget data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/trend/ownership", method = RequestMethod.POST)
	public ResponseEntity<?> getBuyBoxOwnershipTrend(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<BuyBoxOwnershipTrendModel> models = availabilityService.getBuyBoxOwnershipTrendData(filter);
		List<BuyBoxOwnershipTrendResourceModel> resourceModels = ownershipTrendMapper.toResourceModels(models);

		return new ResponseEntity<List<BuyBoxOwnershipTrendResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find all buy box winners data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/buybox/owners", method = RequestMethod.POST)
	public ResponseEntity<?> getBuyBoxWinners(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<BuyBoxWinnersModel> models = availabilityService.getBuyBoxWinnerListData(filter);
		List<BuyBoxWinnersResourceModel> resourceModels = winnersMapper.toResourceModels(models);

		return new ResponseEntity<List<BuyBoxWinnersResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find all buy box winners asin data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/buybox/owners/asin", method = RequestMethod.POST)
	public ResponseEntity<?> getBuyBoxWinnersASIN(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<String> models = availabilityService.getBuyBoxWinnerASINListData(filter);
		// List<String> resourceModels = winnersMapper.toResourceModels(models);

		return new ResponseEntity<List<String>>(models, HttpStatus.OK);

	}

	/**
	 * Exports all buy box winners data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/buybox/winners/export", method = RequestMethod.POST)
	public WebAsyncTask<UploadedFileResourceModel> exportBuyBoxWinners(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		Callable<UploadedFileResourceModel> callable = () -> {

			String fileUrl = availabilityService.exportBuyBoxWinnersData(filter);
			return new UploadedFileResourceModel(fileUrl.replace("\"", ""));
		};

		return new WebAsyncTask<UploadedFileResourceModel>(
				exportBuyBoxWinnersWebAsynchTimeUnits.toMillis(exportBuyBoxWinnersWebAsynchTimeout),
				asynchWebConcurrentTaskExecutor, callable);
	}

	/**
	 * Find asin health widget data by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/widget/health", method = RequestMethod.POST)
	public ResponseEntity<?> getASINHealthWidget(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ASINHealthWidgetModel> models = availabilityService.getASINHealthWidgetData(filter);
		List<ASINHealthWidgetResourceModel> resourceModels = healthMapper.toResourceModels(models);

		return new ResponseEntity<List<ASINHealthWidgetResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find asin level comment by filters
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(value = "/asin/comment", method = RequestMethod.POST)
	public ResponseEntity<?> getASINLevelComment(@RequestBody ChangeReportFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		List<ASINLevelCommentModel> models = availabilityService.getASINLevelCommentData(filter);
		List<ASINLevelCommentResourceModel> resourceModels = commentMapper.toResourceModels(models);

		return new ResponseEntity<List<ASINLevelCommentResourceModel>>(resourceModels, HttpStatus.OK);

	}

	/**
	 * Find all health
	 * 
	 * @return
	 */
	@RequestMapping(value = "/health", method = RequestMethod.POST)
	public ResponseEntity<?> getAllHealth() {

		List<AvailabilityHealthModel> health = availabilityService.findAllHealth();
		return new ResponseEntity<>(health, HttpStatus.OK);
	}

}
