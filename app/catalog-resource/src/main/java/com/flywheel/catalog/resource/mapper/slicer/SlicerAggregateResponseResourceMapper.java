package com.flywheel.catalog.resource.mapper.slicer;

import com.flywheel.catalog.api.model.slicer.SlicerAggregateResponseModel;
import com.flywheel.catalog.resource.model.slicer.SlicerAggregateResponseResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = SlicerGroupValuePercentagesResourceMapper.class)
public interface SlicerAggregateResponseResourceMapper {

    SlicerAggregateResponseResourceModel toResourceModel(SlicerAggregateResponseModel model);
    List<SlicerAggregateResponseResourceModel> toResourceModels(List<SlicerAggregateResponseModel> models);
}
