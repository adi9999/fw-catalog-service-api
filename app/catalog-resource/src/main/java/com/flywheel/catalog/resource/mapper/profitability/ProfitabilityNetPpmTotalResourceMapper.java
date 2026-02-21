package com.flywheel.catalog.resource.mapper.profitability;

import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmTotalModel;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityNetPpmTotalResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

/**
 *
 * @author z.tariq
 *
 */

@Mapper(componentModel = "spring")
public interface ProfitabilityNetPpmTotalResourceMapper {

    ProfitabilityNetPpmTotalResourceModel toResourceModel(ProfitabilityNetPpmTotalModel model);

    List<ProfitabilityNetPpmTotalResourceModel> toResourceModels(List<ProfitabilityNetPpmTotalModel> models);

    ProfitabilityNetPpmTotalModel toModel(ProfitabilityNetPpmTotalResourceModel model);

    List<ProfitabilityNetPpmTotalModel> toModels(List<ProfitabilityNetPpmTotalResourceModel> models);

}
