package com.flywheel.catalog.persistence.mapper.segmentation.competitiveasin;

import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailModel;
import com.flywheel.catalog.persistence.entity.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailEntity;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationValuePersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { CompetitiveAsinPersistenceMapper.class, AsinSegmentationValuePersistenceMapper.class })
public interface CompetitiveAsinSegmentationDetailPersistenceMapper extends AbstractPersistenceMapper<CompetitiveAsinSegmentationDetailEntity, CompetitiveAsinSegmentationDetailModel>{

}
