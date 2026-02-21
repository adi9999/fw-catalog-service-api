package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.api.repository.AmazonSovDataRepository;
import com.flywheel.catalog.api.repository.BaseSovDataRepository;
import com.flywheel.catalog.api.service.AmazonSovDataService;
import com.flywheel.commons.datatype.Retailer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Qualifier(Retailer.RETAILER_STRING.AMAZON)
public class AmazonSovDataServiceImpl extends SovDataServiceImpl implements AmazonSovDataService {

    @Autowired
    @Qualifier(Retailer.RETAILER_STRING.AMAZON)
    private AmazonSovDataRepository amazonRepository;

    @Override
    public List<SfrDateRangeModel> getSfrDateRanges(final String region) {

        final var models = amazonRepository.getSfrDateRanges(region);

        models.stream().filter(t -> t.getAggregationInterval().equalsIgnoreCase("WEEKLY"))
                .findFirst().ifPresent(m -> {

                    final String dataAsOf = LocalDate.parse(m.getDataAsOf(), DATE_TIME_FORMATTER).plusDays(6L)
                            .format(DATE_TIME_FORMATTER);

                    final SfrDateRangeModel dailyModel =
                            new SfrDateRangeModel("Daily", dataAsOf, m.getMostRecentScrapeAsOf());

                    models.add(dailyModel);
                });

        return models;
    }

    @Override
    protected BaseSovDataRepository getRepository() {
        return amazonRepository;
    }
}
