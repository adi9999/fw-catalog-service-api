package com.flywheel.catalog.api.service;

import com.flywheel.commons.datatype.Retailer;

import java.util.Map;

public interface SovDataServiceFactory {
    SovDataService getService(Retailer retailer);
    SovDataService getService(String retailerName);
}
