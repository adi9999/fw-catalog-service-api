package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.SovBrandAsinModel;
import com.flywheel.catalog.resource.model.sov.SovBrandAsinResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */
@Mapper(componentModel = "spring", uses = SovAsinResourceMapper.class)
public interface SovBrandAsinResourceMapper {
    SovBrandAsinResourceModel toResourceModel(SovBrandAsinModel model);
    List<SovBrandAsinResourceModel> toResourceModels(List<SovBrandAsinModel> models);
}