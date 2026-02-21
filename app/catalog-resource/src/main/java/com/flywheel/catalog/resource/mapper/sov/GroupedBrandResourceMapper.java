package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.GroupedBrandModel;
import com.flywheel.catalog.resource.model.sov.GroupedBrandResourceModel;
import org.mapstruct.Mapper;

import java.util.List;


@Mapper(componentModel = "spring", uses =  SovBrandAsinResourceMapper.class)
public interface GroupedBrandResourceMapper {

    GroupedBrandResourceModel toResourceModel(GroupedBrandModel model);
    List<GroupedBrandResourceModel> toResourceModels(List<GroupedBrandModel> models);

}
