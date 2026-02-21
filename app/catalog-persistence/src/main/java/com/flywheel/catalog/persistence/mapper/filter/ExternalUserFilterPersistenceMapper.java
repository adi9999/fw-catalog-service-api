package com.flywheel.catalog.persistence.mapper.filter;

import com.flywheel.catalog.api.model.filter.ExternalUserFilterModel;
import com.flywheel.catalog.persistence.entity.filter.ExternalUserFilterEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * 
 * @author nauzeb.akhtar
 *
 */
@Mapper(componentModel = "spring", uses = { BusinessUnitPersistenceMapper.class })
public interface ExternalUserFilterPersistenceMapper
		extends AbstractPersistenceMapper<ExternalUserFilterEntity, ExternalUserFilterModel> {
}
