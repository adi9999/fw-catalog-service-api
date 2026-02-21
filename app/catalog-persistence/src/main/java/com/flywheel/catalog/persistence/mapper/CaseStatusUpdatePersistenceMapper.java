package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.casegroup.CaseStatusUpdateModel;
import com.flywheel.catalog.persistence.entity.CaseStatusUpdateEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * @author nauzeb.akhtar
 */
@Mapper(componentModel = "spring", uses = { BusinessUnitPersistenceMapper.class })
public interface CaseStatusUpdatePersistenceMapper extends AbstractPersistenceMapper<CaseStatusUpdateEntity, CaseStatusUpdateModel> {
}
