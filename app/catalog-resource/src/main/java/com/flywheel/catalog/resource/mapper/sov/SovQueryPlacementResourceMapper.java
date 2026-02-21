package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.SovQueryPlacementModel;
import com.flywheel.catalog.resource.model.sov.SovQueryPlacementResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = {SovBrandAsinResourceMapper.class, GroupedBrandResourceMapper.class})
public interface SovQueryPlacementResourceMapper {
    SovQueryPlacementResourceModel toResourceModel(SovQueryPlacementModel model);
    List<SovQueryPlacementResourceModel> toResourceModels(List<SovQueryPlacementModel> models);
}
