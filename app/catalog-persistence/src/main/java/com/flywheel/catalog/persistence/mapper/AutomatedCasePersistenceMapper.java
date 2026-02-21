package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.catalog.persistence.entity.AutomatedCaseEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * @author nauzeb.akhtar
 */
@Mapper(componentModel = "spring")
public interface AutomatedCasePersistenceMapper extends AbstractPersistenceMapper<AutomatedCaseEntity, AutomatedCaseModel> {
}
