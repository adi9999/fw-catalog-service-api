package com.flywheel.catalog.persistence.mapper.client;

import java.util.Set;

import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

import com.flywheel.catalog.api.model.client.BusinessUnitConfigModel;
import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.model.client.ClientCountryModel;
import com.flywheel.catalog.persistence.entity.client.BusinessUnitConfigEntity;
import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import com.flywheel.catalog.persistence.entity.client.ClientCountryEntity;
import com.flywheel.catalog.persistence.mapper.region.CountryPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author mhameed
 *
 */
@Mapper(componentModel = "spring", uses = { ClientPersistenceMapper.class, CountryPersistenceMapper.class,
		DistributorViewLookupPersistenceMapper.class })
public interface ClientCountryPersistenceMapper
		extends AbstractPersistenceMapper<ClientCountryEntity, ClientCountryModel> {

	@Mapping(target = "businessUnits", qualifiedByName = "BUEntitiesToModels")
	ClientCountryModel toModel(ClientCountryEntity entity);

	@Named("BUEntitiesToModels")
	@IterableMapping(qualifiedByName = { "BUEntityToModel" })
	Set<BusinessUnitModel> toBusinessUnitModels(Set<BusinessUnitEntity> entities);

	@Named("BUEntityToModel")
	@Mappings({ @Mapping(target = "clientCountry", expression = "java(null)"),
			@Mapping(target = "config", qualifiedByName = "BUCEntityToModel") })
	BusinessUnitModel toBusinessUnitModel(BusinessUnitEntity entity);

	@Mapping(target = "config", qualifiedByName = "BUCModelToEntity")
	BusinessUnitEntity toBusinessUnitEntity(BusinessUnitModel model);

	@Named("BUCModelToEntity")
	@Mapping(target = "businessUnit", expression = "java(null)")
	BusinessUnitConfigEntity toBusinessUnitConfigEntity(BusinessUnitConfigModel model);

	@Named("BUCEntityToModel")
	@Mapping(target = "businessUnit", expression = "java(null)")
	BusinessUnitConfigModel toBusinessUnitConfigEntity(BusinessUnitConfigEntity entity);
}
