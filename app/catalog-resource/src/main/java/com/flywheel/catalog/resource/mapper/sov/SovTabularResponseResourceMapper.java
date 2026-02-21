package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.SovTabularModel;
import com.flywheel.catalog.resource.model.sov.SovTabularResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */
@Mapper(componentModel = "spring")
public interface SovTabularResponseResourceMapper {
    SovTabularResourceModel toResourceModel(SovTabularModel model);
    List<SovTabularResourceModel> toResourceModels(List<SovTabularModel> models);
}
