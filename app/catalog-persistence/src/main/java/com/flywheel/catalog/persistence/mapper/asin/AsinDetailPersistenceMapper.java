package com.flywheel.catalog.persistence.mapper.asin;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.asin.AsinDetailModel;
import com.flywheel.catalog.persistence.entity.asin.AsinDetailEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = AsinPersistenceMapper.class)
public interface AsinDetailPersistenceMapper
		extends AbstractPersistenceMapper<AsinDetailEntity, AsinDetailModel> {

}
