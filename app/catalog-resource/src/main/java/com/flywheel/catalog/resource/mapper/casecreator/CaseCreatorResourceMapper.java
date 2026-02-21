package com.flywheel.catalog.resource.mapper.casecreator;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.casecreator.CaseCreatorModel;
import com.flywheel.catalog.resource.model.casecreator.CaseCreatorResourceModel;

/**
 * @author z.shahid
 *
 */

@Mapper(componentModel = "spring", uses = {InputFieldResourceMapper.class})
public interface CaseCreatorResourceMapper {

	CaseCreatorModel toModel(CaseCreatorResourceModel resourceModel);

	CaseCreatorResourceModel toResourceModel(CaseCreatorModel model);

	List<CaseCreatorResourceModel> toResourceModels(List<CaseCreatorModel> models);

}
