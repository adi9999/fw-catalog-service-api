package com.flywheel.catalog.persistence.mapper.brandgrouping;

import com.flywheel.catalog.api.model.brandgrouping.BrandGroupDetailModel;
import com.flywheel.catalog.persistence.entity.brandgrouping.BrandGroupDetailEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { SovBrandCountryPersistenceMapper.class, SearchQueryBrandGroupPersistenceMapper.class})
public interface BrandGroupDetailPersistenceMapper extends AbstractPersistenceMapper<BrandGroupDetailEntity, BrandGroupDetailModel> {
}
