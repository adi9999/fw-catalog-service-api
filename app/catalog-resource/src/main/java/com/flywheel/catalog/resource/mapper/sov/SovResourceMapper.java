package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.SovModel;
import com.flywheel.catalog.resource.model.sov.SovResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = SovQueryPlacementResourceMapper.class)
public interface SovResourceMapper {
    @Mapping(target = "timeZone",
            expression = "java(model.getTimeZone() != null && model.getTimeZone().equals(\"IST\") ? \"Asia/Kolkata\" : model.getTimeZone())"
    )
    SovResourceModel toResourceModel(SovModel model);
    List<SovResourceModel> toResourceModels(List<SovModel> models);
}
