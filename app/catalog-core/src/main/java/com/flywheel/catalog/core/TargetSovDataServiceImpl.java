package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.repository.BaseSovDataRepository;
import com.flywheel.catalog.api.repository.TargetSovDataRepository;
import com.flywheel.catalog.api.service.TargetSovDataService;
import com.flywheel.commons.datatype.Retailer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Qualifier(Retailer.RETAILER_STRING.TARGET)
public class TargetSovDataServiceImpl extends SovDataServiceImpl implements TargetSovDataService {

    @Autowired
    @Qualifier(Retailer.RETAILER_STRING.TARGET)
    private TargetSovDataRepository targetRepository;

    @Override
    public List<SfrDateRangeModel> getSfrDateRanges(final String region) {
        throw new IllegalArgumentException();
    }

    @Override
    protected BaseSovDataRepository getRepository() {
        return targetRepository;
    }
}
