package com.flywheel.catalog.resource.mapper.segmentation;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.resource.model.segmentation.asin.AsinSegmentationTypeResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author nauzeb.akhtar
 *
 */

@Mapper(componentModel = "spring")
public interface AsinSegmentationTypeResourceMapper {

	@Mappings({ @Mapping(target = "createdOn", ignore = true), @Mapping(target = "createdBy", ignore = true),
			@Mapping(target = "modifiedOn", ignore = true), @Mapping(target = "modifiedBy", ignore = true),
			@Mapping(target = "businessUnit", ignore = true) })
	AsinSegmentationTypeModel toModel(AsinSegmentationTypeResourceModel resourceModel);

	@Mappings({ @Mapping(target = "businessUnitId", source = "businessUnit.id") })
	AsinSegmentationTypeResourceModel toResourceModel(AsinSegmentationTypeModel model);

	List<AsinSegmentationTypeResourceModel> toResourceModels(List<AsinSegmentationTypeModel> models);

}
