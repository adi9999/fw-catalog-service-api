package com.flywheel.catalog.resource.mapper.roundup;

import com.flywheel.catalog.api.model.roundup.CurrentVsPreviousModel;
import com.flywheel.catalog.resource.model.roundup.CurrentVsPreviousResourceModel;
import com.flywheel.commons.datatype.PaginationList;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface CurrentVsPreviousResourceMapper {

    @Mappings({ @Mapping(target = "week", ignore = true) })
    CurrentVsPreviousModel toModel(CurrentVsPreviousResourceModel resourceModel);

    CurrentVsPreviousResourceModel toResourceModel(CurrentVsPreviousModel model);

    List<CurrentVsPreviousResourceModel> toResourceModels(List<CurrentVsPreviousModel> models);
}
