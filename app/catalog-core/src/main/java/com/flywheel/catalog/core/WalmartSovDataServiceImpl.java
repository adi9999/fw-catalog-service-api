package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.repository.BaseSovDataRepository;
import com.flywheel.catalog.api.repository.WalmartSovDataRepository;
import com.flywheel.catalog.api.service.WalmartSovDataService;
import com.flywheel.commons.datatype.Retailer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Qualifier(Retailer.RETAILER_STRING.WALMART)
public class WalmartSovDataServiceImpl extends SovDataServiceImpl implements WalmartSovDataService {

    @Autowired
    @Qualifier(Retailer.RETAILER_STRING.WALMART)
    private WalmartSovDataRepository walmartRepository;

    @Override
    public List<SfrDateRangeModel> getSfrDateRanges(String region) {

        List<SfrDateRangeModel> sfrDateRangeModels =
                walmartRepository.getSfrDateRanges(region);

        return sfrDateRangeModels;
    }

    @Override
    protected BaseSovDataRepository getRepository() {
        return walmartRepository;
    }
}
