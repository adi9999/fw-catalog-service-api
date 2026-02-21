package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.poandinventorytracker.POMetricModel;
import com.flywheel.catalog.api.repository.POMetricRepository;
import com.flywheel.catalog.api.service.POMetricService;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author nauzeb.akhtar
 *
 */

@Service
public class POMetricServiceImpl extends AbstractServiceImpl<POMetricModel> implements POMetricService {

    @Autowired
    private POMetricRepository repository;

    @Override
    public AbstractRepository<POMetricModel> getRepository() {
        return repository;
    }
}
