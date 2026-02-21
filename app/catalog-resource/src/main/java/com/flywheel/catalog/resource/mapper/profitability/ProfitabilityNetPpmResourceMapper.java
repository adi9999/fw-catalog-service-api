package com.flywheel.catalog.resource.mapper.profitability;

import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityNetPpmResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 *
 * @author z.tariq
 *
 */

@Mapper(componentModel = "spring")
public interface ProfitabilityNetPpmResourceMapper {

    ProfitabilityNetPpmResourceModel toResourceModel(ProfitabilityNetPpmModel model);

    List<ProfitabilityNetPpmResourceModel> toResourceModels(List<ProfitabilityNetPpmModel> models);

    ProfitabilityNetPpmModel toModel(ProfitabilityNetPpmResourceModel model);

    List<ProfitabilityNetPpmModel> toModels(List<ProfitabilityNetPpmResourceModel> models);
}
