package com.flywheel.catalog.resource.mapper.slicer;

import com.flywheel.catalog.api.model.slicer.SlicerGroupValuePercentagesModel;
import com.flywheel.catalog.resource.model.slicer.SlicerGroupValuePercentagesResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = SlicerValuePercentageResourceMapper.class)
public interface SlicerGroupValuePercentagesResourceMapper {

    SlicerGroupValuePercentagesResourceModel toResourceModel(SlicerGroupValuePercentagesModel model);
    List<SlicerGroupValuePercentagesResourceModel> toResourceModels(List<SlicerGroupValuePercentagesModel> models);
}
