package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.commons.model.dates.DateRangeModel;
import com.flywheel.commons.model.resource.DateRangeResourceModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DateRangeResourceMapper {
    DateRangeResourceModel toResourceModel(DateRangeModel model);
}
