package com.flywheel.catalog.resource.mapper.poandinventorytracker;

import com.flywheel.catalog.api.model.poandinventorytracker.PoIssuesDetailModel;
import com.flywheel.catalog.resource.model.poandinventorytracker.PoIssuesDetailResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring")
public interface PoIssuesDetailResourceMapper {
    PoIssuesDetailResourceModel toResourceModel(PoIssuesDetailModel model);
    List<PoIssuesDetailResourceModel> toResourceModels(List<PoIssuesDetailModel> models);
}
