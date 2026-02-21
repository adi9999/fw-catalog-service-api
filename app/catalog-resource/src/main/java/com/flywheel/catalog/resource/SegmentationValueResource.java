package com.flywheel.catalog.resource;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(SegmentationValueResource.RESOURCE_PATH)
public abstract class SegmentationValueResource {

	public static final String RESOURCE_PATH = SegmentationResource.RESOURCE_PATH + "/value";

}
