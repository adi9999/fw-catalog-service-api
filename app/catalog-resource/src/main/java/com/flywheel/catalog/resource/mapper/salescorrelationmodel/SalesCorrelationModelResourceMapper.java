package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.SalesCorrelationModelResourceModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ProductResourceMapper.class, SalesImpactResourceMapper.class})
public interface SalesCorrelationModelResourceMapper {
    SalesCorrelationModelResourceModel toResourceModel(SalesCorrelationModel model);

}
