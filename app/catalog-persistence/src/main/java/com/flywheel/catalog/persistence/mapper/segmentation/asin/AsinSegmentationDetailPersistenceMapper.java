package com.flywheel.catalog.persistence.mapper.segmentation.asin;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.persistence.entity.segmentation.asin.AsinSegmentationDetailEntity;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = { AsinPersistenceMapper.class, AsinSegmentationValuePersistenceMapper.class })
public interface AsinSegmentationDetailPersistenceMapper
        extends AbstractPersistenceMapper<AsinSegmentationDetailEntity, AsinSegmentationDetailModel> {

}
