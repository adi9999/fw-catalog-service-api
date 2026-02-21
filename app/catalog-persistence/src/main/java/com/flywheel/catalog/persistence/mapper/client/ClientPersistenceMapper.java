package com.flywheel.catalog.persistence.mapper.client;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.client.ClientModel;
import com.flywheel.catalog.persistence.entity.client.ClientEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring")
public interface ClientPersistenceMapper extends AbstractPersistenceMapper<ClientEntity, ClientModel> {

}
