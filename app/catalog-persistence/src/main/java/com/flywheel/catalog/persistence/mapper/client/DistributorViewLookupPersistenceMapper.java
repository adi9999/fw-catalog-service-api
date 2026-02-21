package com.flywheel.catalog.persistence.mapper.client;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.client.DistributorViewLookupModel;
import com.flywheel.catalog.persistence.entity.client.DistributorViewLookupEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author akhawar
 */

@Mapper(componentModel = "spring")
public interface DistributorViewLookupPersistenceMapper
		extends AbstractPersistenceMapper<DistributorViewLookupEntity, DistributorViewLookupModel> {

}