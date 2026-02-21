/**
 * 
 */
package com.flywheel.catalog.resource;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.flywheel.catalog.api.service.AsinForecastingService;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(AsinForecastingResource.RESOURCE_PATH)
public class AsinForecastingResource {
	
	public static final String RESOURCE_PATH = "/asin/forecasting";
	
	@Autowired
	private AsinForecastingService asinForecastingService;
	
	
	@RequestMapping(value = "/status/{businessUnitId}", method = RequestMethod.GET)
	public ResponseEntity<?> fetchLastUpdateTime(@PathVariable Long businessUnitId,
									@AuthenticationPrincipal FlywheelUserDetails userDetails) {
		String status = asinForecastingService.fetchStatus(businessUnitId);
		Map<String, String> results = new HashMap<>();
		results.put("latest_date",status);
		return new ResponseEntity<>(results, HttpStatus.OK);
	}

}
