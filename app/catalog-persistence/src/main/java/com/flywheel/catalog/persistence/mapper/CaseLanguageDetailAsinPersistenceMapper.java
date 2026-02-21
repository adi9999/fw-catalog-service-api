package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.casecreator.CaseLanguageDetailAsinModel;
import com.flywheel.catalog.persistence.entity.casecreator.CaseLanguageDetailAsinEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring", uses = CaseLanguageDetailPersistenceMapper.class)
public interface CaseLanguageDetailAsinPersistenceMapper extends AbstractPersistenceMapper<CaseLanguageDetailAsinEntity, CaseLanguageDetailAsinModel> {

}
