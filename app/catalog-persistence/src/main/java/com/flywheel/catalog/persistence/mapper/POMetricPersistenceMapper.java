package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.poandinventorytracker.POMetricModel;
import com.flywheel.catalog.persistence.entity.POMetricEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 *
 * @author nauzeb.akhtar
 *
 */
@Mapper(componentModel = "spring")
public interface POMetricPersistenceMapper extends AbstractPersistenceMapper<POMetricEntity, POMetricModel> {
}
