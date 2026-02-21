package com.flywheel.catalog.resource.mapper.poandinventorytracker;

import com.flywheel.catalog.api.model.poandinventorytracker.POMetricModel;
import com.flywheel.catalog.resource.model.poandinventorytracker.POMetricResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 *
 * @author nauzeb.akhtar
 *
 */
@Mapper(componentModel = "spring")
public interface POMetricResourceMapper {

    @Mappings({ @Mapping(target = "createdOn", ignore = true), @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "modifiedOn", ignore = true), @Mapping(target = "modifiedBy", ignore = true) })
    POMetricModel toModel(POMetricResourceModel resourceModel);

    POMetricResourceModel toResourceModel(POMetricModel model);

    List<POMetricResourceModel> toResourceModels(List<POMetricModel> models);
}
