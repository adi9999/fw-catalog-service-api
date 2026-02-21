package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.masterdata.MasterDataModel;
import com.flywheel.catalog.persistence.entity.MasterDataEntity;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring", uses = AsinPersistenceMapper.class)
public interface MasterDataPersistenceMapper extends AbstractPersistenceMapper<MasterDataEntity, MasterDataModel> {

}
