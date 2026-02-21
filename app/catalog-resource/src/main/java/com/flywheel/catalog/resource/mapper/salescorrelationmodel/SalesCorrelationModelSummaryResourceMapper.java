package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelSummaryModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.SalesCorrelationModelSummaryResourceModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {CurrentPreviousValueResourceMapper.class, DateRangeResourceMapper.class, SegmentedSalesResourceMapper.class })
public interface SalesCorrelationModelSummaryResourceMapper {
    SalesCorrelationModelSummaryResourceModel toResourceModel(SalesCorrelationModelSummaryModel model);
}
