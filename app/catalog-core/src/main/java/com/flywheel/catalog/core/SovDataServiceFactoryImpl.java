package com.flywheel.catalog.core;

import com.flywheel.catalog.api.repository.AmazonSovDataRepository;
import com.flywheel.catalog.api.repository.WalmartSovDataRepository;
import com.flywheel.catalog.api.service.*;
import com.flywheel.commons.datatype.Retailer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class SovDataServiceFactoryImpl implements SovDataServiceFactory {

    @Autowired
    @Qualifier(Retailer.RETAILER_STRING.AMAZON)
    private AmazonSovDataService amazonService;

    @Autowired
    @Qualifier(Retailer.RETAILER_STRING.WALMART)
    private WalmartSovDataService walmartService;

    @Autowired
    @Qualifier(Retailer.RETAILER_STRING.TARGET)
    private TargetSovDataService targetSovDataService;

    @Override
    public SovDataService getService(Retailer retailer) {
        switch (retailer) {
            case AMAZON: return amazonService;
            case WALMART: return walmartService;
            case TARGET: return targetSovDataService;
            default: throw new IllegalArgumentException();
        }
    }

    @Override
    public SovDataService getService(String retailerName) {
        Retailer retailer = Retailer.fromNameDefault(retailerName, Retailer.AMAZON);
        return getService(retailer);
    }

}
