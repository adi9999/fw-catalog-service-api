package com.flywheel.catalog.resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.service.GainersAndDrainersService;
import com.flywheel.catalog.resource.mapper.gaineranddrainer.RetailGainerAndDrainerBySegmentResourceMapper;
import com.flywheel.catalog.resource.mapper.gaineranddrainer.RetailGainerAndDrainerResourceMapper;
import com.flywheel.commons.filter.RetailGainersAndDrainersFilter;
import com.flywheel.commons.security.FlywheelUserDetails;


/**
 * @author akhawar
 */

@RestController
@RequestMapping(RetailGainerAndDrainerResource.RESOURCE_PATH)
public class RetailGainerAndDrainerResource {
	private final static Logger LOGGER = LoggerFactory.getLogger(RetailGainerAndDrainerResource.class);
	public static final String RESOURCE_PATH = "/retail/gd";

	@Autowired
	private GainersAndDrainersService gainersAndDrainersService;

	@Autowired
	private RetailGainerAndDrainerResourceMapper retailGainerAndDrainerResourceMapper;

	@Autowired
	private RetailGainerAndDrainerBySegmentResourceMapper retailGainerAndDrainerBySegmentResourceMapper;

	/**
	 * Returns the Gainer and Drainer ASINs against the provided filter attributes.
	 *
	 * Endpoint: catalog/retail/gd/all
	 * Method: POST
	 * Request Body: RetailGainersAndDrainersFilter
	 * Response: List<Object>
	 * */
	@RequestMapping(value = "/all", method = RequestMethod.POST)
	public ResponseEntity<?> getRetailGainersAndDrainersByFilter(
			@Validated(RetailGainersAndDrainersFilter.GetRetailGainersAndDrainersByFilterValidationGroup.class)@RequestBody RetailGainersAndDrainersFilter filter,
			@AuthenticationPrincipal FlywheelUserDetails userDetails) {
		LOGGER.debug("getRetailGainersAndDrainersByFilter ({}, {})", filter, userDetails);

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());
		switch (filter.getGainerAndDrainerFetchType()) {

		case BY_SEGMENTATION:
			return new ResponseEntity<>(
					retailGainerAndDrainerBySegmentResourceMapper.toResourceModels(
							gainersAndDrainersService.getRetailGainersAndDrainersBySegmentation(filter)),
					HttpStatus.OK);

		case BY_ASIN:
			return new ResponseEntity<>(retailGainerAndDrainerResourceMapper.toResourceModels(
					gainersAndDrainersService.getRetailGainersAndDrainersByAsins(filter)), HttpStatus.OK);

		default:
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}
}
