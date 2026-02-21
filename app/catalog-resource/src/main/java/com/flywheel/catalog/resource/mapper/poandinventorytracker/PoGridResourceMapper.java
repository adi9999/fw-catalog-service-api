package com.flywheel.catalog.resource.mapper.poandinventorytracker;

import com.flywheel.catalog.api.model.poandinventorytracker.PoGridModel;
import com.flywheel.catalog.resource.model.poandinventorytracker.PoGridResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring")
public interface PoGridResourceMapper {
    PoGridResourceModel toResourceModel(PoGridModel model);

    List<PoGridResourceModel> toResourceModels(List<PoGridModel> models);
}
