package com.flywheel.catalog.resource.mapper.retailscratchpad;

import com.flywheel.catalog.api.model.summarytable.SummaryTableResponseModel;
import com.flywheel.catalog.resource.model.retaildashboard.SummaryTableResponseResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SummaryTableResponseResourceMapper {

    SummaryTableResponseResourceModel toResourceModel(SummaryTableResponseModel model);
    List<SummaryTableResponseResourceModel> toResourceModels(List<SummaryTableResponseModel> models);

}
