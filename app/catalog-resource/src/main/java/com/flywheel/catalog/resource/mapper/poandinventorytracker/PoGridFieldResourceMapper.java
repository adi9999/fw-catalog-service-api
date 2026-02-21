package com.flywheel.catalog.resource.mapper.poandinventorytracker;

import com.flywheel.catalog.api.model.poandinventorytracker.PoGridFieldModel;
import com.flywheel.catalog.resource.model.poandinventorytracker.PoGridFieldResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring")
public interface PoGridFieldResourceMapper {
    PoGridFieldResourceModel toResourceModel(PoGridFieldModel model);

    List<PoGridFieldResourceModel> toResourceModels(List<PoGridFieldModel> models);
}
