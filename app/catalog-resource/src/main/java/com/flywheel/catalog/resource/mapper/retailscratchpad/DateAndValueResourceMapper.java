package com.flywheel.catalog.resource.mapper.retailscratchpad;

import com.flywheel.catalog.api.model.scratchpad.DateAndValueModel;
import com.flywheel.catalog.resource.model.scratchpad.DateAndValueResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */
@Mapper(componentModel = "spring")
public interface DateAndValueResourceMapper {

    DateAndValueResourceModel toResourceModel(DateAndValueModel model);

    List<DateAndValueResourceModel> toResourceModels(List<DateAndValueModel> models);
}