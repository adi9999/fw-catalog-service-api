package com.flywheel.catalog.resource.mapper.segmentation;

import com.flywheel.catalog.api.model.segmentation.SegmentationTypeValuesModel;
import com.flywheel.catalog.resource.model.segmentation.SegmentationTypeValuesResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = { SegmentationValueFragmentResourceMapper.class })
public interface SegmentationTypeValuesResourceMapper {

    @Mappings({ @Mapping(target = "segmentationValues", ignore = true) })
    SegmentationTypeValuesModel toModel(SegmentationTypeValuesResourceModel resourceModel);

    SegmentationTypeValuesResourceModel toResourceModel(SegmentationTypeValuesModel model);

    List<SegmentationTypeValuesResourceModel> toResourceModels(List<SegmentationTypeValuesModel> models);

}
