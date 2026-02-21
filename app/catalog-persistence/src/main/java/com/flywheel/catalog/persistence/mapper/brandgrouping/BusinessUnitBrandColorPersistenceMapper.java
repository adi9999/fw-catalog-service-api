package com.flywheel.catalog.persistence.mapper.brandgrouping;

import com.flywheel.catalog.api.model.brandgrouping.BrandGroupDetailModel;
import com.flywheel.catalog.api.model.brandgrouping.BusinessUnitBrandColorModel;
import com.flywheel.catalog.persistence.entity.brandgrouping.BrandGroupDetailEntity;
import com.flywheel.catalog.persistence.entity.brandgrouping.BusinessUnitBrandColorEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 *
 * @author nauzeb.akhtar
 */

@Mapper(componentModel = "spring", uses = { SovBrandCountryPersistenceMapper.class, BusinessUnitPersistenceMapper.class})
public interface BusinessUnitBrandColorPersistenceMapper extends AbstractPersistenceMapper<BusinessUnitBrandColorEntity, BusinessUnitBrandColorModel> {
}
