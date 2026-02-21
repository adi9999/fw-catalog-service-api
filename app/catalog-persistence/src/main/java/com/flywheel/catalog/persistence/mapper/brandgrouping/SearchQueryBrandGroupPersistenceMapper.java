package com.flywheel.catalog.persistence.mapper.brandgrouping;

import com.flywheel.catalog.api.model.brandgrouping.SearchQueryBrandGroupModel;
import com.flywheel.catalog.persistence.entity.brandgrouping.SearchQueryBrandGroupEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.client.ClientCountryPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.client.DistributorViewLookupPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { BusinessUnitPersistenceMapper.class })
public interface SearchQueryBrandGroupPersistenceMapper  extends AbstractPersistenceMapper<SearchQueryBrandGroupEntity, SearchQueryBrandGroupModel> {
}
