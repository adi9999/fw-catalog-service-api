package com.flywheel.catalog.resource;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author mhameed
 *
 */
@RestController
@RequestMapping("/api")
public class CatalogResource {

	@RequestMapping(value = "/sample", method = RequestMethod.GET)
	public ResponseEntity<?> getSample() {

		return new ResponseEntity<String>("CatalogResource listening ...", HttpStatus.OK);
	}
}
