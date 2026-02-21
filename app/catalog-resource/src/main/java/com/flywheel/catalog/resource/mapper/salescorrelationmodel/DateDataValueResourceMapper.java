package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.catalog.api.model.salescorrelationmodel.SalesCorrelationModelMetricsEnum;
import com.flywheel.catalog.api.model.salescorrelationmodel.*;
import com.flywheel.catalog.resource.model.salescorrelationmodel.DateDataValueResourceModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.SalesCorrelationModelMetricsResourceEnum;
import org.mapstruct.Mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface DateDataValueResourceMapper {

    DateDataValueResourceModel map(DateDataValueModel value);

    List<DateDataValueResourceModel> map(List<DateDataValueModel> value);

    Map<SalesCorrelationModelMetricsResourceEnum, List<DateDataValueResourceModel>> map(Map<SalesCorrelationModelMetricsEnum,List<DateDataValueModel>> value);
}
