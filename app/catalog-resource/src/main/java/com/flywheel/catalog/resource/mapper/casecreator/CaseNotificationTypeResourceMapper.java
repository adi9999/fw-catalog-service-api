package com.flywheel.catalog.resource.mapper.casecreator;

import com.flywheel.catalog.api.model.casecreator.CaseNotificationTypeModel;
import com.flywheel.catalog.resource.model.casecreator.CaseNotificationTypeResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CaseNotificationTypeResourceMapper {

    CaseNotificationTypeResourceModel toResourceModel(CaseNotificationTypeModel model);

    List<CaseNotificationTypeResourceModel> toResourceModels(List<CaseNotificationTypeModel> models);
}
