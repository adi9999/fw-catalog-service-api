package com.flywheel.catalog.resource.mapper.salescorrelationmodel;

import com.flywheel.catalog.api.model.salescorrelationmodel.CurrentPreviousValueModel;
import com.flywheel.catalog.api.model.scratchpad.DateAndValueModel;
import com.flywheel.catalog.resource.model.salescorrelationmodel.CurrentPreviousValueResourceModel;
import org.mapstruct.Mapper;

import java.util.Map;

/**
 * @author Connor McCarthy
 */

@Mapper(componentModel = "spring")
public interface CurrentPreviousValueResourceMapper {
    Map<String, CurrentPreviousValueResourceModel> toResourceModel(Map<String, CurrentPreviousValueModel> model);
}
