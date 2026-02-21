package com.flywheel.catalog.resource.mapper;

import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.catalog.resource.model.casecreator.AutomatedCaseResourceModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */
@Mapper(componentModel = "spring")
public interface AutomatedCaseResourceMapper {

    @Mappings({@Mapping(target = "caseType", source = "caseType.type"),
            @Mapping(target = "caseTypeId", source = "caseType.id"),
            @Mapping(target = "asin", source = "asin.asin"),
            @Mapping(target = "asinId", source = "asin.id")})
    AutomatedCaseResourceModel toResourceModel(AutomatedCaseModel model);

    List<AutomatedCaseResourceModel> toResourceModels(List<AutomatedCaseModel> models);

    @Mappings({@Mapping(target = "createdOn", ignore = true), @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "modifiedOn", ignore = true), @Mapping(target = "modifiedBy", ignore = true),
            @Mapping(target = "lastSubmittedTime", ignore = true), @Mapping(target = "lastResolvedTime", ignore = true),
            @Mapping(target = "caseType", ignore = true), @Mapping(target = "asin", ignore = true)})
    AutomatedCaseModel toModel(AutomatedCaseResourceModel resourceModel);

    List<AutomatedCaseModel> toModels(List<AutomatedCaseResourceModel> resourceModels);
}
