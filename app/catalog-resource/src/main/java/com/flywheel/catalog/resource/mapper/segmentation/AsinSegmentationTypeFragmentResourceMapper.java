package com.flywheel.catalog.resource.mapper.segmentation;

/**
 * @author nauzeb.akhtar
 */

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeFragmentModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationTypeFragmentResourceModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationTypeFragmentResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AsinSegmentationTypeFragmentResourceMapper {

    AsinSegmentationTypeFragmentResourceModel toResourceModel(AsinSegmentationTypeFragmentModel model);

    List<AsinSegmentationTypeFragmentResourceModel> toResourceModels(List<AsinSegmentationTypeFragmentModel> models);
}