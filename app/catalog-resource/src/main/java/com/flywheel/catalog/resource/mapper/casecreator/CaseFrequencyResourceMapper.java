package com.flywheel.catalog.resource.mapper.casecreator;

import com.flywheel.catalog.api.model.casecreator.CaseFrequencyModel;
import com.flywheel.catalog.resource.model.casecreator.CaseFrequencyResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CaseFrequencyResourceMapper {
    CaseFrequencyResourceModel toResourceModel(CaseFrequencyModel model);

    List<CaseFrequencyResourceModel> toResourceModels(List<CaseFrequencyModel> models);
}
