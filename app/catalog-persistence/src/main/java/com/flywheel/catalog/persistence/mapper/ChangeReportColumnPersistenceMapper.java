package com.flywheel.catalog.persistence.mapper;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.persistence.entity.ChangeReportColumnEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author fmushtaq
 *
 */
@Mapper(componentModel = "spring")
public interface ChangeReportColumnPersistenceMapper
		extends AbstractPersistenceMapper<ChangeReportColumnEntity, PdpColumnModel> {

}
