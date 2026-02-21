package com.flywheel.catalog.resource.mapper.retailscratchpad;

import com.flywheel.catalog.api.model.scratchpad.RetailScratchpadMetricDateValueModel;
import com.flywheel.catalog.resource.model.scratchpad.RetailScratchpadMetricDateValueResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */
@Mapper(componentModel = "spring", uses = { DateAndValueResourceMapper.class })
public interface RetailScratchpadMetricDateValueResourceMapper {

    RetailScratchpadMetricDateValueResourceModel toResourceModel(RetailScratchpadMetricDateValueModel model);

    List<RetailScratchpadMetricDateValueResourceModel> toResourceModels(List<RetailScratchpadMetricDateValueModel> models);
}
