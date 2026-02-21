package com.flywheel.catalog.persistence.mapper;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.persistence.entity.PdpColumnEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring")
public interface PdpColumnPersistenceMapper extends AbstractPersistenceMapper<PdpColumnEntity, PdpColumnModel> {

}
