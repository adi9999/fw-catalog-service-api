package com.flywheel.catalog.resource.mapper.sov;

import com.flywheel.catalog.api.model.sov.SfrDateRangeModel;
import com.flywheel.catalog.resource.model.sov.SfrDateRangeResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface SfrDateRangeResourceMapper {
    SfrDateRangeResourceModel toResourceModel(SfrDateRangeModel model);
    List<SfrDateRangeResourceModel> toResourceModels(List<SfrDateRangeModel> models);
}
