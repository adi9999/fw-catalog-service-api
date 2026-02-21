package com.flywheel.catalog.resource.mapper.segmentation;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */
@Mapper(componentModel = "spring", uses = { SegmentationDetailFragmentResourceMapper.class })
public interface AsinSegmentationResourceMapper {

	AsinSegmentationModel toModel(AsinSegmentationResourceModel resourceModel);

	AsinSegmentationResourceModel toResourceModel(AsinSegmentationModel model);

	List<AsinSegmentationResourceModel> toResourceModels(List<AsinSegmentationModel> models);

}
