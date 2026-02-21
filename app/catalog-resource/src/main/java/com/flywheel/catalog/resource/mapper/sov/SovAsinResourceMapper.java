package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.SovAsinModel;
import com.flywheel.catalog.resource.model.sov.SovAsinResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface SovAsinResourceMapper {
    SovAsinResourceModel toResourceModel(SovAsinModel model);
    List<SovAsinResourceModel> toResourceModels(List<SovAsinModel> models);
}
