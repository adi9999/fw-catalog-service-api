package com.flywheel.catalog.resource.mapper.slicer;

import com.flywheel.catalog.api.model.slicer.SlicerAsinGroupValuesModel;
import com.flywheel.catalog.resource.model.slicer.SlicerAsinGroupValuesResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = SlicerValuePercentageResourceMapper.class)
public interface SlicerAsinGroupValuesResourceMapper {

    SlicerAsinGroupValuesResourceModel toResourceModel(SlicerAsinGroupValuesModel model);
    List<SlicerAsinGroupValuesResourceModel> toResourceModels(List<SlicerAsinGroupValuesModel> models);
}
