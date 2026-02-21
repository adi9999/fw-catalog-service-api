package com.flywheel.catalog.persistence.mapper;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.persistence.entity.PoGoldenDataEntity;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring", uses = AsinPersistenceMapper.class)
public interface PoGoldenDataPersistenceMapper extends AbstractPersistenceMapper<PoGoldenDataEntity, PoGoldenDataModel> {

}
