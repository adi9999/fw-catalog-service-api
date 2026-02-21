package com.flywheel.catalog.resource.mapper.profitability;

import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityStatusUpdateResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */
@Mapper(componentModel = "spring")
public interface ProfitabilityStatusUpdateResourceMapper {

    @Mappings({@Mapping(target = "businessUnitId", source = "businessUnit.id")})
    ProfitabilityStatusUpdateResourceModel toResourceModel(ProfitabilityStatusUpdateModel model);

    List<ProfitabilityStatusUpdateResourceModel> toResourceModels(List<ProfitabilityStatusUpdateModel> models);

    @Mappings({@Mapping(target = "createdOn", ignore = true), @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "modifiedOn", ignore = true), @Mapping(target = "modifiedBy", ignore = true)})
    ProfitabilityStatusUpdateModel toModel(ProfitabilityStatusUpdateResourceModel model);

    List<ProfitabilityStatusUpdateModel> toModels(List<ProfitabilityStatusUpdateResourceModel> models);

}
