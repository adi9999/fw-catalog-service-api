package com.flywheel.catalog.resource.mapper.gaineranddrainer;

import com.flywheel.catalog.api.model.gaineranddrainer.RetailGainerAndDrainerModel;
import com.flywheel.catalog.resource.model.gaineranddrainer.RetailGainerAndDrainerResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface RetailGainerAndDrainerResourceMapper {

    RetailGainerAndDrainerResourceModel toResourceModel(RetailGainerAndDrainerModel model);

    List<RetailGainerAndDrainerResourceModel> toResourceModels(List<RetailGainerAndDrainerModel> models);
}
