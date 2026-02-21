package com.flywheel.catalog.persistence.mapper.client;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.flywheel.catalog.api.model.client.BusinessUnitConfigModel;
import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.persistence.entity.client.BusinessUnitConfigEntity;
import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring", uses = { ClientCountryPersistenceMapper.class, DistributorViewLookupPersistenceMapper.class })
public interface BusinessUnitPersistenceMapper
		extends AbstractPersistenceMapper<BusinessUnitEntity, BusinessUnitModel> {

	@Mapping(target = "config", qualifiedByName = "ConfigModelToEntity")
	BusinessUnitEntity toEntity(BusinessUnitModel model);

	@Mapping(target = "config", qualifiedByName = "ConfigEntityToModel")
	BusinessUnitModel toModel(BusinessUnitEntity entity);

	@Named("ConfigModelToEntity")
	@Mapping(target = "businessUnit", expression = "java(null)")
	public BusinessUnitConfigEntity toEntity(BusinessUnitConfigModel model);

	@Named("ConfigEntityToModel")
	@Mapping(target = "businessUnit", expression = "java(null)")
	public BusinessUnitConfigModel toEntity(BusinessUnitConfigEntity entity);
}
