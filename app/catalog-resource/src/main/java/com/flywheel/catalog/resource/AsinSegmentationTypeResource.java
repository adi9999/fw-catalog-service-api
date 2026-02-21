package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.filter.ExternalUserFilterModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.service.AsinSegmentationTypeService;
import com.flywheel.catalog.api.service.ExternalUserFilterService;
import com.flywheel.catalog.resource.mapper.segmentation.AsinSegmentationTypeResourceMapper;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationTypeListResourceModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationTypeResourceModel;
import com.flywheel.commons.datatype.ExternalFilterSection;
import com.flywheel.commons.datatype.ExternalFilterType;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author akhawar
 */
@RestController
@RequestMapping(AsinSegmentationTypeResource.RESOURCE_PATH)
public class AsinSegmentationTypeResource {

	public static final String RESOURCE_PATH = SegmentationTypeResource.RESOURCE_PATH + "/asin";

	@Autowired
	private AsinSegmentationTypeService segmentationService;

	@Autowired
	private ExternalUserFilterService eufService;

	@Autowired
	private AsinSegmentationTypeResourceMapper segmentationMapper;

	/**
	 * Creates asin
	 *
	 * @param asinRM
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> create(@RequestBody AsinSegmentationTypeResourceModel asinRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(asinRM.getBusinessUnitId());
		AsinSegmentationTypeModel model = segmentationMapper.toModel(asinRM);

		model = segmentationService.create(model, asinRM.getBusinessUnitId());
		asinRM = segmentationMapper.toResourceModel(model);

		return new ResponseEntity<>(asinRM, HttpStatus.CREATED);
	}

	/**
	 * Updates asin
	 *
	 * @param asinRM
	 * @return
	 */
	@RequestMapping(method = RequestMethod.PUT)
	public ResponseEntity<?> update(@RequestBody AsinSegmentationTypeResourceModel asinRM,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(asinRM.getBusinessUnitId());
		AsinSegmentationTypeModel model = segmentationMapper.toModel(asinRM);

		model = segmentationService.updateByBusinessUnit(model, asinRM.getBusinessUnitId(), userDetails.getUserId());
		asinRM = segmentationMapper.toResourceModel(model);

		if (!asinRM.getActive() || !asinRM.getShowFilter()) {
			ExternalUserFilterModel eufModel = ExternalUserFilterModel.build(model.getSegmentationLabel(),
					model.getSegmentationName(), ExternalFilterSection.RETAIL, ExternalFilterType.SEGMENTATION);
			eufModel.setShowToExternalUser(Boolean.TRUE);
			eufService.createOrDelete(asinRM.getBusinessUnitId(), eufModel);
		}

		return new ResponseEntity<>(asinRM, HttpStatus.OK);
	}

	/**
	 * Retrieves all records associated with the currently logged in business unit
	 * user
	 *
	 * @return
	 */
	@RequestMapping(value = "/all/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> getAllAsinSegmentsByBusinessUnit(@PathVariable Long businessUnitId,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(businessUnitId);
		List<AsinSegmentationTypeModel> models = segmentationService.findAllByBusinessUnit(businessUnitId);

		List<AsinSegmentationTypeResourceModel> resourceModels = segmentationMapper.toResourceModels(models);
		AsinSegmentationTypeListResourceModel listResourceModel = AsinSegmentationTypeListResourceModel
				.build(resourceModels);
		return new ResponseEntity<>(listResourceModel, HttpStatus.OK);
	}
}
