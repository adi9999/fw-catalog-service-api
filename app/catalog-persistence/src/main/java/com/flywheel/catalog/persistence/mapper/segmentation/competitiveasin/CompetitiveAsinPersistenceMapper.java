package com.flywheel.catalog.persistence.mapper.segmentation.competitiveasin;

import com.flywheel.catalog.api.model.competitiveasin.CompetitiveAsinModel;
import com.flywheel.catalog.persistence.entity.competitiveasin.CompetitiveAsinEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { BusinessUnitPersistenceMapper.class })
public interface CompetitiveAsinPersistenceMapper extends AbstractPersistenceMapper<CompetitiveAsinEntity, CompetitiveAsinModel>{

}
