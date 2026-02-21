package com.flywheel.catalog.resource;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(SegmentationResource.RESOURCE_PATH)
public class SegmentationResource {

	public static final String RESOURCE_PATH = "/segmentation";
}
