package com.flywheel.catalog.persistence.mapper;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.casecreator.CaseGroupModel;
import com.flywheel.catalog.persistence.entity.casecreator.CaseGroupEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring", uses = CaseTypePersistenceMapper.class)
public interface CaseGroupPersistenceMapper extends AbstractPersistenceMapper<CaseGroupEntity, CaseGroupModel> {

}
