package com.flywheel.catalog.resource.mapper.segmentation;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationDetailResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring")
public interface AsinSegmentationDetailResourceMapper {

	@Mappings({ @Mapping(target = "createdOn", ignore = true), @Mapping(target = "createdBy", ignore = true),
			@Mapping(target = "modifiedOn", ignore = true), @Mapping(target = "modifiedBy", ignore = true),
			@Mapping(target = "deleted", ignore = true), @Mapping(target = "asinSegmentationValue", ignore = true),
			@Mapping(target = "asin", ignore = true) })
	AsinSegmentationDetailModel toModel(AsinSegmentationDetailResourceModel resourceModel);

	@Mappings({ @Mapping(target = "asinId", source = "asin.id"),
			@Mapping(target = "asinSegmentationValueId", source = "asinSegmentationValue.id") })
	AsinSegmentationDetailResourceModel toResourceModel(AsinSegmentationDetailModel model);

	List<AsinSegmentationDetailResourceModel> toResourceModels(List<AsinSegmentationDetailModel> models);

}
