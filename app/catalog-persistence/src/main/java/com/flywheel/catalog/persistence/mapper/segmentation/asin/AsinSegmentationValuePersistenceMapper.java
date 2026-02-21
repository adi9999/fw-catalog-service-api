package com.flywheel.catalog.persistence.mapper.segmentation.asin;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.persistence.entity.segmentation.asin.AsinSegmentationValueEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = { AsinSegmentationTypePersistenceMapper.class })
public interface AsinSegmentationValuePersistenceMapper
		extends AbstractPersistenceMapper<AsinSegmentationValueEntity, AsinSegmentationValueModel> {

	@Mappings({ @Mapping(target = "asinSegmentation", source = "asinSegmentationType") })
	AsinSegmentationValueModel toModel(AsinSegmentationValueEntity entity);

	@Mappings({ @Mapping(target = "asinSegmentationType", source = "asinSegmentation") })
	AsinSegmentationValueEntity toEntity(AsinSegmentationValueModel model);
}
