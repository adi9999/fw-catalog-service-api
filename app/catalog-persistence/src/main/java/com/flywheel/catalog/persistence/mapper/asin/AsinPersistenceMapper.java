package com.flywheel.catalog.persistence.mapper.asin;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.persistence.entity.asin.AsinEntity;
import com.flywheel.catalog.persistence.mapper.client.ClientAccountPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring", uses = { ClientAccountPersistenceMapper.class })
public interface AsinPersistenceMapper extends AbstractPersistenceMapper<AsinEntity, AsinModel> {

}
