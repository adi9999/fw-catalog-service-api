package com.flywheel.catalog.resource.mapper.retailscratchpad;

import com.flywheel.catalog.api.model.scratchpad.RetailScratchpadDataModel;
import com.flywheel.catalog.resource.model.scratchpad.RetailScratchpadDataResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */
@Mapper(componentModel = "spring", uses = { RetailScratchpadMetricDateValueResourceMapper.class, RetailScratchPadResourceMapper.class })
public interface RetailScratchpadDataResourceMapper {

    RetailScratchpadDataResourceModel toResourceModel(RetailScratchpadDataModel model);

    List<RetailScratchpadDataResourceModel> toResourceModels(List<RetailScratchpadDataModel> models);
}
