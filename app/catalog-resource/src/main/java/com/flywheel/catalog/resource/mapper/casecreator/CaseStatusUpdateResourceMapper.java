package com.flywheel.catalog.resource.mapper.casecreator;

import com.flywheel.catalog.api.model.casegroup.CaseStatusUpdateModel;
import com.flywheel.catalog.resource.model.casecreator.CaseStatusUpdateResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */
@Mapper(componentModel = "spring")
public interface CaseStatusUpdateResourceMapper {

    @Mappings({@Mapping(target = "businessUnitId", source = "businessUnit.id")})
    CaseStatusUpdateResourceModel toResourceModel(CaseStatusUpdateModel model);

    List<CaseStatusUpdateResourceModel> toResourceModels(List<CaseStatusUpdateModel> models);

    @Mappings({@Mapping(target = "createdOn", ignore = true), @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "modifiedOn", ignore = true), @Mapping(target = "modifiedBy", ignore = true)})
    CaseStatusUpdateModel toModel(CaseStatusUpdateResourceModel resourceModel);

    List<CaseStatusUpdateModel> toModels(List<CaseStatusUpdateResourceModel> resourceModels);

}
