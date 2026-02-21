package com.flywheel.catalog.resource;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



/**
 * @author akhawar
 */

@RestController
@RequestMapping(ReportResource.RESOURCE_PATH)
public class ReportResource {

    public static final String RESOURCE_PATH = "/report";

}
