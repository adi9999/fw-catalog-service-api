package com.flywheel.catalog.persistence.mapper.segmentation.asin;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.persistence.entity.segmentation.asin.AsinSegmentationTypeEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = { BusinessUnitPersistenceMapper.class })
public interface AsinSegmentationTypePersistenceMapper
		extends AbstractPersistenceMapper<AsinSegmentationTypeEntity, AsinSegmentationTypeModel> {
}
