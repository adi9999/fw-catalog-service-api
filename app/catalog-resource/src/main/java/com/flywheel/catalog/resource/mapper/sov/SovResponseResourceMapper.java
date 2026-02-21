package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.SovAsinShareResponseModel;
import com.flywheel.catalog.api.model.sov.SovResponseModel;
import com.flywheel.catalog.resource.model.sov.SovResponseResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */
@Mapper(componentModel = "spring", uses = { SovResourceMapper.class, SovTabularResponseResourceMapper.class })
public interface SovResponseResourceMapper {
    SovResponseResourceModel toResourceModel(SovResponseModel model);
    List<SovResponseResourceModel> toResourceModels(List<SovResponseModel> models);
    SovResponseResourceModel toResourceModelAsinShare(SovAsinShareResponseModel model);
}
