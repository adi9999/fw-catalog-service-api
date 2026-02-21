package com.flywheel.catalog.resource.mapper.slicer;

import com.flywheel.catalog.api.model.slicer.SlicerValuePercentageModel;
import com.flywheel.catalog.resource.model.slicer.SlicerValuePercentageResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface SlicerValuePercentageResourceMapper {

    SlicerValuePercentageResourceModel toResourceModel(SlicerValuePercentageModel model);
    List<SlicerValuePercentageResourceModel> toResourceModels(List<SlicerValuePercentageModel> models);
}
