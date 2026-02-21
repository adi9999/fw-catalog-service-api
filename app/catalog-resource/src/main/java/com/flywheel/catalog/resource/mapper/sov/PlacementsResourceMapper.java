package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.SovPlacementModel;
import com.flywheel.catalog.resource.model.sov.PlacementResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PlacementsResourceMapper {
    PlacementResourceModel toResourceModel(SovPlacementModel model);
    List<PlacementResourceModel> toResourceModels(List<SovPlacementModel> models);
}
