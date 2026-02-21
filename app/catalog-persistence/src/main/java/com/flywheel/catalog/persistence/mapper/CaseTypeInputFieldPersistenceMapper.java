package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.casecreator.CaseTypeInputFieldModel;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeInputFieldEntity;
import org.mapstruct.Mapper;

import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring")
public interface CaseTypeInputFieldPersistenceMapper
		extends AbstractPersistenceMapper<CaseTypeInputFieldEntity, CaseTypeInputFieldModel> {

}
