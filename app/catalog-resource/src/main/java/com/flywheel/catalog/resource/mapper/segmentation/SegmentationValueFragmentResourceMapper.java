package com.flywheel.catalog.resource.mapper.segmentation;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.segmentation.SegmentationValueFragmentModel;
import com.flywheel.catalog.resource.model.segmentation.SegmentationValueFragmentResourceModel;

/**
 * @author mhameed
 *
 */

@Mapper(componentModel = "spring")
public interface SegmentationValueFragmentResourceMapper {

	SegmentationValueFragmentModel toModel(SegmentationValueFragmentResourceModel resourceModel);

	SegmentationValueFragmentResourceModel toResourceModel(SegmentationValueFragmentModel model);

	List<SegmentationValueFragmentResourceModel> toResourceModels(List<SegmentationValueFragmentModel> models);
}
