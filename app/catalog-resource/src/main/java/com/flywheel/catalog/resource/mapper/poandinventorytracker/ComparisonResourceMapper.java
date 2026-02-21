package com.flywheel.catalog.resource.mapper.poandinventorytracker;

import com.flywheel.catalog.api.model.poandinventorytracker.ComparisonModel;
import com.flywheel.catalog.resource.model.poandinventorytracker.ComparisonResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface ComparisonResourceMapper {

    @Mappings({ @Mapping(target = "month", source = "model.weekOrMonth") })
    ComparisonResourceModel toResourceModel(ComparisonModel model);

    List<ComparisonResourceModel> toResourceModels(List<ComparisonModel> models);
}
