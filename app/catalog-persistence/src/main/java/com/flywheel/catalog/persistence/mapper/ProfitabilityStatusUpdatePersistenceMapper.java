package com.flywheel.catalog.persistence.mapper;

import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.catalog.persistence.entity.profitability.ProfitabilityStatusUpdateEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 * @author nauzeb.akhtar
 */
@Mapper(componentModel = "spring", uses = { BusinessUnitPersistenceMapper.class })
public interface ProfitabilityStatusUpdatePersistenceMapper extends AbstractPersistenceMapper<ProfitabilityStatusUpdateEntity, ProfitabilityStatusUpdateModel> {
}
