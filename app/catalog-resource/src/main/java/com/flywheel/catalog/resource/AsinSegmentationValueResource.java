package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.segmentation.SegmentationTypeValuesModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.service.AsinSegmentationValueService;
import com.flywheel.catalog.resource.mapper.segmentation.AsinSegmentationValueResourceMapper;
import com.flywheel.catalog.resource.mapper.segmentation.SegmentationTypeValuesResourceMapper;
import com.flywheel.catalog.resource.model.segmentation.SegmentationTypeValuesListResourceModel;
import com.flywheel.catalog.resource.model.segmentation.SegmentationTypeValuesResourceModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationValueListResourceModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationValueResourceModel;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.*;

/**
 * @author akhawar
 */
@RestController
@RequestMapping(AsinSegmentationValueResource.RESOURCE_PATH)
public class AsinSegmentationValueResource {

	public static final String RESOURCE_PATH = SegmentationValueResource.RESOURCE_PATH + "/asin";

	@Autowired
	private AsinSegmentationValueService asinSegmentationValueService;

	@Autowired
	private AsinSegmentationValueResourceMapper asinSegmentationValueMapper;

	@Autowired
	private SegmentationTypeValuesResourceMapper segmentationTypeValuesResourceMapper;

	private static final List<String> SEGMENTATION_TYPES = Arrays.asList("fwcustomasinmetadata1",
			"fwcustomasinmetadata2",
			"fwcustomasinmetadata3",
			"DEFAULT PRIORITY ASIN SEGMENT",
			"DEFAULT OBSOLETE ASIN SEGMENT",
			"DEFAULT BRAND SEGMENT");

	/**
	 * Creates asin segmentation values
	 *
	 * @param asinRM
	 *
	 * @return ResponseEntity
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> create(@RequestBody AsinSegmentationValueResourceModel asinRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		AsinSegmentationValueModel model = asinSegmentationValueMapper.toModel(asinRM);
		model = asinSegmentationValueService.create(model, asinRM.getAsinSegmentationId());
		asinRM = asinSegmentationValueMapper.toResourceModel(model);

		return new ResponseEntity<>(asinRM, HttpStatus.CREATED);
	}

	/**
	 * Updates asin segmentation values
	 *
	 * @param asinRM
	 *
	 * @return ResponseEntity
	 */
	@RequestMapping(method = RequestMethod.PUT)
	public ResponseEntity<?> update(@RequestBody AsinSegmentationValueResourceModel asinRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		AsinSegmentationValueModel model = asinSegmentationValueMapper.toModel(asinRM);
		model = asinSegmentationValueService.updateBySegmentationTypeId(model, asinRM.getAsinSegmentationId(),
				userDetails.getUserId());
		asinRM = asinSegmentationValueMapper.toResourceModel(model);

		return new ResponseEntity<>(asinRM, HttpStatus.OK);
	}

	/**
	 * Retrieves all records associated with the currently logged in business unit
	 * user
	 *
	 * @return ResponseEntity
	 */
	@RequestMapping(value = "/all/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getAllAsinSegmentValuesByBusinessUnit(@PathVariable Long businessUnitId,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		List<AsinSegmentationValueModel> models = asinSegmentationValueService.findAllByBusinessUnitId(businessUnitId);

		List<AsinSegmentationValueResourceModel> resourceModels = asinSegmentationValueMapper.toResourceModels(models);
		AsinSegmentationValueListResourceModel listResourceModel = AsinSegmentationValueListResourceModel
				.build(resourceModels);

		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

	/**
	 * Retrieves all records associated with the currently logged in business unit
	 * user
	 *
	 * @return ResponseEntity
	 */
	@RequestMapping(value = "/grouped/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getAllTypeGroupedAsinSegmentValuesByBusinessUnit(@PathVariable Long businessUnitId,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		List<SegmentationTypeValuesModel> models = asinSegmentationValueService
				.findAllByBusinessUnitIdGrouped(businessUnitId, new ArrayList<>());

		List<SegmentationTypeValuesResourceModel> resourceModels = segmentationTypeValuesResourceMapper
				.toResourceModels(models);
		SegmentationTypeValuesListResourceModel listResourceModel = SegmentationTypeValuesListResourceModel
				.build(resourceModels);

		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

	
	/**
	 * Retrieves all segmentation types and corresponding segmentation values based
	 * on provided business units
	 * 
	 * @return
	 */
	@RequestMapping(value = "/grouped/aggbus", method = RequestMethod.GET)
	public ResponseEntity<?> retrieveSegmentationTypesAndValues() {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		List<SegmentationTypeValuesModel> models = asinSegmentationValueService
				.retrieveSegmentationTypesAndValues(aggBUIds);

		List<SegmentationTypeValuesResourceModel> resourceModels = segmentationTypeValuesResourceMapper
				.toResourceModels(models);
		SegmentationTypeValuesListResourceModel listResourceModel = SegmentationTypeValuesListResourceModel
				.build(resourceModels);

		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

	/**
	 * Retrieves all records of segment, sub-category, DEFAULT PRIORITY ASIN SEGMENT, DEFAULT OBSOLETE ASIN SEGMENT and DEFAULT BRAND SEGMENT
	 * associated with the currently logged in business unit user
	 *
	 * @return ResponseEntity
	 */
	@RequestMapping(value = "/grouped/subset/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getTypeGroupedAsinSegmentValuesByBusinessUnit(@PathVariable Long businessUnitId,
																		   @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails,
																		   @RequestParam(required = false) String segmentationName) {

		userDetails.validateBusinessUnit(businessUnitId);

		final List<SegmentationTypeValuesModel> models = new ArrayList<>();

		Optional.ofNullable(segmentationName).ifPresentOrElse(name -> {
			var list =
					asinSegmentationValueService.findAllByBusinessUnitIdGrouped(businessUnitId, Collections.singletonList(name));
			models.addAll(list);
		}, () -> {
			var list =
					asinSegmentationValueService.findAllByBusinessUnitIdGrouped(businessUnitId, SEGMENTATION_TYPES);
			models.addAll(list);
		});

		List<SegmentationTypeValuesResourceModel> resourceModels = segmentationTypeValuesResourceMapper
				.toResourceModels(models);

		SegmentationTypeValuesListResourceModel listResourceModel = SegmentationTypeValuesListResourceModel
				.build(resourceModels);

		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}

}
