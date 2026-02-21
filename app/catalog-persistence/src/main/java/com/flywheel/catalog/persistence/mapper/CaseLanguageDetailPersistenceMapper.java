package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.casecreator.CaseGroupModel;
import com.flywheel.catalog.api.model.casecreator.CaseLanguageDetailModel;
import com.flywheel.catalog.persistence.entity.casecreator.CaseGroupEntity;
import com.flywheel.catalog.persistence.entity.casecreator.CaseLanguageDetailEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring", uses = CaseTypePersistenceMapper.class)
public interface CaseLanguageDetailPersistenceMapper extends AbstractPersistenceMapper<CaseLanguageDetailEntity, CaseLanguageDetailModel> {

}
