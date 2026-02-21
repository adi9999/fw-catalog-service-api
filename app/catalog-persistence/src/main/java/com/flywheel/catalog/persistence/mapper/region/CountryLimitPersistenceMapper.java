package com.flywheel.catalog.persistence.mapper.region;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.flywheel.catalog.api.model.region.CountryLimitModel;
import com.flywheel.catalog.persistence.entity.region.CountryLimitEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author oharoon
 *
 */

@Mapper(componentModel = "spring", uses = {CountryPersistenceMapper.class})
public interface CountryLimitPersistenceMapper extends AbstractPersistenceMapper<CountryLimitEntity, CountryLimitModel>
{

}
