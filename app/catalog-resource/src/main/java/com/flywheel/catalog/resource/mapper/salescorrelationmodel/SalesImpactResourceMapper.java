package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.catalog.api.model.salescorrelationmodel.SalesImpactModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.SalesImpactResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel =  "spring")
public interface SalesImpactResourceMapper {
    SalesImpactResourceModel map(SalesImpactModel value);

    List<SalesImpactResourceModel> map(List<SalesImpactModel> value);
}
