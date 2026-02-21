package com.flywheel.catalog.persistence.mapper.brandgrouping;

import com.flywheel.catalog.api.model.brandgrouping.SovBrandCountryModel;
import com.flywheel.catalog.persistence.entity.brandgrouping.SovBrandCountryEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SovBrandCountryPersistenceMapper extends AbstractPersistenceMapper<SovBrandCountryEntity, SovBrandCountryModel> {
}
