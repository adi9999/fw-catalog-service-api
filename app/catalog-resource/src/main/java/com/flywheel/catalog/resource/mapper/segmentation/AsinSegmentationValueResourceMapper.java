package com.flywheel.catalog.resource.mapper.segmentation;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationValueResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring")
public interface AsinSegmentationValueResourceMapper {

	@Mappings({
            @Mapping(target = "createdOn", ignore = true),
            @Mapping(target = "createdBy", ignore = true),
			@Mapping(target = "modifiedOn", ignore = true),
            @Mapping(target = "modifiedBy", ignore = true),
			@Mapping(target = "asinSegmentation", ignore = true)
	})
	AsinSegmentationValueModel toModel(AsinSegmentationValueResourceModel resourceModel);

	@Mappings({
            @Mapping(target = "asinSegmentationId", source = "asinSegmentation.id"),
			@Mapping(target = "segmentationLabel", source = "asinSegmentation.segmentationLabel")
	})
	AsinSegmentationValueResourceModel toResourceModel(AsinSegmentationValueModel model);

	List<AsinSegmentationValueResourceModel> toResourceModels(List<AsinSegmentationValueModel> models);

}