package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.casecreator.CaseTypeModel;
import org.mapstruct.Mapper;

import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring", uses = CaseTypeInputFieldPersistenceMapper.class)
public interface CaseTypePersistenceMapper extends AbstractPersistenceMapper<CaseTypeEntity, CaseTypeModel> {

}
