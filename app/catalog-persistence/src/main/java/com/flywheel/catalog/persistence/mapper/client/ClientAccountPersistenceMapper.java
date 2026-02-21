package com.flywheel.catalog.persistence.mapper.client;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.client.ClientAccountModel;
import com.flywheel.catalog.persistence.entity.client.ClientAccountEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring")
public interface ClientAccountPersistenceMapper
		extends AbstractPersistenceMapper<ClientAccountEntity, ClientAccountModel> {

}
