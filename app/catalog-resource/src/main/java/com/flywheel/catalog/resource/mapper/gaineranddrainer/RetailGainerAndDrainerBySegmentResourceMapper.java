package com.flywheel.catalog.resource.mapper.gaineranddrainer;

import com.flywheel.catalog.api.model.gaineranddrainer.RetailGainerAndDrainerBySegmentModel;
import com.flywheel.catalog.resource.model.gaineranddrainer.RetailGainerAndDrainerBySegmentResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = { RetailGainerAndDrainerResourceMapper.class })
public interface RetailGainerAndDrainerBySegmentResourceMapper {

    RetailGainerAndDrainerBySegmentResourceModel toResourceModel(RetailGainerAndDrainerBySegmentModel model);

    List<RetailGainerAndDrainerBySegmentResourceModel> toResourceModels(List<RetailGainerAndDrainerBySegmentModel> models);

}
