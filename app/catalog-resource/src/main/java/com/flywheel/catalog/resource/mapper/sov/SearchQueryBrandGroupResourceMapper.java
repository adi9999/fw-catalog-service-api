package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.brandgrouping.SearchQueryBrandGroupModel;
import com.flywheel.catalog.resource.model.sov.SearchQueryBrandGroupResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SearchQueryBrandGroupResourceMapper {
    @Mapping(target = "businessUnit",
            expression = "java(model.getBusinessUnit().getId())"
    )
    SearchQueryBrandGroupResourceModel toResourceModel(SearchQueryBrandGroupModel model);
    List<SearchQueryBrandGroupResourceModel> toResourceModels(List<SearchQueryBrandGroupModel> models);

}
