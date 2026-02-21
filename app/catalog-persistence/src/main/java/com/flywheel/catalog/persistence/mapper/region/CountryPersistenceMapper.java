package com.flywheel.catalog.persistence.mapper.region;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.region.CountryModel;
import com.flywheel.catalog.persistence.entity.region.CountryEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring")
public interface CountryPersistenceMapper extends AbstractPersistenceMapper<CountryEntity, CountryModel> {

}
