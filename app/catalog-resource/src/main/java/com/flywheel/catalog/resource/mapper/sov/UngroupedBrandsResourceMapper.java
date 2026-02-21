package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.UngroupedBrandsModel;
import com.flywheel.catalog.resource.model.sov.UngroupedBrandsResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UngroupedBrandsResourceMapper {
    UngroupedBrandsResourceModel toResourceModel(UngroupedBrandsModel model);
    List<UngroupedBrandsResourceModel> toResourceModels(List<UngroupedBrandsModel> models);

}
