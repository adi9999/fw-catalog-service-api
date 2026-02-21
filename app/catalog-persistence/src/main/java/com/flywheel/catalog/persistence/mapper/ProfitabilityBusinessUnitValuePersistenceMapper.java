package com.flywheel.catalog.persistence.mapper;


import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.catalog.persistence.entity.profitability.ProfitabilityBusinessUnitValueEntity;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;
import org.mapstruct.Mapper;

/**
 *
 * @author z.tariq
 *
 */

@Mapper(componentModel = "spring", uses = { BusinessUnitPersistenceMapper.class })
public interface ProfitabilityBusinessUnitValuePersistenceMapper extends AbstractPersistenceMapper<ProfitabilityBusinessUnitValueEntity, ProfitabilityBusinessUnitValueModel> {
}
