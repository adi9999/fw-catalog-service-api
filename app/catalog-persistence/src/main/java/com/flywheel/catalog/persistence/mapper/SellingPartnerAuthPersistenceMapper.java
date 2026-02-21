package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.sellingpartnerapi.SellingPartnerAuthModel;
import com.flywheel.catalog.persistence.entity.SellingPartnerAuthEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SellingPartnerAuthPersistenceMapper extends AbstractPersistenceMapper<SellingPartnerAuthEntity, SellingPartnerAuthModel> {
}
