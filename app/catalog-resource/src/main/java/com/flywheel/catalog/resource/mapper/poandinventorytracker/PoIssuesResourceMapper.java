package com.flywheel.catalog.resource.mapper.poandinventorytracker;

import com.flywheel.catalog.api.model.poandinventorytracker.PoIssuesModel;
import com.flywheel.catalog.resource.model.poandinventorytracker.PoIssuesResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring")
public interface PoIssuesResourceMapper {
    PoIssuesResourceModel toResourceModel (PoIssuesModel model);

    List<PoIssuesResourceModel> toResourceModels (List<PoIssuesModel> models);
}
