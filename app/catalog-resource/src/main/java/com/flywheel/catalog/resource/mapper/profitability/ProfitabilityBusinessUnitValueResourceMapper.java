package com.flywheel.catalog.resource.mapper.profitability;

import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityBusinessUnitValueResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 *
 * @author z.tariq
 *
 */

@Mapper(componentModel = "spring")
public interface ProfitabilityBusinessUnitValueResourceMapper {

    @Mappings({@Mapping(target = "businessUnitId", source = "businessUnit.id")})
    ProfitabilityBusinessUnitValueResourceModel toResourceModel(ProfitabilityBusinessUnitValueModel model);

    List<ProfitabilityBusinessUnitValueResourceModel> toResourceModels(List<ProfitabilityBusinessUnitValueModel> models);

    @Mappings({@Mapping(target = "createdOn", ignore = true), @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "modifiedOn", ignore = true), @Mapping(target = "modifiedBy", ignore = true)})
    ProfitabilityBusinessUnitValueModel toModel(ProfitabilityBusinessUnitValueResourceModel model);

    List<ProfitabilityBusinessUnitValueModel> toModels(List<ProfitabilityBusinessUnitValueResourceModel> models);
}
