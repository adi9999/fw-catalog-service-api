package com.flywheel.catalog.resource.mapper.segmentation;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;
import com.flywheel.catalog.resource.model.segmentation.SegmentationDetailFragmentResourceModel;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring", uses = { SegmentationValueFragmentResourceMapper.class })
public interface SegmentationDetailFragmentResourceMapper {

    @Mappings({ @Mapping(target = "segmentationValue", ignore = true) })
	SegmentationDetailFragmentModel toModel(SegmentationDetailFragmentResourceModel resourceModel);

	SegmentationDetailFragmentResourceModel toResourceModel(SegmentationDetailFragmentModel model);

	List<SegmentationDetailFragmentResourceModel> toResourceModels(List<SegmentationDetailFragmentModel> models);
}
