package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.casecreator.CaseTypeInputFieldValueModel;
import com.flywheel.catalog.persistence.entity.casecreator.CaseTypeInputFieldValueEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring", uses = {CaseTypeInputFieldPersistenceMapper.class, CaseLanguageDetailPersistenceMapper.class})
public interface CaseTypeInputFieldValuePersistenceMapper
		extends AbstractPersistenceMapper<CaseTypeInputFieldValueEntity, CaseTypeInputFieldValueModel> {

}
