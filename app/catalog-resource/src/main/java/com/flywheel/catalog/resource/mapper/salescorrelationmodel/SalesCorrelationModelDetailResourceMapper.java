package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelDetailModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.SalesCorrelationModelDetailResourceModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {DateDataValueResourceMapper.class})
public interface SalesCorrelationModelDetailResourceMapper {
    SalesCorrelationModelDetailResourceModel toResourceModel(SalesCorrelationModelDetailModel model);

}
