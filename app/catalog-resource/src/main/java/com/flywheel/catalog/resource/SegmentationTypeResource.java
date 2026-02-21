package com.flywheel.catalog.resource;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author akhawar
 */

@RestController
@RequestMapping(SegmentationTypeResource.RESOURCE_PATH)
public class SegmentationTypeResource {

	public static final String RESOURCE_PATH = SegmentationResource.RESOURCE_PATH + "/type";

}
